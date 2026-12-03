(ns plans-test
  (:require [babashka.fs :as fs]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [plans :as plans]))

(defn- with-temp-plan [f]
  (let [tmp (fs/create-temp-dir {:prefix "plans-test-"})
        root (fs/path tmp "plans")]
    (try
      (fs/create-dirs root)
      (f root)
      (finally
        (fs/delete-tree tmp)))))

(defn- write-node [root folder filename meta-map]
  (let [title (or (get meta-map :title)
                  (-> filename (str/replace "-" " ") str/capitalize))
        full-meta (merge {:title title :kind "transition"} meta-map)
        fm-lines (for [[k v] full-meta]
                   (let [kname (str/replace (name k) "_" "-")]
                     (if (sequential? v)
                       (str kname ": [" (str/join ", " v) "]")
                       (str kname ": " v))))
        content (str (str/join "\n" (concat ["---"] fm-lines ["---" "" (str "# " title) "" "Body."])) "\n")
        target (fs/path root folder (str filename ".md"))]
    (fs/create-dirs (fs/parent target))
    (spit (str target) content)
    target))

(defn- run-cmd
  ([root command] (run-cmd root command nil))
  ([root command extra-args]
   (let [out (java.io.StringWriter.)
         err (java.io.StringWriter.)
         args (concat [command] extra-args ["--plans" (str root)])
         code (binding [*out* out
                        *err* err]
                (apply plans/-main args))]
     [code (str out) (str err)])))

(deftest valid-graph-checks-clean
  (with-temp-plan
    (fn [root]
      (write-node root "skills/00 Observed state" "Current skills"
                  {:kind "observed-state"
                   :state "implemented"
                   :observed-at "2026-12-03"
                   :observed-commit "3961067"})
      (write-node root "skills/01 Desired state" "Uniform skills"
                  {:kind "desired-state" :state "approved"})
      (write-node root "skills/02 Transitions" "01 Skill lists"
                  {:state "implemented" :part-of "uniform-skills"})
      (write-node root "skills/02 Transitions" "02 Lock wave"
                  {:state "approved" :part-of "uniform-skills" :needs ["skill-lists"]})
      (is (= [0 "" ""] (run-cmd root "check"))))))

(deftest observed-state-requires-valid-observed-at-and-validates-observed-commit
  (with-temp-plan
    (fn [root]
      ;; Missing observed-at on observed-state
      (write-node root "p/00 Observed state" "Missing date"
                  {:kind "observed-state" :state "implemented"})
      ;; Invalid observed-at date
      (write-node root "p/00 Observed state" "Bad date"
                  {:kind "observed-state" :state "implemented" :observed-at "not-a-date"})
      ;; Invalid observed-commit SHA
      (write-node root "p/00 Observed state" "Bad sha"
                  {:kind "observed-state" :state "implemented" :observed-at "2026-12-03T13:22:01Z" :observed-commit "xyz123"})
      ;; Valid ISO timestamp + full SHA
      (write-node root "p/00 Observed state" "Valid snapshot"
                  {:kind "observed-state" :state "implemented" :observed-at "2026-12-03T13:22:01Z" :observed-commit "39610675cae9ef06b2e8ffa280ca0dd172cc6ca9"})
      ;; observed-at / observed-commit disallowed on desired-state and transition
      (write-node root "p/01 Desired state" "Wrong kind date"
                  {:kind "desired-state" :state "proposed" :observed-at "2026-12-03"})
      (write-node root "p/02 Transitions" "Wrong kind sha"
                  {:kind "transition" :state "proposed" :observed-commit "3961067"})
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "Missing date.md: an `observed-state` node requires `observed-at`"))
        (is (str/includes? err "Bad date.md: `observed-at`: must be an ISO date (YYYY-MM-DD) or ISO-8601 timestamp"))
        (is (str/includes? err "Bad sha.md: `observed-commit`: must be a 7-40 character hexadecimal git commit SHA"))
        (is (not (str/includes? err "Valid snapshot.md")))
        (is (str/includes? err "Wrong kind date.md: `observed-at` is only valid on `observed-state` nodes"))
        (is (str/includes? err "Wrong kind sha.md: `observed-commit` is only valid on `observed-state` nodes"))))))

