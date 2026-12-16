# Budget App

A desktop budget app built with JavaFX.

## Running

You need JDK 21 or later. The Maven wrapper (`mvnw`) downloads Maven for you. On Windows, use `mvnw.cmd`.

```sh
./mvnw compile exec:java   # Start the app
./mvnw seed                # Replace data/db.sqlite with sample data
```

## Testing and formatting

```sh
./mvnw test             # Run tests
./mvnw spotless:apply   # Format Java files
./mvnw verify           # Build, test and check formatting (same as CI)
```

To format on save:

- **VS Code:** Install the recommended extensions.
- **IntelliJ IDEA:** Install [Spotless Applier](https://plugins.jetbrains.com/plugin/22455-spotless-applier) and turn on **Tools → Actions on Save → Run spotless**.
- **Zed:** Install the **Java** extension. On Windows, Git Bash must be on `PATH`.

## How the code is organized

The app follows MVC, with one package per layer:

```text
src/main/java/se/chalmers/oopp/group16/budget_app/
├── Main.java
├── view/             What the user sees and clicks
│   ├── layouts/      Frames that hold and switch between pages
│   ├── pages/        One full screen each
│   └── components/   Pieces reused across views
├── service/          Carries out user actions
├── model/            State and rules, without JavaFX
├── repository/       Interfaces for saving and loading data
├── database/         The SQLite side of the repositories
└── utils/
```

Views never change a model themselves. They ask a service to do it.

Most views lay out their controls in an `.fxml` file under `src/main/resources/`.

## Nix (optional, Mac/Linux)

`flake.nix` provides everything the app needs. Run `nix develop`, or let direnv load it. Start your editor from that shell to get format on save.
