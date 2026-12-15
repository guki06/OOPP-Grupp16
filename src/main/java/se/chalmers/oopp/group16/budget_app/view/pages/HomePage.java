package se.chalmers.oopp.group16.budget_app.view.pages;

import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.model.home.HomePageModel;
import se.chalmers.oopp.group16.budget_app.model.statistics.MonthlyReport;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.components.CategoryPicker;

/**
 * Controller for the home page: a summary of this month and quick entry of incomes and expenses.
 * Entries are saved as ordinary transactions, so they also show up on every other page.
 */
public class HomePage extends GridPane {
  private static final String ERROR_CLASS = "input-error";
  private static final int RECENT_LIMIT = 20;

  private final ILogger logger;
  private final Services services;
  private HomePageModel page;
  private final List<Subscription> subscriptions = new ArrayList<>();

  @FXML private Label totalIncomeValue;
  @FXML private Label totalExpensesValue;
  @FXML private Label remainingValue;
  @FXML private Label spentValue;
  @FXML private Label spendingPercentage;
  @FXML private ProgressBar spendingProgress;
  @FXML private TextField incomeTextField;
  @FXML private CategoryPicker incomeCategoryPicker;
  @FXML private TextField expenseTextField;
  @FXML private CategoryPicker expenseCategoryPicker;
  @FXML private ListView<Transaction> recentExpensesList;
  @FXML private ListView<Transaction> recentIncomesList;

  public HomePage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("HomePage.fxml"));
  }

  @FXML
  private void initialize() {
    recentExpensesList.setCellFactory(list -> new TransactionCell());
    recentIncomesList.setCellFactory(list -> new TransactionCell());

    sceneProperty()
        .addListener(
            (property, oldScene, newScene) -> {
              if (newScene == null) {
                dispose();
              } else if (oldScene == null) {
                subscribeAndRefresh();
              }
            });
  }

  private void subscribeAndRefresh() {
    CategoryCatalog categories;
    try {
      page = services.transactions().loadHomePage();
      categories = services.categories().loadCatalog();
    } catch (PersistenceException ex) {
      logger.error("Could not load transactions: " + ex.getMessage());
      spentValue.setText("Could not load your transactions.");
      return;
    }
    CategoryPicker.CreateAction create =
        name -> services.categories().findOrCreate(categories, name);
    incomeCategoryPicker.connect(categories, create);
    expenseCategoryPicker.connect(categories, create);
    subscriptions.add(page.onChange(this::refresh));
    refresh();
  }

  private void dispose() {
    subscriptions.forEach(Subscription::unsubscribe);
    subscriptions.clear();
  }

  @FXML
  private void handleIncomeSubmit() {
    submit(incomeTextField, incomeCategoryPicker, false);
  }

  @FXML
  private void handleExpenseSubmit() {
    submit(expenseTextField, expenseCategoryPicker, true);
  }

  private void submit(TextField amountField, CategoryPicker categoryPicker, boolean expense) {
    if (page == null) {
      markError(amountField, "Your transactions could not be loaded.");
      return;
    }
    try {
      services
          .transactions()
          .registerToday(
              page.ledger(), categoryPicker.getCategoryName(), amountField.getText(), expense);
      amountField.getStyleClass().remove(ERROR_CLASS);
      amountField.setTooltip(null);
      amountField.clear();
      categoryPicker.clear();
    } catch (IllegalArgumentException ex) {
      markError(amountField, ex.getMessage());
    } catch (PersistenceException ex) {
      logger.error("Could not save transaction: " + ex.getMessage());
      markError(amountField, "Could not save the transaction.");
    }
  }

  private static void markError(TextField field, String message) {
    if (!field.getStyleClass().contains(ERROR_CLASS)) {
      field.getStyleClass().add(ERROR_CLASS);
    }
    field.setTooltip(new Tooltip(message));
  }

  private void refresh() {
    recentExpensesList.getItems().setAll(page.recentExpenses(RECENT_LIMIT));
    recentIncomesList.getItems().setAll(page.recentIncomes(RECENT_LIMIT));

    MonthlyReport month = page.currentMonth();
    String income = MoneyFormatter.format(month.totalIncome());
    String expenses = MoneyFormatter.format(month.totalExpenses());
    double percentage = month.spendingPercentage();

    remainingValue.setText(MoneyFormatter.format(month.result()) + " kr");
    totalIncomeValue.setText(income);
    totalExpensesValue.setText(expenses);
    spentValue.setText(expenses + " kr used of " + income + " kr");
    spendingProgress.setProgress(Math.min(percentage, 100) / 100);
    spendingPercentage.setText(month.totalIncome().isZero() ? "–" : Math.round(percentage) + "%");
  }

  private static final class TransactionCell extends ListCell<Transaction> {
    @Override
    protected void updateItem(Transaction transaction, boolean empty) {
      super.updateItem(transaction, empty);
      if (empty || transaction == null) {
        setText(null);
        return;
      }
      String prefix = transaction.category() == null ? "" : transaction.category().name() + " - ";
      setText(
          prefix
              + MoneyFormatter.format(transaction.amount().abs())
              + " kr - "
              + DateFormatter.format(transaction.date()));
    }
  }
}
