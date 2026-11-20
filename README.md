# Budget App

A Java desktop app built with JavaFX, structured with the Model-View-Controller (MVC) pattern.

## Requirements

A JDK, version 21 or later. You don't need to install Maven: the included Maven wrapper (`mvnw`) downloads the right version the first time you run it.

On Windows, use `mvnw.cmd` instead of `./mvnw` in the commands below.

## Running

Run directly via Maven (recompiles only changed files):

```
./mvnw compile exec:java
```

Build and run a jar file that includes all dependencies:

```
./mvnw package
java -jar target/budget-app-1.0-SNAPSHOT.jar
```

## Testing and formatting

Run the tests:

```
./mvnw test
```

Java files use [google-java-format](https://github.com/google/google-java-format) 1.28.0 (Google style, two-space indentation), enforced by Spotless. Format all Java files with:

```
./mvnw spotless:apply
```

Check formatting without changing files:

```
./mvnw spotless:check
```

`./mvnw verify` checks formatting and runs the build and tests, just like CI. Builds do not automatically reformat source files. `.editorconfig` supplies basic whitespace defaults; it is not a Java formatter.

### Format on save

Open the repository root (the folder containing `pom.xml`) and trust the project so editor extensions and external formatters can run.

- **VS Code:** Install the workspace's recommended extensions (**Extensions: Show Recommended Extensions**). The checked-in settings select Google Java Format, pin its version, and use its JAR rather than a native binary (also works with Nix). Java 21+ must be on the editor's `PATH`. After changing settings, run **Google Java Format For VS Code: Reload Executable** or reload the window. If formatting fails, check **Output → Google Java Format For VS Code**.
- **Zed (Linux/macOS):** Install the **Java** extension. The checked-in settings run `.mvn/format-java.sh` on save, formatting the editor buffer rather than changing files behind the editor's back. It downloads the matching formatter JAR using the Maven wrapper on first use and caches it in `target/formatters/`. To warm the cache before the first save, run `sh .mvn/format-java.sh </dev/null`. Java 21+ must be available via `JAVA_HOME` or `PATH`. On Windows this integration needs a POSIX `sh` and Java in that environment; otherwise use `mvnw.cmd spotless:apply`.

With Nix, launch the editor from `nix develop` (or a direnv-enabled terminal) so it inherits the project's Java environment. Extension recommendations do not install extensions automatically.

When upgrading the formatter, change `google-java-format.version` in `pom.xml` and `java.format.settings.google.version` in `.vscode/settings.json` together. Zed reads its version from the POM.

## Project structure

```
src/main/java/se/chalmers/oopp/group16/budget_app/
├── Main.java
├── model/
├── view/
└── controller/
src/test/java/se/chalmers/oopp/group16/budget_app/
└── model/
```

`Main.java` creates the window, wires up the model, view and controller, and runs the game loop. The other packages are described in [MVC rules](#mvc-rules). Put new classes in the package of the part they belong to, and their tests in the matching package under `src/test`.

## MVC rules

Each frame, `Main` calls `model.update(dt)` to advance the game, `view.update()` to draw the model, and `controller.update()` to read input and set the velocity for the next frame.

- **Model** holds the game state and the rules for how it changes. It must not use raylib, so it can be tested without opening a window.
- **View** draws the model. It reads from the model but never changes it, and never reads input.
- **Controller** reads raw keyboard input and decides how to change the model. It never draws and does not depend on the view.

```
 keyboard ──► Controller ──changes──► Model
                                      │
               View ◄───── reads ─────┘
```

## NixOS

The included `flake.nix` provides the JDK, Maven, JavaFX, and other libraries that are required. With [direnv](https://direnv.net/) and nix-direnv, the `.envrc` loads it automatically; otherwise run `nix develop`.