(deftest ready-lists-approved-nodes-whose-needs-are-implemented
  (with-temp-plan
    (fn [root]
      (write-node root "p" "a" {:state "implemented"})
      (write-node root "p" "b" {:state "in-progress"})
      (write-node root "p" "c" {:state "approved" :needs ["a"]})
      (write-node root "p" "d" {:state "approved" :needs ["a" "b"]})
      (write-node root "p" "e" {:state "proposed"})
      (let [[code out _] (run-cmd root "ready")]
        (is (= 0 code))
        (is (= ["c"] (str/split-lines (str/trim out))))))))

(deftest unknown-state-and-legacy-kinds-are-rejected-by-malli
  (with-temp-plan
    (fn [root]
      (write-node root "p" "bad-state" {:state "bogus"})
      (write-node root "p" "legacy-end" {:kind "end-state" :state "proposed"})
      (write-node root "p" "legacy-impl" {:kind "implementation" :state "proposed"})
      (write-node root "p" "legacy-sched" {:kind "schedule" :state "proposed"})
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "bad-state.md: `state`: must be one of"))
        (is (str/includes? err "legacy-end.md: `kind`: must be one of desired-state, observed-state, transition"))
        (is (str/includes? err "legacy-impl.md: `kind`: must be one of desired-state, observed-state, transition"))
        (is (str/includes? err "legacy-sched.md: `kind`: must be one of desired-state, observed-state, transition"))))))

(deftest links-must-name-existing-nodes
  (with-temp-plan
    (fn [root]
      (write-node root "p" "x" {:state "approved" :needs ["nowhere"]})
      (is (str/includes? (nth (run-cmd root "check") 2) "`needs` names `nowhere`, which has no node")))))

(deftest dependency-graph-cycles-and-transitive-queries
  (with-temp-plan
    (fn [root]
      (write-node root "p" "a" {:state "implemented"})
      (write-node root "p" "b" {:state "approved" :needs ["a"]})
      (write-node root "p" "c" {:state "approved" :needs ["b"]})
      (write-node root "p" "d" {:state "approved" :needs ["c"]})
      (let [[graph load-probs] (plans/build (plans/read-plan root))]
        (is (empty? load-probs))
        (is (empty? (plans/check graph)))
        (is (= #{"a" "b" "c"} (plans/transitive-needs graph "d")))
        (is (= #{"b" "c" "d"} (plans/transitive-dependents graph "a")))
        (is (= ["a" "b" "c" "d"] (plans/topo-sort-nodes graph "needs"))))))
  (with-temp-plan
    (fn [root]
      (write-node root "p" "x" {:state "approved" :needs ["y"]})
      (write-node root "p" "y" {:state "approved" :needs ["z"]})
      (write-node root "p" "z" {:state "approved" :needs ["x"]})
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "`needs` cycle:"))
        (is (str/includes? err "x"))
        (is (str/includes? err "y"))
        (is (str/includes? err "z"))))))

(deftest after-is-only-for-transition-nodes
  (with-temp-plan
    (fn [root]
      (write-node root "p" "x" {:state "approved"})
      (write-node root "p" "y" {:kind "desired-state" :state "approved" :after ["x"]})
      (write-node root "p" "wave-2" {:kind "transition" :state "approved" :after ["x"]})
      (let [err (nth (run-cmd root "check") 2)]
        (is (str/includes? err "p/y.md: `after` is run order, so only `transition` nodes carry it"))
        (is (not (str/includes? err "wave-2")))))))

(deftest superseded-names-its-replacement
  (with-temp-plan
    (fn [root]
      (write-node root "p" "new" {:state "approved"})
      (write-node root "p" "old" {:state "superseded"})
      (is (str/includes? (nth (run-cmd root "check") 2) "a superseded node requires `superseded-by`")))))

(deftest malli-reports-disallowed-keys-and-missing-fields
  (with-temp-plan
    (fn [root]
      (write-node root "p" "x" {:state "approved" :colour "red"})
      (spit (str (fs/path root "p" "bare.md")) "# No frontmatter\n")
      (spit (str (fs/path root "p" "missing.md")) "---\ntitle: Only title\n---\n")
      (let [err (nth (run-cmd root "check") 2)]
        (is (str/includes? err "p/x.md: `colour`: disallowed key"))
        (is (str/includes? err "p/bare.md: no frontmatter"))
        (is (str/includes? err "p/missing.md: `kind`: missing required key"))
        (is (str/includes? err "p/missing.md: `state`: missing required key"))))))

(deftest stray-nodes-at-root-are-reported
  (with-temp-plan
    (fn [root]
      (spit (str (fs/path root "stray.md")) "---\ntitle: S\n---\n")
      (is (str/includes? (nth (run-cmd root "check") 2) "stray.md: a node goes in a plan folder")))))

(deftest ids-are-unique-across-plans
  (with-temp-plan
    (fn [root]
      (write-node root "p1" "same" {:state "proposed"})
      (write-node root "p2" "same" {:state "proposed"})
      (is (str/includes? (nth (run-cmd root "check") 2) "id `same` is also")))))

(deftest yaml-wrapped-lists-comments-and-errors
  (with-temp-plan
    (fn [root]
      (fs/create-dirs (fs/path root "p"))
      (spit (str (fs/path root "p" "wrapped.md"))
            "---\ntitle: Wrapped\nstate: approved\nkind: transition\nneeds:\n  [a, b]  # comment\n  # indented comment\n---\n")
      (write-node root "p" "a" {:state "implemented"})
      (write-node root "p" "b" {:state "implemented"})
      (is (= [0 "" ""] (run-cmd root "check")))
      (is (= ["wrapped"] (str/split-lines (str/trim (second (run-cmd root "ready"))))))))
  (with-temp-plan
    (fn [root]
      (fs/create-dirs (fs/path root "p"))
      (spit (str (fs/path root "p" "x.md"))
            "---\ntitle: X\nstate: implemented\nimplemented-by: wave 7: 9 pull requests\nkind: transition\n---\n")
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "p/x.md: frontmatter isn't YAML: line 4, column 23")))))
  (with-temp-plan
    (fn [root]
      (fs/create-dirs (fs/path root "p"))
      (spit (str (fs/path root "p" "x.md")) "---\n- title\n- state\n---\n")
      (is (str/includes? (nth (run-cmd root "check") 2) "p/x.md: frontmatter isn't `key: value` pairs")))))

