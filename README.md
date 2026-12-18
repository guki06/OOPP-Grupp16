# Budget App

A desktop budget app built with JavaFX. Register your incomes and expenses, set monthly spending limits per category,
save towards goals and see where your money goes. Data is stored locally in an SQLite database.

**Picture of the start/home page**


![Home page](docs/images/HomePagePNG.png)


## Features

| Page             | What you can do                                                                                                                                                                                         |
|------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Home**         | See this month's income, expenses and what is left, the categories you spend the most on, and your latest incomes and expenses.                                                                         |
| **Transactions** | Browse all transactions in a table, filter by date range (today, last 7 days, this month and more), and add, edit or delete transactions. Categories can be created on the fly.                         |
| **Budget**       | Set a monthly limit for each category directly in its row. The status shows if you are on track, nearly at the limit (80 % used) or have reached it. Last month's spending can be used as a suggestion. |
| **Savings**      | Create savings goals with a target amount, deposit money towards them and follow the progress. Goals are drawn in proportion to each other.                                                             |
| **Statistics**   | A pie chart of this month's spending per category, a line chart of daily expenses and a bar chart of income minus expenses for the last 12 months.                                                      |

Navigate between the pages with the sidebar on the left.

| **Transactions Page**                            | **Budget Page**                              |
|--------------------------------------------------|----------------------------------------------|
| ![Transactions page](docs/images/TransactionsPNG.png) | ![Budget page](docs/images/BudgetPNG.png)         |
| **Savings Page**                                 | **Statistics Page**                          |
| ![Savings page](docs/images/SavingsPNG.png)           | ![Statistics page](docs/images/StatisticsPNG.png) |

## Running

You need JDK 21 or later. The Maven wrapper (`mvnw`) downloads Maven for you. On Windows, use `mvnw.cmd`.

```sh
./mvnw compile exec:java   # Start the app
./mvnw seed                # Replace data/db.sqlite with sample data
```

The app creates `data/db.sqlite` and brings its database tables up to date on the first start,
but the database is **empty** until you add data yourself.
Run `./mvnw seed` first if you want sample transactions, categories and savings goals to look at.

> **Warning:** `./mvnw seed` deletes the existing `data/db.sqlite` before it creates the sample data. Do not run it if you want to keep your own data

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

### How the tests are organized

The tests mirror the layers of the app (`src/test/java/...`):

| Package     | What it tests                                                                                         |
|-------------|-------------------------------------------------------------------------------------------------------|
| `model/`    | Domain rules: amounts, categories, ledgers, budgets, savings and statistics.                          |
| `utils/`    | The observer classes and the money formatter.                                                         |
| `service/`  | The services, against fake in-memory repositories and a fixed `Clock`.                                |
| `database/` | The SQLite repositories and the migrations, against a real SQLite database created by `TestDatabase`. |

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

### Design decisions

- **Amounts are exact.** `Amount` stores signed milliunits as a `long` (1 000 milliunits = 1 kr), so there are no rounding errors. Incomes are positive and expenses negative.
- **Domain objects are immutable.** `Amount`, `Transaction`, `Category`, `BudgetLimit` and `SavingsGoal` never change. A deposit to a goal returns a new goal.
- **Time is injected.** Anything that depends on "today" takes a `java.time.Clock`, so tests can use a fixed date.
- **Logging goes through `ILogger`.** The app logs to stdout. Tests use a logger that writes nothing.

## Diagrams

The overview below shows the main classes and how the layers depend on each other: views call services, services load and save through repositories, and the domain model holds the logic.

![Overview of the main classes](docs/overview.png)

The complete UML class diagram, with every class, attribute, method and relationship, is in [`docs/uml.md`](docs/uml.md) (rendered by GitHub) and as an image in [`docs/uml.svg`](uml.svg).

## Nix (optional, Mac/Linux)

`flake.nix` provides everything the app needs. Run `nix develop`, or let direnv load it. Start your editor from that shell to get format on save.
