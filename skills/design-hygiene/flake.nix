{
  description = "design-hygiene: Agent skill — software design, functional-first language choice, complete shipped defaults with sparse overrides, declarative reconciliation, ideal-then-compromise decisions, implicit model discovery, data over control flow, parsers over regex, precedent-based naming, prefactoring, no inline files, and readable line breaks";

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
      skillName = "design-hygiene";
      src = ./.;
      extraDirs = [
        "harness"
        "model-tiers"
      ];
    };
}