(deftest space-separated-and-indexed-filenames-derive-kebab-ids
  (is (= "format-and-cli" (plans/derive-id "01 Format and CLI")))
  (is (= "format-and-cli" (plans/derive-id "Format and CLI")))
  (is (= "01-leading-digits-kebab" (plans/derive-id "01-leading-digits-kebab")))
  (with-temp-plan
    (fn [root]
      (write-node root "p" "01 Format and CLI" {:state "approved"})
      (write-node root "p" "02 Tests and packaging" {:state "approved" :needs ["format-and-cli"]})
      (is (= [0 "" ""] (run-cmd root "check")))
      (is (= ["format-and-cli"] (str/split-lines (str/trim (second (run-cmd root "ready")))))))))

(deftest explicit-frontmatter-id-overrides-filename-stem
  (with-temp-plan
    (fn [root]
      (write-node root "p" "01 Readable name" {:id "custom-stable-id" :state "approved"})
      (write-node root "p" "02 Dependent" {:state "approved" :needs ["custom-stable-id"]})
      (is (= [0 "" ""] (run-cmd root "check")))
      (is (= ["custom-stable-id"] (str/split-lines (str/trim (second (run-cmd root "ready")))))))))

(deftest nested-directories-and-authored-readmes-ignored
  (with-temp-plan
    (fn [root]
      (write-node root "big-plan/01 Desired state" "Big goal" {:kind "desired-state" :state "proposed"})
      (write-node root "big-plan/02 Transitions/01 Phase one/01 Deep group/01 Deeper"
                  "01 Leaf task" {:state "approved" :part-of "big-goal"})
      (write-node root "big-plan/02 Transitions/02 Phase two"
                  "01 Follow up" {:state "approved" :part-of "big-goal" :needs ["leaf-task"]})
      (spit (str (fs/path root "readme.md")) "# Plans\n")
      (spit (str (fs/path root "big-plan" "readme.md")) "# Big plan\n")
      (spit (str (fs/path root "big-plan" "02 Transitions" "01 Phase one" "readme.md")) "# Phase one\n")
      (is (= [0 "" ""] (run-cmd root "check"))))))

