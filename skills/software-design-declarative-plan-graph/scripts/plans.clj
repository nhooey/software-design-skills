(ns plans
  "Check a project's declarative plan graph, list ready nodes, and render status.

  Every plan lives in a canonical nested tree under `plans/<plan>/` (or the
  configured plan root), with YAML frontmatter `state:` as the sole source of
  truth:

    <plan>/readme.md                authored overview of what the plan accomplishes
    <plan>/00 Observed state/       optional dated, commit-pinned snapshots (`kind: observed-state`)
    <plan>/01 Desired state/        timeless target invariants (`kind: desired-state`)
    <plan>/02 Transitions/          idempotent reconciliation steps (`kind: transition`), nested to any depth
    <plan>/<group>/readme.md        authored progressive-disclosure overview of descendants
    archive/<plan>/...              optional archive for whole finished plans

  Commands:
    check [plan] [--plans <dir>]              validate schema, links, cycles, and directories-first order
    ready [--plans <dir>]                     print IDs of approved nodes whose needs are all implemented
    status [plan] [--open] [--plans <dir>]    render hierarchical tree with rolled-up completion counts

  Everything above `;; The shell` is pure: it takes values and returns new ones."
  (:require [babashka.cli :as cli]
            [babashka.fs :as fs]
            [clj-yaml.core :as yaml]
            [clojure.string :as str]
            [loom.alg :as la]
            [loom.graph :as lg]
            [malli.core :as m]
            [malli.error :as me]
            [malli.transform :as mt])
  (:import [java.time Instant LocalDate OffsetDateTime]
           [java.util Date]))

