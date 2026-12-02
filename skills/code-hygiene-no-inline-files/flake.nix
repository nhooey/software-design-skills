{
  description = "code-hygiene-no-inline-files: Agent skill — keep a script, document or program that is a file in its own right in a file with its proper extension, included from the code that uses it, never inlined as a string in Nix, Clojure, Python or shell";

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
      skillName = "code-hygiene-no-inline-files";
      src = ./.;
    };
}
