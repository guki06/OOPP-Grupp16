# UML class diagram

The complete class diagram of the Budget App: every class in `src/main` with its attributes, methods and relationships. GitHub renders the diagram below; the same diagram is also available as an image in [`uml.svg`](../uml.svg). A simplified overview of the main classes is in [`overview.png`](overview.png).

**Notation:** `+` public, `-` private, `~` package-private, `#` protected, underlined = static. `<|--` inheritance, `<|..` realization (implements), `*--` composition, `o--` aggregation, `-->` association, `..>` dependency. Mermaid has no UML symbol for nested types, so they are linked with a dashed line labelled "nested". `CategoryCreateAction`, `GoalCreateAction` and `SaveAction` are the nested interfaces `CategoryPicker.CreateAction`, `NewGoalDialog.CreateAction` and `TransactionDialog.SaveAction`.

```mermaid
---
config:
  class:
    nodeSpacing: 25
    rankSpacing: 30
  flowchart:
    nodeSpacing: 25
    rankSpacing: 30
---
classDiagram
    direction TB
    namespace view {
        class Main {
            -ILogger logger
            -Model model
            -Services services
            -DataSource dataSource
            +Main()
            +init()
            +start(Stage)
            +main(String[])$
        }
        class MainLayout {
            ~Model model
            ~Services services
            -Button homeButton
            -Button budgetButton
            -Button savingsButton
            -Button statisticsButton
            -Button transactionsButton
            +MainLayout(ILogger, Model, Services)
            -initialize()
            -markActive(Page)
            -showHomePage()
            -showSavingsPage()
            -showStatisticsPage()
            -showBudgetPage()
            -showTransactionsPage()
            -getPage(Page) Parent
        }
        class HomePage {
            -int RECENT_LIMIT$
            -int CATEGORY_LIMIT$
            -ILogger logger
            -Services services
            -HomePageModel page
            -List~Subscription~ subscriptions
            -Label totalIncomeValue
            -Label totalExpensesValue
            -Label remainingValue
            -Label spentValue
            -Label spendingPercentage
            -ProgressBar spendingProgress
            -ListCard mostSpentCard
            -ListCard recentExpensesCard
            -ListCard recentIncomesCard
            +HomePage(ILogger, Services)
            -initialize()
            -subscribeAndRefresh()
            -handleViewStatistics()
            -handleViewTransactions()
            -dispose()
            -refresh()
        }
        class BudgetPage {
            -ILogger logger
            -Services services
            -Budget budget
            -CategoryCatalog categories
            -Category editing
            -String draft
            -String editError
            -Category lastChanged
            -Timeline savedFade
            -Label message
            -VBox header
            -VBox rows
            -Subscription budgetSubscription
            +BudgetPage(ILogger, Services)
            -initialize()
            -subscribeAndRefresh()
            -dispose()
            -refreshRows()
            -createRow(CategoryBudget) Node
            -createLimitCell(CategoryBudget) Node
            -createStatus(CategoryBudget) Node
            -createEditor(CategoryBudget) Node
            -createSuggestion(CategoryBudget) Node
            -startEditing(Category, String)
            -stopEditing()
            -saveLimit()
            -reopenEditor(Category, String)
            -removeLimit(Category)
            -fadeOutHighlight(Region)
        }
        class TransactionsPage {
            ~ILogger logger
            ~Services services
            ~TransactionsPageModel page
            ~ComboBox~DateRange~ dateRangeSelect
            ~Label transactionMessage
            ~TableView~Transaction~ transactionsTable
            ~TableColumn dateColumn
            ~TableColumn accountColumn
            ~TableColumn notesColumn
            ~TableColumn categoryColumn
            ~TableColumn amountColumn
            ~TableColumn actionsColumn
            +TransactionsPage(ILogger, Services)
            -initialize()
            -handleNewTransaction()
            -handleEditTransaction(Transaction)
            -handleDeleteTransaction(Transaction)
            -openTransactionDialog(Transaction, SaveAction)
            -createDateRangeCell() ListCell~DateRange~
            -subscribeAndRefresh()
            -dispose()
        }
        class StatisticsPage {
            -ILogger logger
            -Services services
            -Label totalExpensesLabel
            -Label totalIncomeLabel
            -Label resultLabel
            -Label largestCategoryLabel
            -PieChart categoryChart
            -LineChart dailyExpensesChart
            -BarChart monthlyResultChart
            +StatisticsPage(ILogger, Services)
            -initialize()
            -load()
            -show(FinancialReport)
            -showCategories(CategoryBreakdown)
            -showDailyExpenses(MonthlyReport, LocalDate)
            -showMonthlyResults(List~MonthlyReport~)
            -categoryName(CategoryTotal)$ String
            -formatKronor(Amount)$ String
        }
        class SavingsPage {
            -Comparator~SavingsGoal~ LARGEST_TARGET_FIRST$
            -ILogger logger
            -Services services
            -SavingsPlan plan
            -Subscription savingsSubscription
            -Label message
            -VBox goalsList
            +SavingsPage(ILogger, Services)
            -initialize()
            -handleNewGoal()
            -subscribeAndRefresh()
            -dispose()
            -refreshGoals()
            -createRow(SavingsGoal) Node
            -deposit(SavingsGoal, String)
            -removeGoal(SavingsGoal)
        }
        class ListCard {
            -Label titleLabel
            -VBox rows
            -Hyperlink viewAllLink
            -Node header
            +ListCard()
            +getTitle() String
            +setTitle(String)
            +getHeader() Node
            +setHeader(Node)
            +getOnViewAll() EventHandler
            +setOnViewAll(EventHandler)
            +setRows(List~Node~)
        }
        class TransactionRow {
            -Label categoryLabel
            -Label dateLabel
            -Label amountLabel
            +TransactionRow(Transaction)
        }
        class CategoryRow {
            -Label nameLabel
            -Label spentLabel
            -ProgressBar shareBar
            -Label shareLabel
            +CategoryRow(CategoryTotal)
        }
        class TransactionDialog {
            -Transaction saved
            +TransactionDialog(Window, Transaction, CategoryCatalog, CreateAction, SaveAction, ILogger)
        }
        class SaveAction {
            <<interface>>
            +save(TransactionInput) Transaction
        }
        class CategoryPicker {
            -ComboBox~Option~ picker
            -TextField nameField
            -Button saveButton
            -Button cancelButton
            -CategoryCatalog catalog
            -CreateAction createAction
            -Subscription subscription
            -boolean allowNone
            +CategoryPicker()
            +connect(CategoryCatalog, CreateAction)
            +isAllowNone() boolean
            +setAllowNone(boolean)
            +getCategoryName() String
            +select(Category)
            +clear()
            -setCategories(List~Category~)
            -createCategory()
            -cancelNewCategory()
        }
        class CategoryCreateAction {
            <<interface>>
            +create(String name) Category
        }
        class NewGoalDialog {
            -CreateAction createAction
            -SavingsGoal created
            -TextField nameField
            -TextField targetField
            -Label errorLabel
            +NewGoalDialog(Window, CreateAction)
            -handleCreate(ActionEvent)
        }
        class GoalCreateAction {
            <<interface>>
            +create(String name, String targetText) SavingsGoal
        }
        class SavingsGoalRow {
            -Consumer~String~ onDeposit
            -Runnable onRemove
            -Label nameLabel
            -ProgressBar progressBar
            -Label savedLabel
            -Label targetLabel
            -TextField depositField
            -Label reachedLabel
            -Button removeButton
            +SavingsGoalRow(SavingsGoal, double, Consumer~String~, Runnable)
            -handleDeposit()
            -handleRemove()
        }
        class ActionsCell~T~ {
            -Consumer~T~ onEdit
            -Consumer~T~ onDelete
            ~HBox buttons
            +ActionsCell(Consumer~T~, Consumer~T~)
            #updateItem(Void, boolean)
            -handleEdit()
            -handleDelete()
        }
        class Icon {
            <<utility>>
            +home()$ Node
            +transactions()$ Node
            +statistics()$ Node
            +budget()$ Node
            +savings()$ Node
            +delete()$ Node
            +edit()$ Node
        }
        class MoneyFormatter {
            <<utility>>
            +format(Amount)$ String
        }
        class DateFormatter {
            <<utility>>
            +format(LocalDate)$ String
        }
        class ViewLoader {
            <<utility>>
            +loadComponent(Object, URL)$ T
            +loadComponent(Object, Object, URL)$ T
        }
    }
    namespace service {
        class Services {
            -BudgetService budget
            -CategoryService categories
            -NavigationService nav
            -SavingsService savings
            -StatisticsService statistics
            -TransactionsService transactions
            +Services(Model, TransactionRepository, CategoryRepository, BudgetLimitRepository, SavingsGoalRepository, ILogger)
            +budget() BudgetService
            +categories() CategoryService
            +nav() NavigationService
            +savings() SavingsService
            +statistics() StatisticsService
            +transactions() TransactionsService
        }
        class BudgetService {
            -BudgetLimitRepository limits
            -TransactionRepository transactions
            -Clock clock
            +loadBudget() Budget
            +setLimit(Budget, Category, String limitText)
            +removeLimit(Budget, Category)
        }
        class CategoryService {
            -CategoryRepository repository
            +loadCatalog() CategoryCatalog
            +findOrCreate(CategoryCatalog, String name) Category
        }
        class NavigationService {
            -NavigationModel navModel
            +goToPage(Page)
        }
        class SavingsService {
            -SavingsGoalRepository repository
            +loadPlan() SavingsPlan
            +createGoal(SavingsPlan, String name, String targetText) SavingsGoal
            +deposit(SavingsPlan, SavingsGoal, String amountText) SavingsGoal
            +removeGoal(SavingsPlan, SavingsGoal)
            -save(SavingsGoal)
        }
        class StatisticsService {
            -TransactionRepository transactions
            -Clock clock
            +loadReport() FinancialReport
        }
        class TransactionsService {
            -TransactionRepository repository
            -CategoryRepository categories
            -Clock clock
            -ILogger logger
            +loadTransactionsPage() TransactionsPageModel
            +loadHomePage() HomePageModel
            +createTransaction(TransactionLedger, TransactionInput) Transaction
            +editTransaction(TransactionLedger, Transaction, TransactionInput) Transaction
            +deleteTransaction(TransactionLedger, Transaction) boolean
            +selectDateRange(TransactionsPageModel, DateRange)
            -toDraft(TransactionInput, Amount, String) TransactionDraft
            -categoryId(String) Long
            -trimAccount(String) String
            -hasMagnitude(String, Amount)$ boolean
        }
        class TransactionInput {
            <<record>>
            +LocalDate date
            +String account
            +String notes
            +String categoryName
            +String amountText
            +boolean expense
        }
    }
    namespace model {
        class Model {
            -NavigationModel navModel
            +Model(NavigationModel)
            +defaultModel()$ Model
            +nav() NavigationModel
        }
        class Amount {
            <<record>>
            +Amount ZERO$
            +long milliunits
            +fromMilliunits(long)$ Amount
            +parsePositive(String)$ Amount
            +parseEntry(String, boolean expense)$ Amount
            -ofKronor(BigDecimal)$ Amount
            +add(Amount) Amount
            +subtract(Amount) Amount
            +negate() Amount
            +abs() Amount
            +isNegative() boolean
            +isPositive() boolean
            +isZero() boolean
            +isLessThan(Amount) boolean
            +percentageOf(Amount whole) double
            +compareTo(Amount) int
            +inKronor() BigDecimal
            +magnitudeInKronor() BigDecimal
        }
        class Category {
            <<final>>
            -String name
            -String matchingKey
            +of(String)$ Category
            +name() String
            +matchingKey() String
            +equals(Object) boolean
            +hashCode() int
        }
        class CategoryCatalog {
            -ObservableList~Category~ categories
            +empty()$ CategoryCatalog
            +of(Collection~Category~)$ CategoryCatalog
            +getCategories() List~Category~
            +add(Category)
            +onChange(Consumer) Subscription
        }
        class NavigationModel {
            -ObservableValue~Page~ currentPage
            +NavigationModel(Page)
            +defaultModel()$ NavigationModel
            +getCurrentPage() Page
            +setCurrentPage(Page)
            +onCurrentPageChange(Consumer~Page~) Subscription
        }
        class Page {
            <<enumeration>>
            HomePage
            BudgetPage
            StatisticsPage
            TransactionsPage
            SavingsPage
        }
        class Transaction {
            <<record>>
            +long id
            +LocalDate date
            +String account
            +String notes
            +Category category
            +Amount amount
            +isIncome() boolean
            +isExpense() boolean
            +belongsTo(YearMonth) boolean
            +hasCategory(Category) boolean
        }
        class DateRange {
            <<enumeration>>
            ALL
            TODAY
            YESTERDAY
            LAST_7_DAYS
            LAST_30_DAYS
            THIS_MONTH
            +includes(LocalDate date, LocalDate today) boolean
        }
        class TransactionLedger {
            -Comparator~Transaction~ NEWEST_FIRST$
            -ObservableList~Transaction~ transactions
            +empty()$ TransactionLedger
            +of(Collection~Transaction~)$ TransactionLedger
            +getTransactions() List~Transaction~
            +getTransactions(DateRange, LocalDate) List~Transaction~
            +getTransactions(Category) List~Transaction~
            +getRecentIncomes(int) List~Transaction~
            +getRecentExpenses(int) List~Transaction~
            -findById(long) Optional~Transaction~
            +addTransaction(Transaction)
            +removeTransaction(Transaction)
            +replaceTransaction(Transaction)
            +onChange(Consumer) Subscription
        }
        class TransactionsPageModel {
            -TransactionLedger ledger
            -Clock clock
            -ObservableValue~DateRange~ dateRange
            +TransactionsPageModel(TransactionLedger, Clock)
            +ledger() TransactionLedger
            +getDateRange() DateRange
            +setDateRange(DateRange)
            +getVisibleTransactions() List~Transaction~
            +onVisibleTransactionsChange(Consumer) Subscription
        }
        class HomePageModel {
            -TransactionLedger ledger
            -Clock clock
            +HomePageModel(TransactionLedger, Clock)
            +ledger() TransactionLedger
            +recentIncomes(int) List~Transaction~
            +recentExpenses(int) List~Transaction~
            +mostSpentCategories(int) List~CategoryTotal~
            +currentMonth() MonthlyReport
            +onChange(Runnable) Subscription
        }
        class Budget {
            -TransactionLedger ledger
            -Clock clock
            -ObservableList~BudgetLimit~ limits
            +Budget(TransactionLedger, Clock)
            +Budget(TransactionLedger, Clock, List~BudgetLimit~)
            +getLimits() List~BudgetLimit~
            -getLimit(Category) Optional~BudgetLimit~
            +addLimit(BudgetLimit)
            +removeLimit(Category)
            +getSpent(Category, YearMonth) Amount
            -spendingIn(YearMonth) CategoryBreakdown
            +overview(Collection~Category~) List~CategoryBudget~
            +onChange(Runnable) Subscription
        }
        class BudgetLimit {
            <<final>>
            -Category category
            -Amount limit
            +of(Category, Amount)$ BudgetLimit
            +category() Category
            +limit() Amount
            +remaining(Amount spent) Amount
            +isReached(Amount spent) boolean
        }
        class CategoryBudget {
            <<record>>
            -double NEARLY_REACHED_PERCENT$
            ~Comparator MOST_URGENT_FIRST$
            +Category category
            +Amount spent
            +Amount spentLastMonth
            +Optional~BudgetLimit~ limit
            +percentUsed() double
            +remaining() Optional~Amount~
            +status() Status
        }
        class Status {
            <<enumeration>>
            NO_LIMIT
            ON_TRACK
            NEARLY_REACHED
            REACHED
        }
        class SavingsPlan {
            -ObservableList~SavingsGoal~ goals
            +empty()$ SavingsPlan
            +of(List~SavingsGoal~)$ SavingsPlan
            +getGoals() List~SavingsGoal~
            +getGoals(Comparator) List~SavingsGoal~
            +getTargetShare(SavingsGoal) double
            +checkCanAdd(SavingsGoal)
            +addGoal(SavingsGoal)
            +removeGoal(SavingsGoal)
            +requireGoal(SavingsGoal) SavingsGoal
            +replaceGoal(SavingsGoal original, SavingsGoal updated)
            +onChange(Consumer) Subscription
        }
        class SavingsGoal {
            <<final>>
            -String name
            -Amount targetAmount
            -Amount savedAmount
            +of(String, Amount, Amount)$ SavingsGoal
            +of(String, Amount)$ SavingsGoal
            +name() String
            +targetAmount() Amount
            +savedAmount() Amount
            +deposit(Amount) SavingsGoal
            +getProgressPercentage() double
            +getRemainingAmount() Amount
            +isReached() boolean
            +nameKey() String
            +nameKey(String)$ String
            +hasSameName(String) boolean
        }
        class FinancialReport {
            <<final>>
            +int MONTHS_IN_OVERVIEW$
            -List~Transaction~ transactions
            -LocalDate referenceDate
            +FinancialReport(Collection~Transaction~, LocalDate)
            +referenceDate() LocalDate
            +currentMonth() MonthlyReport
            -forMonth(YearMonth) MonthlyReport
            +lastTwelveMonths() List~MonthlyReport~
        }
        class MonthlyReport {
            <<final>>
            -YearMonth month
            -List~Transaction~ transactions
            -Amount totalIncome
            -Amount totalExpenses
            -List~Amount~ dailyExpenses
            +MonthlyReport(YearMonth, Collection~Transaction~)
            +month() YearMonth
            +totalIncome() Amount
            +totalExpenses() Amount
            +result() Amount
            +spendingPercentage() double
            +dailyExpenses() List~Amount~
            +categoryBreakdown() CategoryBreakdown
        }
        class CategoryBreakdown {
            <<final>>
            -Comparator~CategoryTotal~ LARGEST_FIRST$
            -List~CategoryTotal~ totals
            -Amount totalSpent
            +CategoryBreakdown(Collection~Transaction~)
            +totals() List~CategoryTotal~
            +largest() Optional~CategoryTotal~
            +spentOn(Category) Amount
        }
        class CategoryTotal {
            <<record>>
            +Optional~Category~ category
            +Amount spent
            +double percentage
            +isUncategorized() boolean
        }
    }
    namespace repository {
        class TransactionRepository {
            <<interface>>
            +findAll() List~Transaction~
            +create(TransactionDraft) Transaction
            +edit(long id, TransactionDraft) Transaction
            +delete(long id)
        }
        class TransactionDraft {
            <<record>>
            +LocalDate date
            +String account
            +String notes
            +Long categoryId
            +Amount amount
        }
        class CategoryRepository {
            <<interface>>
            +findAll() List~CategoryEntry~
            +findOrCreate(Category) CategoryEntry
        }
        class CategoryEntry {
            <<record>>
            +long id
            +Category category
        }
        class BudgetLimitRepository {
            <<interface>>
            +findAll() List~BudgetLimit~
            +insertOrUpdate(Category, Amount limit)
            +deleteByKey(String nameKey)
        }
        class SavingsGoalRepository {
            <<interface>>
            +findAll() List~SavingsGoal~
            +insertOrUpdate(String name, Amount target, Amount saved)
            +deleteByKey(String nameKey)
        }
    }
    namespace database {
        class DatabaseConfig {
            <<utility>>
            +String DEFAULT_PATH$
            +create(String path)$ DataSource
        }
        class MigrationRunner {
            -List~Migration~ MIGRATIONS$
            -int LATEST_VERSION$
            -DataSource dataSource
            -ILogger logger
            +MigrationRunner(DataSource, ILogger)
            +migrate()
            -bootstrap(Connection)
            -readOrInitializeVersion(Connection) int
            -registerFunctions(Connection)$
            ~executeSqlFile(Connection, String)$
        }
        class Seed {
            +main(String[])$
        }
        class JdbcTransactionRepository {
            -String SELECT_TRANSACTIONS$
            -DataSource dataSource
            +JdbcTransactionRepository(DataSource)
            +findAll() List~Transaction~
            +create(TransactionDraft) Transaction
            +edit(long, TransactionDraft) Transaction
            +delete(long)
            -save(String, TransactionDraft, Long) Transaction
            -findById(Connection, long) Transaction
            -readTransaction(ResultSet) Transaction
        }
        class JdbcCategoryRepository {
            -DataSource dataSource
            +JdbcCategoryRepository(DataSource)
            +findAll() List~CategoryEntry~
            +findOrCreate(Category) CategoryEntry
            ~findOrCreate(Connection, Category)$ CategoryEntry
        }
        class JdbcBudgetLimitRepository {
            -DataSource dataSource
            +JdbcBudgetLimitRepository(DataSource)
            +findAll() List~BudgetLimit~
            +insertOrUpdate(Category, Amount)
            +deleteByKey(String)
        }
        class JdbcSavingsGoalRepository {
            -DataSource dataSource
            +JdbcSavingsGoalRepository(DataSource)
            +findAll() List~SavingsGoal~
            +insertOrUpdate(String, Amount, Amount)
            +deleteByKey(String)
        }
    }
    namespace utils {
        class Observable~T~ {
            <<interface>>
            +get() T
            +subscribe(Consumer~T~) Subscription
        }
        class ObservableValue~T~ {
            -T value
            -List~Consumer~ listeners
            +ObservableValue(T)
            +get() T
            +set(T)
            +subscribe(Consumer~T~) Subscription
        }
        class ObservableList~T~ {
            -List~T~ list
            -List~Consumer~ listeners
            +get() List~T~
            +add(T)
            +remove(T)
            +set(int, T)
            +subscribe(Consumer) Subscription
        }
        class Subscription {
            <<interface>>
            +unsubscribe()
        }
        class ILogger {
            <<interface>>
            +debug(String)
            +info(String)
            +warn(String)
            +error(String)
        }
        class StdoutLogger {
            +debug(String)
            +info(String)
            +warn(String)
            +error(String)
            -print(String kind, String msg)
        }
        class VoidLogger {
            +debug(String)
            +info(String)
            +warn(String)
            +error(String)
        }
        class LoggerFactory {
            +createStdoutLogger()$ ILogger
            +createVoidLogger()$ ILogger
        }
        class PersistenceException {
            +PersistenceException(String, Throwable)
            +PersistenceException(String)
        }
    }
    namespace javafx {
        class Application
        class BorderPane
        class AnchorPane
        class GridPane
        class VBox
        class HBox
        class Dialog~R~
        class TableCell
    }

    %% ================= app =================

    %% ================= view =================




    %% ================= service =================

    %% ================= model =================







    %% ================= repository =================

    %% ================= database =================


    %% ================= utils =================




    %% ---------- inheritance / realization ----------
    Application <|-- Main
    BorderPane <|-- MainLayout
    GridPane <|-- HomePage
    AnchorPane <|-- BudgetPage
    AnchorPane <|-- TransactionsPage
    AnchorPane <|-- StatisticsPage
    VBox <|-- SavingsPage
    VBox <|-- ListCard
    VBox <|-- CategoryRow
    HBox <|-- TransactionRow
    HBox <|-- CategoryPicker
    HBox <|-- SavingsGoalRow
    Dialog <|-- TransactionDialog
    Dialog <|-- NewGoalDialog
    TableCell <|-- ActionsCell
    TransactionRepository <|.. JdbcTransactionRepository
    CategoryRepository <|.. JdbcCategoryRepository
    BudgetLimitRepository <|.. JdbcBudgetLimitRepository
    SavingsGoalRepository <|.. JdbcSavingsGoalRepository
    Observable <|.. ObservableValue
    Observable <|.. ObservableList
    ILogger <|.. StdoutLogger
    ILogger <|.. VoidLogger

    %% ---------- startup ----------
    Main --> "1" Model
    Main --> "1" Services
    Main --> "1" ILogger
    Main ..> MainLayout : creates
    Main ..> MigrationRunner : runs
    Main ..> DatabaseConfig
    Main ..> JdbcTransactionRepository : creates
    Main ..> JdbcCategoryRepository : creates
    Main ..> JdbcBudgetLimitRepository : creates
    Main ..> JdbcSavingsGoalRepository : creates
    Seed ..> MigrationRunner
    Seed ..> DatabaseConfig
    MigrationRunner --> ILogger

    %% ---------- view ----------
    MainLayout --> "1" Model
    Services "1" <-- MainLayout
    MainLayout *-- HomePage
    MainLayout *-- BudgetPage
    MainLayout *-- TransactionsPage
    MainLayout *-- StatisticsPage
    MainLayout *-- SavingsPage
    MainLayout ..> Page : observes
    Services <-- HomePage
    Services <-- BudgetPage
    Services <-- TransactionsPage
    Services <-- StatisticsPage
    Services <-- SavingsPage
    HomePage --> "1" HomePageModel
    BudgetPage --> "1" Budget
    BudgetPage --> "1" CategoryCatalog
    BudgetPage ..> CategoryBudget
    TransactionsPage --> "1" TransactionsPageModel
    TransactionsPage ..> CategoryCatalog
    StatisticsPage ..> FinancialReport
    StatisticsPage ..> MonthlyReport
    StatisticsPage ..> CategoryBreakdown
    SavingsPage --> "1" SavingsPlan
    HomePage *-- "3" ListCard
    ListCard o-- "*" TransactionRow
    ListCard o-- "*" CategoryRow
    TransactionRow ..> Transaction
    CategoryRow ..> CategoryTotal
    TransactionsPage ..> TransactionDialog : opens
    TransactionsPage *-- "*" ActionsCell
    TransactionDialog *-- "1" CategoryPicker
    TransactionDialog --> "1" SaveAction
    TransactionDialog --> "0..1" Transaction : edits
    SaveAction ..> TransactionInput
    CategoryPicker --> "1" CategoryCatalog
    CategoryPicker --> "1" CategoryCreateAction
    SavingsPage ..> NewGoalDialog : opens
    SavingsPage *-- "*" SavingsGoalRow
    NewGoalDialog --> "1" GoalCreateAction
    SavingsGoalRow ..> SavingsGoal
    BudgetPage ..> Icon
    BudgetPage ..> MoneyFormatter
    HomePage ..> MoneyFormatter
    StatisticsPage ..> MoneyFormatter
    SavingsGoalRow ..> MoneyFormatter
    TransactionsPage ..> MoneyFormatter
    TransactionRow ..> MoneyFormatter
    CategoryRow ..> MoneyFormatter
    TransactionsPage ..> DateFormatter
    TransactionRow ..> DateFormatter
    note for ViewLoader "Used by every page, layout and FXML component\nto load its .fxml file (lines omitted)"

    %% ---------- services ----------
    Services *-- "1" BudgetService
    Services *-- "1" CategoryService
    Services *-- "1" NavigationService
    Services *-- "1" SavingsService
    Services *-- "1" StatisticsService
    Services *-- "1" TransactionsService
    NavigationService --> "1" NavigationModel
    BudgetService --> "1" BudgetLimitRepository
    BudgetService --> "1" TransactionRepository
    BudgetService ..> Budget : creates
    CategoryService --> "1" CategoryRepository
    CategoryService ..> CategoryCatalog : creates
    SavingsService --> "1" SavingsGoalRepository
    SavingsService ..> SavingsPlan : creates
    StatisticsService --> "1" TransactionRepository
    StatisticsService ..> FinancialReport : creates
    TransactionsService --> "1" TransactionRepository
    TransactionsService --> "1" CategoryRepository
    TransactionsService --> "1" ILogger
    TransactionsService ..> TransactionsPageModel : creates
    TransactionsService ..> HomePageModel : creates
    TransactionsService ..> TransactionLedger
    TransactionsService .. TransactionInput : nested
    TransactionsService ..> TransactionDraft

    %% ---------- persistence ----------
    TransactionRepository .. TransactionDraft : nested
    CategoryRepository .. CategoryEntry : nested
    CategoryEntry --> "1" Category
    JdbcBudgetLimitRepository ..> JdbcCategoryRepository : shares category SQL
    TransactionRepository ..> PersistenceException : throws
    CategoryRepository ..> PersistenceException : throws
    BudgetLimitRepository ..> PersistenceException : throws
    SavingsGoalRepository ..> PersistenceException : throws

    %% ---------- domain ----------
    Model *-- "1" NavigationModel
    NavigationModel .. Page : nested
    NavigationModel *-- "1" ObservableValue : currentPage
    Comparable <|.. Amount
    CategoryCatalog o-- "*" Category
    CategoryCatalog *-- "1" ObservableList : categories
    Transaction --> "0..1" Category
    Transaction *-- "1" Amount
    TransactionLedger o-- "*" Transaction
    TransactionLedger *-- "1" ObservableList : transactions
    TransactionLedger ..> DateRange
    TransactionsPageModel --> "1" TransactionLedger
    TransactionsPageModel *-- "1" ObservableValue : dateRange
    HomePageModel --> "1" TransactionLedger
    HomePageModel ..> MonthlyReport
    HomePageModel ..> FinancialReport
    Budget --> "1" TransactionLedger
    Budget o-- "*" BudgetLimit
    Budget *-- "1" ObservableList : limits
    Budget ..> CategoryBudget : creates
    Budget ..> CategoryBreakdown
    BudgetLimit --> "1" Category
    BudgetLimit *-- "1" Amount
    CategoryBudget --> "1" Category
    CategoryBudget --> "0..1" BudgetLimit
    CategoryBudget .. Status : nested
    SavingsPlan o-- "*" SavingsGoal
    SavingsPlan *-- "1" ObservableList : goals
    SavingsGoal *-- "2" Amount
    FinancialReport o-- "*" Transaction
    FinancialReport ..> MonthlyReport : creates
    MonthlyReport o-- "*" Transaction
    MonthlyReport ..> CategoryBreakdown : creates
    CategoryBreakdown *-- "*" CategoryTotal
    CategoryTotal --> "0..1" Category

    %% ---------- utils ----------
    Observable ..> Subscription : returns
    LoggerFactory ..> StdoutLogger : creates
    LoggerFactory ..> VoidLogger : creates

    class Comparable~T~ {
        <<interface>>
    }
```
