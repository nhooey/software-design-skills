{
  description = "software-design-declarative-plan-graph: Agent skill — model project plans as a declarative nested graph of Markdown nodes with observed state, desired state, and idempotent transitions";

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
      skillName = "software-design-declarative-plan-graph";
      src = ./.;
      extraDirs = [
        "harness"
        "model-tiers"
      ];
    };
}
