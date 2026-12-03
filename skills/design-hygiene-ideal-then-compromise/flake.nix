{
  description = "design-hygiene-ideal-then-compromise: Agent skill — design the ideal solution with no regard for the status quo, then put each compromise that ships sooner to the user as a decision, and record every one taken as a plan node so it can be made ideal later";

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
      skillName = "design-hygiene-ideal-then-compromise";
      src = ./.;
    };
}