(deftest topological-order-overrides-raw-alphabetical-order-in-status
  (with-temp-plan
    (fn [root]
      (write-node root "order/group" "Alpha" {:state "approved" :needs ["zeta"]})
      (write-node root "order/group" "Zeta" {:state "approved"})
      (let [[code out _] (run-cmd root "status" ["order"])]
        (is (= 0 code))
        (is (< (str/index-of out "`zeta`") (str/index-of out "`alpha`")))))))

(deftest status-command-and-single-plan-check
  (with-temp-plan
    (fn [root]
      (write-node root "overhaul/01 Desired state" "Big goal" {:kind "desired-state" :state "proposed"})
      (write-node root "overhaul/02 Transitions/01 Leaf repos" "01 First" {:state "implemented" :part-of "big-goal"})
      (write-node root "overhaul/02 Transitions/01 Leaf repos" "02 Second" {:state "approved" :part-of "big-goal" :needs ["first"]})
      (write-node root "overhaul/02 Transitions/02 Downstream" "01 Third" {:state "approved" :part-of "big-goal" :needs ["second"]})
      ;; Another broken plan doesn't block checking `overhaul` directly.
      (write-node root "broken" "bad" {:kind "end-state" :state "proposed"})
      (is (= [0 "" ""] (run-cmd root "check" ["overhaul"])))
      (is (= 1 (first (run-cmd root "check"))))
      (let [[code out err] (run-cmd root "status" ["overhaul"])]
        (is (= 0 code))
        (is (= "" err))
        (is (str/includes? out "overhaul/ (🟡 1/4 done)"))
        (is (str/includes? out "01 Leaf repos/ (🟡 1/2 done)"))
        (is (str/includes? out "✅ 01 first `first` [implemented]"))
        (is (str/includes? out "🟢 02 second `second` [ready]"))
        (is (str/includes? out "⏳ 01 third `third` [blocked on second]")))
      (let [[code out _] (run-cmd root "status" ["overhaul" "--open"])]
        (is (= 0 code))
        (is (not (str/includes? out "`first`")))
        (is (str/includes? out "`second`"))))))

(deftest archived-plan-under-archive-checks-clean
  (with-temp-plan
    (fn [root]
      (write-node root "archive/old-plan" "01 Done" {:state "implemented"})
      (is (= [0 "" ""] (run-cmd root "check"))))))

(deftest directories-first-guard-flags-mixed-indexed-files-and-dirs
  (with-temp-plan
    (fn [root]
      (write-node root "mixed" "00 Desired state" {:kind "desired-state" :state "proposed"})
      (write-node root "mixed/01 Transitions" "01 Step" {:state "proposed" :part-of "desired-state"})
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "mixed/00 Desired state.md: numbered file `00 Desired state.md` sits beside numbered sibling directory `01 Transitions/`")))))
  (with-temp-plan
    (fn [root]
      (write-node root "mixed-after/01 Desired state" "Goal" {:kind "desired-state" :state "proposed"})
      (write-node root "mixed-after" "02 Stray step" {:state "proposed" :part-of "goal"})
      (let [[code _ err] (run-cmd root "check")]
        (is (= 1 code))
        (is (str/includes? err "mixed-after/02 Stray step.md: numbered file `02 Stray step.md` sits beside numbered sibling directory `01 Desired state/`")))))
  (with-temp-plan
    (fn [root]
      (write-node root "ok" "Notes" {:kind "desired-state" :state "proposed"})
      (write-node root "ok/01 Transitions" "01 Step" {:state "proposed" :part-of "notes"})
      (is (= [0 "" ""] (run-cmd root "check"))))))

(deftest cli-arg-parsing-defaults-and-errors
  (is (= {:command "check" :plan-filter nil :open-only? false :plans "plans"}
         (plans/parse-args ["check"])))
  (is (= {:command "status" :plan-filter "my-plan" :open-only? true :plans "custom/plans"}
         (plans/parse-args ["status" "my-plan" "--open" "--plans" "custom/plans"])))
  (is (:help (plans/parse-args ["--help"])))
  (is (:error (plans/parse-args ["unknown"])))
  (is (:error (plans/parse-args ["check" "--open"])))
  (is (:error (plans/parse-args ["check" "--bogus"]))))
