{
  description = "software-design-declarative-plan-graph: Agent skill — model project plans as a declarative nested graph of Markdown nodes with observed state, desired state, and idempotent transitions";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    agent-skill-flake.url = "github:nhooey/agent-skill-flake";
    agent-skill-flake.inputs.nixpkgs.follows = "nixpkgs";
  };

  outputs =
    { nixpkgs, agent-skill-flake, ... }:
    agent-skill-flake.lib.mkSkillFlake {
      inherit nixpkgs;
      source = import ../../source.nix;
      skillName = "software-design-declarative-plan-graph";
      src = ./.;
    };
}
