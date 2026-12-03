{
  description = "design-hygiene-find-implicit-models: Agent skill — find the lifecycles, sources of truth, protocols, bounds and supervisors a codebase runs without naming them, write them down, and make one explicit only when that deletes code or illegal states";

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
      skillName = "design-hygiene-find-implicit-models";
      src = ./.;
    };
}
