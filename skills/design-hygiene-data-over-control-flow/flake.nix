{
  description = "design-hygiene-data-over-control-flow: Agent skill — fold static key-to-value mappings, classification tiers, status metadata, and uniform dispatch rules into data queried by one small lookup function rather than chains of constant-returning branches";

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
      skillName = "design-hygiene-data-over-control-flow";
      src = ./.;
    };
}
