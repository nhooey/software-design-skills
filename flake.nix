{
  description = "software-design-skills: Agent skills for how software is designed, such as complete shipped defaults with sparse user overrides, as a Nix flake";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    systems.url = "github:nix-systems/default";
    flake-parts = {
      url = "github:hercules-ci/flake-parts";
      inputs.nixpkgs-lib.follows = "nixpkgs";
    };
    # Declared explicitly even though `agent-skills-nix` already pulls in
    # `treefmt-nix` transitively: this flake owns its formatter toolchain
    # rather than borrowing a dependency's. The consumer below `follows` this
    # input so the whole tree resolves to one version.
    treefmt-nix = {
      url = "github:numtide/treefmt-nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
    # `agent-skills-nix` is the builder library, not a skill — it turns skill
    # directories into installable flakes and aggregates them, and exports the
    # `flakeModules.devshellSkills` flake-parts module that wires the dev shell
    # below (motd + install-skills startup + the ci/dev/maintenance command
    # trio + the reap-skills/update-skills-devshell pair). That module bundles
    # numtide/devshell, so this flake needs no `devshell` input of its own. It
    # carries zero skill inputs, so keeping it here does not drag the skill mesh
    # into the root lock; the dev-shell skill sources live only in the
    # `skills-devshell/` sub-flake's lock and are invoked at RUNTIME.
    agent-skills-nix = {
      url = "github:nhooey/agent-skills-nix";
      inputs = {
        nixpkgs.follows = "nixpkgs";
        treefmt-nix.follows = "treefmt-nix";
      };
    };
    document-skills = {
      url = "github:nhooey/document-skills";
      inputs = {
        nixpkgs.follows = "nixpkgs";
        treefmt-nix.follows = "treefmt-nix";
        agent-skills-nix.follows = "agent-skills-nix";
      };
    };
  };

  outputs =
    {
      nixpkgs,
      flake-parts,
      agent-skills-nix,
      ...
    }@inputs:
    let
      # The skills this repo outputs: every skill under ./skills built into
      # per-skill packages plus the base install/preview apps. The dev-shell
      # skill set is NOT an output here — it lives in the `skills-devshell/`
      # sub-flake and is invoked at runtime by the dev shell below.
      base = agent-skills-nix.lib.mkAllSkillsFlake {
        inherit nixpkgs;
        source = import ./source.nix;
        skillsDir = ./skills;
        packagePrefix = "agent-skill-";
        # Ship the reference pages a SKILL.md links beside it (examples.md,
        # commands.md, ...); by default only SKILL.md, references/ and
        # scripts/ are installed. Lower-case names only, so a skill's
        # README.md stays in the repo for people instead of being installed.
        extraDirs = [
          "harness"
          "model-tiers"
        ];
        extraFiles = [ "[a-z]*.md" ];
        # Name the aggregate by owner+topic (agent-skills-nhooey-software-design-all)
        # rather than the owner-wide `agent-skills-nhooey-all`. The owner-wide
        # key would collide across all repos this owner publishes under
        # agent-skills-nixpkgs / nur-packages' last-write-wins `//` merge; the
        # owner+topic name is resolvable and unique, mirroring git-skills's
        # `agent-skills-nhooey-git-all`. The aggregate carries the home-manager
        # `isFlakeSkillsEnv` passthru itself, so `default` is directly
        # installable.
        name = "agent-skills-nhooey-software-design-all";
      };
    in
    flake-parts.lib.mkFlake { inherit inputs; } {
      systems = import inputs.systems;
      imports = [
        # Bundles numtide/devshell + the whole dev-shell skills convention
        # (motd, install-skills startup, the ci/dev/maintenance command trio,
        # and the reap-skills/update-skills-devshell pair). Configured via the
        # `agent-skills-nix.devshellSkills` options block below. The dev-shell
        # skill set (agent-skills-nixpkgs' `skill-collections` combination) is defined in the runtime `skills-devshell/` sub-flake
        # and invoked at RUNTIME, never as a root input, so this repo keeps zero
        # skill inputs in its own lock.
        inputs.agent-skills-nix.flakeModules.devshellSkills
        inputs.treefmt-nix.flakeModule
      ];

      # Keep software-design-skills' custom banner; the module's generated motd is
      # overridden by passing `motd` here.
      agent-skills-nix.devshellSkills = {
        name = "software-design-skills";
        motd = ''
          {bold}{14}🚀 Entering software-design-skills dev shell{reset}
          Run {bold}menu{reset} to list available commands.
        '';
      };
      perSystem =
        { system, pkgs, ... }:
        let
          batsWithLibraries = pkgs.bats.withLibraries (p: [
            p.bats-support
            p.bats-assert
          ]);

          # Nix-pinned Clojure JARs for the Babashka `plans` CLI and its test suite.
          plansClasspath = pkgs.lib.concatStringsSep ":" [
            (pkgs.fetchurl {
              url = "https://repo.clojars.org/metosin/malli/0.20.4/malli-0.20.4.jar";
              hash = "sha256-iEAXd9gINr9al8uWgi/J3IsYgNiylivRevwL/IvuQ7o=";
            })
            (pkgs.fetchurl {
              url = "https://repo.clojars.org/aysylu/loom/1.0.2/loom-1.0.2.jar";
              hash = "sha256-SIXsyrt3R7ZhkS99WFr25ANHL/a7dJ0/kfTUTREMkdY=";
            })
            (pkgs.fetchurl {
              url = "https://repo.clojars.org/borkdude/dynaload/0.3.5/dynaload-0.3.5.jar";
              hash = "sha256-CIfAzbmvzs18SW6iWKMuQ6py52bz8GMuG9D1JFyowkw=";
            })
          ];

          plansScripts = pkgs.lib.fileset.toSource {
            root = ./skills/software-design-declarative-plan-graph/scripts;
            fileset = ./skills/software-design-declarative-plan-graph/scripts;
          };

          # Nix-wrapped Babashka `plans` CLI with pinned classpath and zero runtime downloads.
          plans = pkgs.writeShellApplication {
            name = "plans";
            runtimeInputs = [
              pkgs.babashka
              pkgs.git
            ];
            text = ''
              exec bb -cp "${plansClasspath}:${plansScripts}" "${plansScripts}/plans.clj" "$@"
            '';
          };

          # Self-contained post-edit hook wrapper wired to `packages.<system>.plans`.
          plans-check-hook = pkgs.writeShellApplication {
            name = "plans-check-hook";
            runtimeInputs = [
              pkgs.babashka
              plans
            ];
            text = ''
              export PLANS_BIN="${pkgs.lib.getExe plans}"
              exec "${plansScripts}/plans-check-hook.sh" "$@"
            '';
          };

          # The repository's own commands (test / list / update-locks). `nix`
          # is left to the caller's PATH so the tool runs the user's Nix.
          design-skills = pkgs.writeShellApplication {
            name = "design-skills";
            runtimeInputs = [
              batsWithLibraries
              pkgs.gawk
              pkgs.git
              pkgs.yq-go
            ];
            text = builtins.readFile ./scripts/design-skills.sh;
          };
        in
        {
          packages = base.packages.${system} // {
            inherit plans plans-check-hook;
          };

          apps = base.apps.${system};

          devshells.default.commands = [
            {
              category = "dev";
              name = "design-skills";
              package = design-skills;
              help = "Run the bats tests, list skills, update each skill's flake.lock";
            }
            {
              category = "dev";
              name = "plans";
              package = plans;
              help = "Validate and inspect declarative plan trees under plans/";
            }
          ];

          # Babashka unit and hook tests for `software-design-declarative-plan-graph`.
          checks.plans =
            pkgs.runCommand "software-design-declarative-plan-graph-tests"
              {
                src = pkgs.lib.fileset.toSource {
                  root = ./.;
                  fileset = pkgs.lib.fileset.unions [
                    ./skills/software-design-declarative-plan-graph/scripts
                    ./tests/software-design-declarative-plan-graph
                  ];
                };
                nativeBuildInputs = [
                  pkgs.babashka
                  pkgs.bash
                  pkgs.git
                  plans
                ];
              }
              ''
                export HOME=$TMPDIR
                export PLANS_BIN="${pkgs.lib.getExe plans}"
                cd "$src/tests/software-design-declarative-plan-graph"
                bb -cp "${plansClasspath}:../../skills/software-design-declarative-plan-graph/scripts:." test
                touch "$out"
              '';

          # The bats suite under tests/: each skill's frontmatter, every
          # relative link in the tracked Markdown, each preferences section's
          # command line, and design-skills' argument parsing.
          checks.bats =
            pkgs.runCommand "software-design-skills-bats"
              {
                src = pkgs.lib.fileset.toSource {
                  root = ./.;
                  fileset = pkgs.lib.fileset.unions [
                    (pkgs.lib.fileset.fileFilter (file: file.hasExt "md") ./.)
                    ./scripts
                    ./tests
                  ];
                };
                nativeBuildInputs = [
                  batsWithLibraries
                  pkgs.gawk
                  pkgs.yq-go
                ];
              }
              ''
                bats --print-output-on-failure "$src/tests"
                touch "$out"
              '';

          # `nix fmt` runs nixfmt over `.nix`, prettier over `.md` / `.yaml`, and
          # shfmt and shellcheck over `.sh`; the module also surfaces a
          # `checks.${system}.treefmt` so `nix flake check` fails on any
          # unformatted file. prettier's includes are pinned to markdown and
          # YAML so it leaves JSON files alone — add formatters here as other
          # tracked file types arrive.
          treefmt = {
            projectRootFile = "flake.nix";
            programs.nixfmt.enable = true;
            programs.prettier.enable = true;
            programs.shellcheck.enable = true;
            programs.shfmt.enable = true;
            settings.formatter.prettier.includes = [
              "*.md"
              "*.yaml"
              "*.yml"
            ];
            settings.formatter.markdown-sentence-per-line = {
              command = pkgs.lib.getExe inputs.document-skills.packages.${system}.markdown-sentence-per-line;
              includes = [ "*.md" ];
            };
          };

          # The devshellSkills module (imported above) supplies this devShell's
          # name, motd, the install-skills startup that reconciles the runtime
          # `skills-devshell/` sub-flake at project scope, the ci/dev/maintenance
          # command trio (check / fmt / update-flake), and the skills commands
          # (reap-skills / update-skills-devshell). The `devshells.default`
          # block above adds this repo's own design-skills tool to that menu.
        };
    };
}
