{
  description = "code-hygiene-line-breaks-for-reading: Agent skill — break lines in code and config for the reader, never to save lines, with one-element-per-line config lists and formatter guidance";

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
      skillName = "code-hygiene-line-breaks-for-reading";
      src = ./.;
    };
}
