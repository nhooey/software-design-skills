{
  inputs,
  ...
}:
{
  imports = [
    inputs.devshell.flakeModule
    inputs.treefmt-nix.flakeModule
  ];

  perSystem =
    { system, pkgs, ... }:
    let
      batsWithLibraries = pkgs.bats.withLibraries (p: [
        p.bats-support
        p.bats-assert
      ]);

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
        text = builtins.readFile ../scripts/design-skills.sh;
      };
    in
    {
      devshells.default = {
        name = "software-design-skills";
        motd = ''
          {bold}{14}🚀 Entering software-design-skills dev shell{reset}
          Run {bold}menu{reset} to list available commands.
        '';
        commands = [
          # ci
          {
            category = "ci";
            name = "check";
            command = "nix flake check";
            help = "Run all flake checks (treefmt and bats)";
          }

          # dev
          {
            category = "dev";
            name = "design-skills";
            package = design-skills;
            help = "Run the bats tests and list skills";
          }
          {
            category = "dev";
            name = "fmt";
            command = "nix fmt";
            help = "Format Nix, Markdown, YAML, and shell files";
          }

          # maintenance
          {
            category = "maintenance";
            name = "update-flake";
            command = "nix flake update";
            help = "Update root flake.lock";
          }
        ];
      };

      # The bats suite under tests/: each skill's frontmatter, every
      # relative link in the tracked Markdown, each preferences section's
      # command line, and design-skills' argument parsing.
      checks.bats =
        pkgs.runCommand "software-design-skills-bats"
          {
            src = pkgs.lib.fileset.toSource {
              root = ../.;
              fileset = pkgs.lib.fileset.unions [
                (pkgs.lib.fileset.fileFilter (file: file.hasExt "md") ../.)
                ../scripts
                ../tests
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

      # `nix fmt` runs nixfmt over `.nix`, yamlfmt over `.yaml` / `.yml`,
      # markdown-sentence-per-line over `.md`, and shfmt and shellcheck
      # over `.sh`; the module also surfaces a `checks.${system}.treefmt`
      # so `nix flake check` fails on any unformatted file.
      treefmt = {
        projectRootFile = "flake.nix";
        programs = {
          nixfmt.enable = true;
          shellcheck.enable = true;
          shfmt.enable = true;
          yamlfmt.enable = true;
        };
        settings.formatter = {
          shellcheck.excludes = [ ".envrc" ];
          markdown-sentence-per-line = {
            command = pkgs.lib.getExe inputs.document-skills.packages.${system}.markdown-sentence-per-line;
            includes = [ "*.md" ];
          };
        };
      };
    };
}
