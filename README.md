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

The project uses [google-java-format](https://github.com/google/google-java-format) 1.28.0, enforced by Spotless.

```sh
./mvnw test             # Run tests
./mvnw spotless:apply   # Format Java files
./mvnw spotless:check   # Check formatting without changes
./mvnw verify           # Build, test and check formatting (same as CI)
```

### Format on save

Open and trust the repository root with Java 21+ available to your editor.

- **VS Code:** Install the workspace's recommended extensions, then reload the window.
- **Zed (Linux/Mac):** Install the **Java** extension. The formatter downloads automatically on first save. Windows also requires POSIX `sh` (e.g. Git Bash) on `PATH`; otherwise use `mvnw.cmd spotless:apply`.
- **IntelliJ IDEA:** Install [Spotless Applier](https://plugins.jetbrains.com/plugin/22455-spotless-applier), import as Maven, and use JDK 21+ for the Maven runner. Check **Tools → Actions on Save → Run spotless** is enabled; disable competing Java reformat/optimize-imports actions. For manual formatting, use **Code → Reformat File With Spotless**.

With Nix, launch your editor from `nix develop` or a direnv-enabled terminal.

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

- **Model** holds the app state and the rules for how it changes. It must not use JavaFX, so it can be tested without opening a window.
- **View** renders the model. It reads from the model but never changes it, and never reads input.
- **Controller** handles events and decides how to change the model. It never draws and does not depend on the view.

```
 keyboard ──► Controller ──changes──► Model
                                      │
               View ◄───── reads ─────┘
```

## Nix (optional, Mac/Linux)

The included `flake.nix` provides the JDK, Maven, JavaFX, and other libraries that are required. With [direnv](https://direnv.net/) and nix-direnv, the `.envrc` loads it automatically; otherwise run `nix develop`.
