{
  description = "software-design-group-by-precedence: Agent skill — composable facet precedence bars, click-stable hierarchical grouping, automatic column hiding, and pure projection across GUI and TUI views";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    agent-skills-nix = {
      url = "github:nhooey/agent-skills-nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
  };

  outputs =
    { nixpkgs, agent-skills-nix, ... }:
    agent-skills-nix.lib.mkSkillFlake {
      inherit nixpkgs;
      source = import ../../source.nix;
      skillName = "software-design-group-by-precedence";
      src = ./.;
    };
}
