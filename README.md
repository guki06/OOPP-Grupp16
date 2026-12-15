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

## How the app works

![JavaFX views call services, services update the model, and the model notifies views. Services use the SQLite repository for stored transactions.](docs/images/architecture.svg)

- **Views** handle clicks, show data, and refresh when the model changes.
- **Services** carry out user actions, such as adding a savings goal or deleting a transaction.
- **Models** hold the app's state and rules. They can be tested without opening a window.

Each page has its own model, such as `TransactionsPageModel` or `Budget`. When a page opens, it asks its service to load that model from the database, and every change goes through the service, which saves it first and then updates the page's model. The database is the single source of truth, so pages never depend on each other's models.

### Where things live

```text
src/main/java/        Java code
src/main/resources/   FXML, SQL, and other resources
src/test/java/        Tests

view/
├── layouts/      App shell and navigation (MainLayout)
├── pages/        Full screens (TransactionsPage, SavingsPage)
└── components/   Reusable UI pieces (ActionsCell, TransactionDialog)
```

`Main.java` opens the window and connects the views, services, and models. Models and services live together in feature packages such as `budget`, `savings`, and `transactions`.

`MainLayout` holds the navigation and swaps in the current page. Each view loads a matching `.fxml` file from the same package path under `src/main/resources`. For example, `SavingsPage.fxml` defines the controls and their layout; `SavingsPage.java` handles events and updates what the page shows.

## Nix (optional, Mac/Linux)

The included `flake.nix` provides the JDK, Maven, JavaFX, and other libraries that are required. With [direnv](https://direnv.net/) and nix-direnv, the `.envrc` loads it automatically; otherwise run `nix develop`.
