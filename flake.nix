{
  description = "Discord bot (squint + Cloudflare Workers)";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs = { nixpkgs, ... }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" "aarch64-darwin" ];
      forAllSystems = f:
        nixpkgs.lib.genAttrs systems (system: f nixpkgs.legacyPackages.${system});
    in
    {
      devShells = forAllSystems (pkgs: {
        default = pkgs.mkShell {
          packages = [
            pkgs.nodejs
            pkgs.wrangler
            pkgs.clojure      # clojure-lsp がクラスパス取得に使う
            pkgs.clojure-lsp
          ];

          # npm で入れた squint を直接呼べるようにする
          shellHook = ''
            export PATH="$PATH:$PWD/node_modules/.bin"
          '';
        };
      });
    };
}
