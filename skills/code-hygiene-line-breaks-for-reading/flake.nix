{
  description = "code-hygiene-line-breaks-for-reading: Agent skill — break lines in code and config for the reader, never to save lines, with one-element-per-line config lists and formatter guidance";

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
      skillName = "code-hygiene-line-breaks-for-reading";
      src = ./.;
    };
}
