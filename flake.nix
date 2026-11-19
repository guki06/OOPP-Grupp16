{
  description = "Java dev shell";

  inputs.nixpkgs.url = "github:nixos/nixpkgs?ref=nixos-unstable";

  outputs =
    { self, nixpkgs }:
    let
      system = "x86_64-linux";
      pkgs = import nixpkgs { inherit system; };
      jdk = pkgs.jdk21;
    in
    {
      devShells.${system}.default = pkgs.mkShell {
        packages = [
          jdk
          (pkgs.maven.override { jdk_headless = jdk; })
        ];

        # JavaFX's Maven-provided native libraries need these at runtime.
        LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath [
          pkgs.gtk3
          pkgs.glib
          pkgs.pango
          pkgs.cairo
          pkgs.gdk-pixbuf
          pkgs.at-spi2-core
          pkgs.libx11
          pkgs.libxcursor
          pkgs.libxrandr
          pkgs.libxinerama
          pkgs.libxi
          pkgs.libxtst
          pkgs.libxxf86vm
          pkgs.libglvnd
        ] + ":/run/opengl-driver/lib";
      };
    };
}