(def open-states ["proposed" "approved" "in-progress"])
(def closed-states ["implemented" "rejected" "abandoned" "superseded"])
(def open-state-set (set open-states))
(def closed-state-set (set closed-states))
(def all-states (into open-states closed-states))
(def kinds ["desired-state" "observed-state" "transition"])
(def link-keys ["part-of" "needs" "after" "superseded-by"])
(def cycle-keys ["part-of" "needs" "after"])
(def id-re #"^[a-z0-9][a-z0-9-]*$")
(def sha-re #"^[0-9a-fA-F]{7,40}$")
(def index-prefix-re #"^(\d+)\s+(.*)$")
(def default-plans-dir "plans")
(def usage-line "usage: plans <check|ready|status> [plan] [--open] [--plans <dir>]")

;; Validation helpers and Malli frontmatter schema

(defn non-blank-string? [v]
  (and (string? v) (not (str/blank? v))))

(defn iso-date-or-timestamp?
  "Return true when `v` is a valid ISO-8601 date (`YYYY-MM-DD`) or timestamp."
  [v]
  (and (string? v)
       (boolean
        (or (try (LocalDate/parse v) true (catch Exception _ false))
            (try (OffsetDateTime/parse v) true (catch Exception _ false))
            (try (Instant/parse v) true (catch Exception _ false))))))

(defn coerce-yaml-scalar
  "Coerce a parsed YAML scalar to a string (preserving ISO-8601 for parsed dates)."
  [v]
  (cond
    (string? v) v
    (instance? Date v) (.toString (.toInstant ^Date v))
    (nil? v) ""
    :else (str v)))

(defn coerce-yaml-vector [v]
  (cond
    (sequential? v) (vec v)
    (nil? v) []
    :else [v]))

(def yaml-transformer
  (mt/transformer {:name :yaml}))

(def NonBlankString
  [:fn {:error/message "should be a non-blank string"
        :decode/yaml coerce-yaml-scalar}
   non-blank-string?])

(def NodeId
  [:and
   [:string {:decode/yaml coerce-yaml-scalar}]
   [:re {:error/message "must be lower-case letters, digits, and dashes"} id-re]])

(def IsoDateOrTimestamp
  [:fn {:error/message "must be an ISO date (YYYY-MM-DD) or ISO-8601 timestamp"
        :decode/yaml coerce-yaml-scalar}
   iso-date-or-timestamp?])

(def GitCommitSha
  [:and
   [:string {:decode/yaml coerce-yaml-scalar}]
   [:re {:error/message "must be a 7-40 character hexadecimal git commit SHA"} sha-re]])

(def StringList
  [:vector {:decode/yaml coerce-yaml-vector} NonBlankString])

(def frontmatter-schema
  [:and
   [:map {:closed true
          :decode/yaml (fn [x]
                         (if (map? x)
                           (into {} (map (fn [[k v]] [(str k) v])) x)
                           x))}
    ["id" {:optional true} NodeId]
    ["title" NonBlankString]
    ["state" (into [:enum {:error/message (str "must be one of " (str/join ", " all-states))
                           :decode/yaml coerce-yaml-scalar}]
                   all-states)]
    ["kind" (into [:enum {:error/message (str "must be one of " (str/join ", " kinds))
                          :decode/yaml coerce-yaml-scalar}]
                  kinds)]
    ["observed-at" {:optional true} IsoDateOrTimestamp]
    ["observed-commit" {:optional true} GitCommitSha]
    ["part-of" {:optional true} NonBlankString]
    ["needs" {:optional true} StringList]
    ["after" {:optional true} StringList]
    ["superseded-by" {:optional true} NonBlankString]
    ["touches" {:optional true} StringList]
    ["owner" {:optional true} NonBlankString]
    ["implemented-by" {:optional true} NonBlankString]
    ["cost" {:optional true} NonBlankString]]
   [:fn {:error/message "an `observed-state` node requires `observed-at`"}
    (fn [m]
      (or (not= "observed-state" (get m "kind"))
          (contains? m "observed-at")))]
   [:fn {:error/message "`observed-at` is only valid on `observed-state` nodes"}
    (fn [m]
      (or (= "observed-state" (get m "kind"))
          (not (contains? m "observed-at"))))]
   [:fn {:error/message "`observed-commit` is only valid on `observed-state` nodes"}
    (fn [m]
      (or (= "observed-state" (get m "kind"))
          (not (contains? m "observed-commit"))))]
   [:fn {:error/message "a superseded node requires `superseded-by`"}
    (fn [m]
      (or (not= "superseded" (get m "state"))
          (non-blank-string? (get m "superseded-by"))))]
   [:fn {:error/message "`after` is run order, so only `transition` nodes carry it"}
    (fn [m]
      (or (= "transition" (get m "kind"))
          (empty? (get m "after"))))]])

(def compiled-frontmatter-schema
  (m/schema frontmatter-schema))

;; Parsing

(defn derive-id
  "Derive a node ID from a filename stem: strip an optional leading `NN ` index and turn spaces to dashes."
  [stem]
  (let [base (if-let [[_ _ rest-name] (re-matches index-prefix-re stem)]
               rest-name
               stem)]
    (-> base str/trim (str/replace #"\s+" "-") str/lower-case)))

(defn frontmatter
  "Extract the YAML frontmatter block (starting with `---`) or return [nil [problem]]."
  [text]
  (let [lines (str/split-lines text)]
    (cond
      (or (empty? lines) (not= "---" (str/trim (first lines))))
      [nil ["no frontmatter: the file must open on a `---` line"]]

      :else
      (if-let [end (first (keep-indexed (fn [idx line]
                                          (when (= "---" (str/trim line))
                                            (inc idx)))
                                        (rest lines)))]
        [(str (str/join "\n" (cons "---" (subvec (vec lines) 1 end))) "\n") []]
        [nil ["frontmatter never closed with a `---` line"]]))))

(defn yaml-problem
  "Format a clj-yaml parse exception into a single-line problem string."
  [message]
  (let [lines (->> (str/split-lines (or message "yaml parse failed"))
                   (map str/trim)
                   (remove str/blank?))]
    (if-let [[_ line col] (some #(re-find #"line (\d+), column (\d+)" %) lines)]
      (str "frontmatter isn't YAML: line " line ", column " col ": " (first lines))
      (str "frontmatter isn't YAML: " (or (first lines) "parse error")))))

(defn parse-yaml-block
  "Parse a YAML frontmatter block, returning [document problems]."
  [block]
  (try
    [(yaml/parse-string block :keywords false) []]
    (catch Exception e
      [nil [(yaml-problem (ex-message e))]])))

(defn decode-frontmatter
  "Decode a parsed YAML document through `frontmatter-schema` via `malli.transform`."
  [document]
  (cond
    (nil? document) [{} []]
    (not (map? document)) [{} ["frontmatter isn't `key: value` pairs"]]
    :else [(m/decode compiled-frontmatter-schema document yaml-transformer) []]))

(defn node-state [node] (str (get-in node [:meta "state"] "")))
(defn open-node? [node] (contains? open-state-set (node-state node)))
(defn closed-node? [node] (contains? closed-state-set (node-state node)))
(defn done-node? [node] (= "implemented" (node-state node)))

(defn node-title [node]
  (let [t (get-in node [:meta "title"])]
    (if (str/blank? (str t)) (:id node) (str t))))

(defn build
  "Build `{id node}` graph and load-time problems from raw file records."
  [{:keys [files strays]}]
  (let [parsed (mapv (fn [{:keys [plan relpath stem document problems]}]
                       (let [[meta shape] (decode-frontmatter document)
                             all-probs (into (vec problems) shape)
                             explicit-id (get meta "id")
                             node-id (if (non-blank-string? explicit-id)
                                       explicit-id
                                       (derive-id stem))
                             node {:id node-id
                                   :meta meta
                                   :plan plan
                                   :where relpath
                                   :parse-failed? (boolean (seq all-probs))}]
                         [node all-probs]))
                     files)
        nodes (mapv first parsed)
        duplicates (->> (group-by :id nodes)
                        (sort-by key)
                        (mapcat (fn [[node-id grp]]
                                  (let [ordered (sort-by :where grp)
                                        first-node (first ordered)]
                                    (map (fn [later]
                                           (str (:where later) ": id `" node-id "` is also " (:where first-node)))
                                         (rest ordered))))))
        file-problems (for [[node probs] parsed
                            p probs]
                        (str (:where node) ": " p))
        stray-problems (map #(str % ": a node goes in a plan folder") strays)]
    [(into {} (map (juxt :id identity)) nodes)
     (vec (concat file-problems duplicates stray-problems))]))

;; Checking (Malli schema + links + aysylu/loom + directories-first)

(defn links
  "Return the vector of link targets for `k` on `node`."
  [node k]
  (let [v (get-in node [:meta k])]
    (cond
      (sequential? v) (vec (remove str/blank? v))
      (non-blank-string? v) [v]
      :else [])))

(defn format-malli-errors
  "Convert a Malli explanation for `node` into deterministic human-readable problem strings."
  [where explanation]
  (let [humanized (me/humanize explanation)]
    (cond
      (map? humanized)
      (let [top-errors (get humanized :malli/error)
            field-errors (->> (dissoc humanized :malli/error)
                              (sort-by (comp str key))
                              (mapcat (fn [[k v]]
                                        (let [msgs (if (sequential? v)
                                                     (remove nil? (flatten v))
                                                     [v])]
                                          [(str where ": `" k "`: " (str/join "; " msgs))]))))]
        (vec (concat field-errors (map #(str where ": " %) top-errors))))

      (sequential? humanized)
      (mapv #(str where ": " %) humanized)

      :else
      [(str where ": " humanized)])))

(defn schema-problems [node]
  (if (:parse-failed? node)
    []
    (if-let [explanation (m/explain compiled-frontmatter-schema (:meta node))]
      (format-malli-errors (:where node) explanation)
      [])))

(defn link-problems [node graph]
  (vec
   (for [k link-keys
         target (links node k)
         :when (or (not (contains? graph target)) (= target (:id node)))]
     (if (not (contains? graph target))
       (str (:where node) ": `" k "` names `" target "`, which has no node")
       (str (:where node) ": `" k "` names the node itself")))))

(defn node-problems [node graph]
  (let [w (:where node)]
    (vec
     (concat
      (when-not (re-matches id-re (:id node))
        [(str w ": id `" (:id node) "` must be lower-case letters, digits, and dashes")])
      (schema-problems node)
      (link-problems node graph)))))

(defn dep-graph
  "Build a `loom.graph/digraph` where `node-id -> target` represents `edge-key`."
  [graph edge-key]
  (let [node-ids (sort (keys graph))
        edges (for [node-id node-ids
                    target (links (get graph node-id) edge-key)
                    :when (and (contains? graph target) (not= node-id target))]
                [node-id target])]
    (apply lg/digraph (concat node-ids edges))))

(defn cycle-problems
  "Return cycle error strings for `edge-key` using `loom.alg/scc` and `loom.alg/bf-path`."
  [graph edge-key]
  (let [dg (dep-graph graph edge-key)]
    (if (la/dag? dg)
      []
      (->> (la/scc dg)
           (filter #(> (count %) 1))
           (map #(sort %))
           (sort-by first)
           (mapv (fn [comp-nodes]
                   (let [comp-set (set comp-nodes)
                         start (first comp-nodes)
                         nxt (first (sort (filter comp-set (lg/successors dg start))))
                         path (cons start (la/bf-path dg nxt start))]
                     (str "`" edge-key "` cycle: " (str/join " → " path)))))))))

(defn transitive-needs
  "Return the set of all direct and transitive `needs` IDs for `node-id` using `aysylu/loom`."
  [graph node-id]
  (disj (set (la/bf-traverse (dep-graph graph "needs") node-id)) node-id))

(defn transitive-dependents
  "Return the set of all nodes that directly or transitively depend on `node-id` via `needs`."
  [graph node-id]
  (disj (set (la/bf-traverse (lg/transpose (dep-graph graph "needs")) node-id)) node-id))

(defn topo-sort-nodes
  "Return node IDs in topological order along `edge-key` using `aysylu/loom`."
  [graph edge-key]
  (let [dg (dep-graph graph edge-key)]
    (vec (or (la/topsort (lg/transpose dg))
             (sort (keys graph))))))

(defn index-of
  "Return the parsed leading numeric index of `name`, or nil."
  [name]
  (when-let [[_ num _] (re-matches index-prefix-re name)]
    (Long/parseLong num)))

(defn ancestor-dirs
  "Return directory entry records for each nested directory ancestor of `relpath`."
  [relpath]
  (->> (iterate fs/parent (fs/parent relpath))
       (take-while #(and % (fs/parent %)))
       (map (fn [d]
              {:parent (str (fs/parent d))
               :name (fs/file-name d)
               :kind :dir
               :where (str d)}))))

(defn index-order-problems
  "Flag numbered files sitting beside numbered sibling directories in the same parent directory."
  [graph]
  (let [entries (for [n (vals graph)
                      :let [w (:where n)]
                      item (cons {:parent (str (fs/parent w))
                                  :name (fs/file-name w)
                                  :kind :file
                                  :where w}
                                 (ancestor-dirs w))]
                  item)]
    (vec
     (for [[_parent grp] (sort-by key (group-by :parent entries))
           :let [dirs (->> grp
                           (filter #(= :dir (:kind %)))
                           (map (juxt :name #(index-of (:name %))))
                           (filter second)
                           distinct
                           (sort-by second))
                 files (->> grp
                            (filter #(= :file (:kind %)))
                            (sort-by :where))]
           :when (seq dirs)
           :let [[first-dir-name _] (first dirs)]
           f files
           :let [fidx (index-of (:name f))]
           :when fidx]
       (str (:where f) ": numbered file `" (:name f) "` sits beside numbered sibling directory `"
            first-dir-name "/`; put it in a numbered directory so directories-first viewers keep the index order")))))

(defn check
  "Check every node schema, link, directories-first index rule, and DAG cycle constraint in `graph`."
  [graph]
  (let [node-probs (mapcat #(node-problems % graph) (sort-by :where (vals graph)))
        order-probs (index-order-problems graph)
        cycle-probs (mapcat #(cycle-problems graph %) cycle-keys)]
    (vec (concat node-probs order-probs cycle-probs))))

;; Reading the graph

(defn waiting-on [node graph]
  (vec (filter (fn [n] (and (contains? graph n) (not= "implemented" (node-state (get graph n)))))
               (links node "needs"))))

(defn ready [graph]
  (->> (vals graph)
       (filter #(and (= "approved" (node-state %)) (empty? (waiting-on % graph))))
       (sort-by :id)
       vec))

;; Hierarchical status output

(defn sort-key
  "Order leading-index names (`01 ...`) numerically before unindexed names, then alphabetically."
  [name]
  (if-let [[_ num rest-name] (re-matches index-prefix-re name)]
    [0 (Long/parseLong num) (str/lower-case rest-name)]
    [1 0 (str/lower-case name)]))

(defn entry-deps
  "Set of sibling entry names that `entry` depends on via `part-of`, `needs`, or `after`."
  [entry others]
  (let [wanted (set (for [node (:descendants entry)
                          k cycle-keys
                          target (links node k)]
                      target))]
    (set (for [other others
               :when (and (not= (:name other) (:name entry))
                          (some #(contains? wanted (:id %)) (:descendants other)))]
           (:name other)))))

(defn topo-order
  "Order sibling entries topologically using `aysylu/loom`, breaking ties by index/name."
  [entries]
  (let [dg (apply lg/digraph
                  (concat (map :name entries)
                          (for [entry entries
                                dep-name (entry-deps entry entries)]
                            [(:name entry) dep-name])))]
    (first
     (reduce (fn [[ordered remaining] _]
               (let [rem-names (set (map :name remaining))
                     available (filter #(not-any? rem-names (lg/successors dg (:name %)))
                                       remaining)
                     pool (if (seq available) available remaining)
                     chosen (first (sort-by #(sort-key (:name %)) pool))]
                 [(conj ordered chosen) (vec (remove #(= (:name %) (:name chosen)) remaining))]))
             [[] (vec entries)]
             (range (count entries))))))

(defn path-parts [p]
  (if (str/blank? (str p)) [] (mapv str (fs/components p))))

(defn entries-in
  "Direct node files and direct subdirectories under `base-dir`."
  [base-dir nodes]
  (let [base (fs/path base-dir)
        under (keep (fn [n]
                      (when (fs/starts-with? (:where n) base)
                        (let [rel (path-parts (fs/relativize base (:where n)))]
                          (when (seq rel) [rel n]))))
                    nodes)
        direct-nodes (for [[rel n] under
                           :when (= 1 (count rel))]
                       {:name (first rel)
                        :label (node-title n)
                        :node n
                        :descendants [n]})
        direct-dirs (->> under
                         (filter #(> (count (first %)) 1))
                         (group-by (comp first first))
                         (sort-by key)
                         (map (fn [[subdir items]]
                                {:name subdir
                                 :label subdir
                                 :node nil
                                 :descendants (mapv second items)})))]
    (vec (concat direct-nodes direct-dirs))))

(defn node-status-badge [node graph]
  (let [st (node-state node)
        waiting (waiting-on node graph)
        owner (get-in node [:meta "owner"])]
    (case st
      "implemented" ["✅" "implemented"]
      "in-progress" ["🔨" (if (str/blank? (str owner)) "in-progress" (str "in-progress, " owner))]
      "approved" (if (empty? waiting)
                   ["🟢" "ready"]
                   ["⏳" (str "blocked on " (str/join ", " waiting))])
      "proposed" ["📝" (if (seq waiting)
                         (str "proposed, needs " (str/join ", " waiting))
                         "proposed")]
      ["➖" st])))

(defn group-status-badge [nodes]
  (let [total (count nodes)
        done (count (filter done-node? nodes))
        open-count (count (filter open-node? nodes))]
    (cond
      (zero? open-count) (str "✅ " done "/" total)
      (pos? done) (str "🟡 " done "/" total " done")
      :else (str "📋 " done "/" total " done"))))

(defn render-tree-entries [base-dir nodes graph open-only? prefix]
  (let [entries (topo-order (entries-in base-dir nodes))
        filtered (if open-only?
                   (filter #(some open-node? (:descendants %)) entries)
                   entries)
        cnt (count filtered)]
    (mapcat (fn [idx entry]
              (let [last? (= idx (dec cnt))
                    branch (if last? "└── " "├── ")
                    child-prefix (str prefix (if last? "    " "│   "))]
                (if-let [n (:node entry)]
                  (let [[icon detail] (node-status-badge n graph)]
                    [(str prefix branch icon " " (node-title n) " `" (:id n) "` [" detail "]")])
                  (let [subdir (str base-dir "/" (:name entry))
                        header (str prefix branch (:label entry) "/ (" (group-status-badge (:descendants entry)) ")")]
                    (cons header
                          (render-tree-entries subdir (:descendants entry) graph open-only? child-prefix))))))
            (range cnt)
            filtered)))

(defn status-report
  "Render a hierarchical status report for all plans or one named plan."
  [graph {:keys [plan-filter open-only?]}]
  (let [nodes (vec (vals graph))
        by-plan (group-by :plan nodes)
        all-plans (sort (keys by-plan))
        selected (if plan-filter
                   (filter #(or (= % plan-filter) (= (fs/file-name %) plan-filter)) all-plans)
                   all-plans)
        blocks (keep (fn [p]
                       (let [pnodes (get by-plan p)
                             visible (if open-only? (filter open-node? pnodes) pnodes)]
                         (when (seq visible)
                           (let [header (str p "/ (" (group-status-badge pnodes) ")")
                                 lines (render-tree-entries p pnodes graph open-only? "")]
                             (str/join "\n" (cons header lines))))))
                     selected)]
    (cond
      (and plan-filter (empty? selected))
      {:error (str "no plan named `" plan-filter "`")}

      (empty? blocks)
      {:output "No matching plans.\n"}

      :else
      {:output (str (str/join "\n\n" blocks) "\n")})))

;; CLI argument parsing with babashka.cli

(def cli-spec
  {:plans {:coerce :string
           :default default-plans-dir
           :desc "Root directory of the plan graph"}
   :open  {:coerce :boolean
           :default false
           :desc "Show only open nodes (status command)"}
   :help  {:alias :h
           :coerce :boolean
           :desc "Show usage help"}})

(defn parse-args
  "Parse `[command [plan] [--open] [--plans <dir>]]` using `babashka.cli` into options map or `{:error ...}`."
  [argv]
  (try
    (let [{:keys [opts args]} (cli/parse-args argv {:spec cli-spec :restrict true})
          [cmd plan-filter & extra] args]
      (cond
        (:help opts)
        {:help true}

        (nil? cmd)
        {:error usage-line}

        (not (contains? #{"check" "ready" "status"} cmd))
        {:error (str "unknown command: " cmd)}

        (seq extra)
        {:error (str "unexpected argument: " (first extra))}

        (and plan-filter (not (contains? #{"check" "status"} cmd)))
        {:error (str "unexpected argument: " plan-filter)}

        (and (:open opts) (not= "status" cmd))
        {:error "--open is only valid with status"}

        (str/blank? (:plans opts))
        {:error "--plans requires a directory argument"}

        :else
        {:command cmd
         :plan-filter plan-filter
         :open-only? (boolean (:open opts))
         :plans (:plans opts)}))
    (catch clojure.lang.ExceptionInfo e
      {:error (ex-message e)})))

;; The shell: the only functions that touch the file system or the streams

(defn rel-posix [root path]
  (str/replace (str (fs/relativize root path)) "\\" "/"))

(defn discover-plan-dirs
  "Return sequence of `[plan-name dir-path]` for every plan under `root` (including `archive/<plan>`)."
  [root-path]
  (let [top-dirs (->> (fs/list-dir root-path)
                      (filter fs/directory?)
                      (sort-by fs/file-name))]
    (mapcat (fn [d]
              (let [dname (fs/file-name d)]
                (if (= "archive" dname)
                  (for [sub (->> (fs/list-dir d) (filter fs/directory?) (sort-by fs/file-name))]
                    [(str "archive/" (fs/file-name sub)) sub])
                  [[dname d]])))
            top-dirs)))

(defn readme-file? [path]
  (= "readme.md" (str/lower-case (fs/file-name path))))

(defn read-plan
  "Read all plan nodes (optionally filtered to one plan) and stray markdown files under `root`."
  ([root] (read-plan root nil))
  ([root plan-filter]
   (let [root-path (fs/path root)
         all-plan-dirs (discover-plan-dirs root-path)
         plan-dirs (if plan-filter
                     (filter (fn [[pname _]]
                               (or (= pname plan-filter) (= (fs/file-name pname) plan-filter)))
                             all-plan-dirs)
                     all-plan-dirs)
         node-paths (for [[plan-name dir] plan-dirs
                          path (sort (fs/glob dir "**.md"))
                          :when (not (readme-file? path))]
                      [plan-name path])
         files (mapv (fn [[plan path]]
                       (let [text (slurp (str path))
                             [block fm-problems] (frontmatter text)
                             [doc yaml-problems] (if block (parse-yaml-block block) [nil []])]
                         {:plan plan
                          :relpath (rel-posix root-path path)
                          :stem (fs/strip-ext (fs/file-name path))
                          :document doc
                          :problems (into fm-problems yaml-problems)}))
                     node-paths)
         strays (if plan-filter
                  []
                  (vec (for [path (sort (fs/glob root-path "*.md"))
                             :when (not (readme-file? path))]
                         (rel-posix root-path path))))]
     {:files files :strays strays :matched-plans (count plan-dirs)})))

(defn -main [& argv]
  (let [parsed (parse-args argv)]
    (cond
      (:help parsed)
      (do (println usage-line)
          0)

      (:error parsed)
      (do (binding [*out* *err*] (println (str "error: " (:error parsed))))
          2)

      (not (fs/directory? (:plans parsed)))
      (do (binding [*out* *err*] (println (str "error: no plan folder at " (:plans parsed))))
          2)

      :else
      (let [root (fs/path (:plans parsed))
            raw (read-plan root (:plan-filter parsed))]
        (if (and (:plan-filter parsed) (zero? (:matched-plans raw)))
          (do (binding [*out* *err*] (println (str "error: no plan named `" (:plan-filter parsed) "`")))
              2)
          (let [[graph load-problems] (build raw)
                problems (into load-problems (check graph))]
            (when (= "ready" (:command parsed))
              (doseq [n (ready graph)]
                (println (:id n))))
            (binding [*out* *err*]
              (doseq [problem problems]
                (println problem)))
            (if (seq problems)
              1
              (case (:command parsed)
                "status"
                (let [{:keys [output error]} (status-report graph parsed)]
                  (if error
                    (do (binding [*out* *err*] (println (str "error: " error))) 2)
                    (do (print output) (flush) 0)))

                0))))))))

(when (= *file* (System/getProperty "babashka.file"))
  (System/exit (apply -main *command-line-args*)))
