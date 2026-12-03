{
  description = "design-hygiene-names-from-precedent: Agent skill — before coining a name for a tool, option, file, package or concept, check what the wider ecosystem and the immediate stack already call it, and use that name with its meaning";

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
      skillName = "design-hygiene-names-from-precedent";
      src = ./.;
    };
}
