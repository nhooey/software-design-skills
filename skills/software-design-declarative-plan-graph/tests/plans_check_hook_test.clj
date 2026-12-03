(ns plans-check-hook-test
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [cheshire.core :as json]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [plans-check-hook :as hook]))

(def hook-script
  (str (fs/canonicalize "../scripts/plans-check-hook.sh")))

(def missing-finding "p/a.md: `part-of` names `gone`, which has no node")
(def other-finding "p/b.md: `kind`: missing required key")

(deftest choice-logic
  (is (= [[missing-finding] []]
         (hook/choose [missing-finding other-finding] "p/a.md" #{})))
  (let [later "p/c.md: `title`: missing required key"]
    (is (= [[] [later]]
           (hook/choose [other-finding later] "p/a.md" #{other-finding}))))
  (let [cycle "`needs` cycle: a → b → a"]
    (is (true? (hook/names-file cycle "gating/b.md")))
    (is (false? (hook/names-file cycle "p/c.md")))
    (is (false? (hook/names-file "p/ab.md: `kind`: missing required key" "p/a.md"))))
  (is (= #{other-finding}
         (hook/remembered [other-finding] #{missing-finding other-finding} [])))
  (is (= "custom-id"
         (hook/extract-explicit-id "---\nid: custom-id\ntitle: T\n---\n")))
  (is (true? (hook/readme-file? "readme.md")))
  (is (true? (hook/readme-file? "some-plan/README.md")))
  (is (true? (hook/readme-file? "some-plan/02 Transitions/ReadMe.MD")))
  (is (false? (hook/readme-file? "some-plan/01 Goal.md"))))

(defn- with-e2e [f]
  (let [tmp (fs/canonicalize (fs/create-temp-dir {:prefix "plans-hook-test-"}))
        home (fs/path tmp "home")
        data (fs/path tmp "data")
        project (fs/path tmp "project")
        plans-dir (fs/path project "plans")]
    (try
      (fs/create-dirs home)
      (fs/create-dirs plans-dir)
      (f {:tmp tmp :home home :data data :project project :plans plans-dir})
      (finally
        (fs/delete-tree tmp)))))

(defn- write-raw-node [plans-dir rel meta-map]
  (let [full-meta (merge {"title" "T" "state" "approved" "kind" "transition"} meta-map)
        path (fs/path plans-dir rel)]
    (fs/create-dirs (fs/parent path))
    (spit (str path)
          (str "---\n"
               (apply str (for [[k v] full-meta] (str k ": " v "\n")))
               "---\n\n# T\n"))
    path))

(defn- run-hook [{:keys [home data project]} path & {:keys [session tool path-env]
                                                    :or {session "s1" tool "Write" path-env (System/getenv "PATH")}}]
  (let [event {:session_id session
               :hook_event_name "PostToolUse"
               :tool_name tool
               :tool_input {:file_path (str path) :content "x"}}
        env (cond-> {"PATH" path-env
                     "HOME" (str home)
                     "CLAUDE_PLUGIN_DATA" (str data)
                     "CLAUDE_PROJECT_DIR" (str project)}
              (System/getenv "PLANS_BIN")
              (assoc "PLANS_BIN" (System/getenv "PLANS_BIN")))
        res (p/shell {:in (json/generate-string event)
                      :out :string
                      :err :string
                      :env env}
                     "bash" hook-script)]
    (is (= 0 (:exit res)))
    (is (= "" (:err res)))
    (:out res)))

(defn- hook-context [out]
  (let [parsed (json/parse-string out true)
        ho (:hookSpecificOutput parsed)]
    (is (= "PostToolUse" (:hookEventName ho)))
    (:additionalContext ho)))

(deftest end-to-end-hook
  (with-e2e
    (fn [{:keys [plans] :as env}]
      (let [path (write-raw-node plans "p/child.md" {"part-of" "nowhere"})
            text (hook-context (run-hook env path :tool "Edit"))]
        (is (str/includes? text "p/child.md: `part-of` names `nowhere`, which has no node"))
        (is (str/includes? text "plans/p/child.md"))
        (is (str/includes? text "software-design-declarative-plan-graph")))))
  (with-e2e
    (fn [{:keys [plans] :as env}]
      (write-raw-node plans "p/01 Desired state/parent.md" {"kind" "desired-state"})
      (let [path (write-raw-node plans "p/02 Transitions/child.md" {"part-of" "parent"})]
        (is (= "" (run-hook env path))))))
  (with-e2e
    (fn [{:keys [tmp project plans] :as env}]
      (let [stub (fs/path tmp "bin")
            marker (fs/path tmp "ran")]
        (fs/create-dirs stub)
        (spit (str (fs/path stub "bb")) (str "#!/bin/sh\ntouch " marker "\n"))
        (fs/set-posix-file-permissions (fs/path stub "bb") "rwxr-xr-x")
        (write-raw-node plans "p/child.md" {"part-of" "nowhere"})
        (doseq [outside [(fs/path project "docs" "notes.md")
                         (fs/path project "plans.clj")]]
          (is (= "" (run-hook env outside :path-env (str stub)))))
        (is (not (fs/exists? marker)))
        (doseq [readme [(fs/path plans "readme.md")
                        (fs/path plans "README.md")
                        (fs/path plans "some-plan" "readme.md")
                        (fs/path plans "some-plan" "02 Transitions" "readme.md")]]
          (is (= "" (run-hook env readme))))
        (is (not= "" (run-hook env (fs/path plans "p" "child.md")))))))
  (with-e2e
    (fn [{:keys [plans] :as env}]
      (write-raw-node plans "p/broken.md" {"needs" "[gone]"})
      (write-raw-node plans "p/parent.md" {"kind" "desired-state"})
      (let [first-node (write-raw-node plans "p/first.md" {"part-of" "parent"})]
        (is (str/includes? (hook-context (run-hook env first-node)) "p/broken.md: `needs` names `gone`"))
        (is (= "" (run-hook env first-node)))
        (is (= "" (run-hook env (write-raw-node plans "p/second.md" {"part-of" "parent"}))))
        (let [own (hook-context (run-hook env (write-raw-node plans "p/third.md" {"part-of" "missing"})))]
          (is (not (str/includes? own "broken.md"))))
        (is (str/includes? (hook-context (run-hook env first-node :session "s2")) "broken.md")))))
  (with-e2e
    (fn [{:keys [project] :as env}]
      (let [prefs (fs/path project ".agents" "skills" "software-design-declarative-plan-graph.preferences.md")
            custom-plans (fs/path project "docs" "plans")]
        (fs/create-dirs (fs/parent prefs))
        (spit (str prefs) "- Plan root: `docs/plans/`\n")
        (fs/create-dirs custom-plans)
        (let [path (write-raw-node custom-plans "p/x.md" {"needs" "[gone]"})]
          (is (str/includes? (hook-context (run-hook env path)) "docs/plans/p/x.md"))
          (is (= "" (run-hook env (fs/path project "plans" "p" "y.md")))))))))
