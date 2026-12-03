(ns plans-check-hook
  "PostToolUse hook helper: run `plans check` after an edit to a plan node.

  Invoked by plans-check-hook.sh once the written path is known to be a node
  under a plan root:

    bb <scripts-dir>/plans_check_hook.clj <project root> <plan root> <node path within it>

  with the hook's JSON input on stdin. Invokes the Nix-packaged `plans` CLI
  (from `PLANS_BIN` when set, else `plans` on `PATH`).

  Everything above `;; The shell` is pure: it takes values and returns new ones."
  (:require [babashka.fs :as fs]
            [babashka.process :as p]
            [cheshire.core :as json]
            [clj-yaml.core :as yaml]
            [clojure.string :as str]))

(def skill "software-design-declarative-plan-graph")
(def session-id-re #"^[A-Za-z0-9_-]{1,128}$")
(def cycle-re #"^`[a-z-]+` cycle: (.*)$")
(def index-prefix-re #"^(\d+)\s+(.*)$")

;; The pure core

(defn readme-file?
  "Return true when `path` is a `readme.md` overview file (case-insensitive)."
  [path]
  (= "readme.md" (str/lower-case (fs/file-name path))))

(defn derive-id
  "Derive a node ID from a filename stem: strip an optional leading `NN ` index and turn spaces to dashes."
  [stem]
  (let [base (if-let [[_ _ rest-name] (re-matches index-prefix-re stem)]
               rest-name
               stem)]
    (-> base str/trim (str/replace #"\s+" "-") str/lower-case)))

(defn extract-explicit-id
  "Extract an explicit frontmatter `id` from raw Markdown text, or return nil."
  [text]
  (let [lines (str/split-lines (or text ""))]
    (when (and (seq lines) (= "---" (str/trim (first lines))))
      (when-let [end (first (keep-indexed (fn [idx line]
                                            (when (= "---" (str/trim line))
                                              (inc idx)))
                                          (rest lines)))]
        (try
          (let [block (str (str/join "\n" (cons "---" (subvec (vec lines) 1 end))) "\n")
                doc (yaml/parse-string block :keywords false)
                id (when (map? doc) (get doc "id"))]
            (when (and (string? id) (not (str/blank? id)))
              id))
          (catch Exception _ nil))))))

(defn parse-problems
  "Split `plans check` stderr output into non-blank finding lines."
  [stderr-text]
  (->> (str/split-lines (or stderr-text ""))
       (remove str/blank?)
       vec))

(defn names-file
  "Whether a finding is about the node at `rest-path`: it opens on its path, or its ID is in a cycle."
  ([problem rest-path] (names-file problem rest-path nil))
  ([problem rest-path node-id]
   (let [cycle-match (re-matches cycle-re problem)
         target-id (or node-id (derive-id (fs/strip-ext (fs/file-name rest-path))))]
     (or (str/starts-with? problem (str rest-path ":"))
         (boolean (and cycle-match
                       (some #(= target-id %) (str/split (second cycle-match) #" → "))))))))

(defn choose
  "The findings to report: the written file's own, and the others not yet reported, if it has none."
  ([problems rest-path reported] (choose problems rest-path reported nil))
  ([problems rest-path reported node-id]
   (let [own (vec (filter #(names-file % rest-path node-id) problems))
         others (if (seq own)
                  []
                  (vec (filter #(and (not (names-file % rest-path node-id))
                                     (not (contains? reported %)))
                               problems)))]
     [own others])))

(defn remembered
  "What counts as reported after this write: only findings still standing, so one that returns is shown again."
  [problems reported shown]
  (let [shown-set (set shown)]
    (set (filter #(or (contains? reported %) (contains? shown-set %)) problems))))

(defn message [folder rest-path own others]
  (when (or (seq own) (seq others))
    (str/join
     "\n"
     (concat
      [(str "Plans check (`" skill "`) after writing " folder "/" rest-path ", which the edit leaves inconsistent:")]
      (map #(str "- " %) own)
      (when (seq others) [(str "Elsewhere in " folder "/:")])
      (map #(str "- " %) others)
      ["The edit went ahead. Fix these, or carry on if later nodes will; once the graph is done, run `plans check`."]))))

(defn output [text]
  (when text
    {:hookSpecificOutput {:hookEventName "PostToolUse"
                          :additionalContext text}}))

;; The shell

(defn reported-path [session]
  (let [data (System/getenv "CLAUDE_PLUGIN_DATA")]
    (when (and (not (str/blank? data))
               (string? session)
               (re-matches session-id-re session))
      (fs/path data "plans-check" session))))

(defn read-reported [path]
  (if (and path (fs/regular-file? path))
    (try
      (->> (slurp (str path)) str/split-lines (remove str/blank?) set)
      (catch Exception _ #{}))
    #{}))

(defn write-reported [path reported]
  (when path
    (try
      (fs/create-dirs (fs/parent path))
      (spit (str path) (str/join "" (map #(str % "\n") (sort reported))))
      (catch Exception _ nil))))

(defn run-plans-check [plans-root]
  (let [plans-bin (let [env-bin (System/getenv "PLANS_BIN")]
                    (if (and env-bin (not (str/blank? env-bin)))
                      env-bin
                      "plans"))
        res (p/shell {:out :string :err :string :continue true}
                     plans-bin "check" "--plans" (str plans-root))]
    (if (= 1 (:exit res))
      (parse-problems (:err res))
      [])))

(defn -main [& argv]
  (if (not= 3 (count argv))
    0
    (let [[root folder rest-path] argv]
      (if (readme-file? rest-path)
        0
        (let [event (try
                      (let [raw (slurp *in*)]
                        (if (str/blank? raw) {} (json/parse-string raw)))
                      (catch Exception _ {}))
              store (reported-path (when (map? event) (get event "session_id")))
              plans-root (fs/path root folder)
              node-path (fs/path plans-root rest-path)]
          (try
            (let [problems (run-plans-check plans-root)
                  node-id (when (fs/regular-file? node-path)
                            (extract-explicit-id (slurp (str node-path))))
                  reported (read-reported store)
                  [own others] (choose problems rest-path reported node-id)
                  after (remembered problems reported (into own others))]
              (when (not= after reported)
                (write-reported store after))
              (when-let [result (output (message folder rest-path own others))]
                (println (json/generate-string result))))
            (catch Exception _ nil))
          0)))))

(when (= *file* (System/getProperty "babashka.file"))
  (System/exit (apply -main *command-line-args*)))
