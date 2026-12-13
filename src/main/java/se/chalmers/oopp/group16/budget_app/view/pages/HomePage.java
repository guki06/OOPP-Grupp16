package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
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
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.statistics.FinancialReport;
import se.chalmers.oopp.group16.budget_app.model.statistics.MonthlyReport;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * Controller for the home page: a summary of this month and quick entry of incomes and expenses.
 * Entries are saved as ordinary transactions, so they also show up on every other page.
 */
public class HomePage extends GridPane {
  private static final String ERROR_CLASS = "input-error";
  private static final int RECENT_LIMIT = 20;

  private final ILogger logger;
  private final TransactionLedger ledger;
  private final Services services;
  private final List<Subscription> subscriptions = new ArrayList<>();

  @FXML private Label totalIncomeValue;
  @FXML private Label totalExpensesValue;
  @FXML private Label remainingValue;
  @FXML private Label spentValue;
  @FXML private Label spendingPercentage;
  @FXML private ProgressBar spendingProgress;
  @FXML private TextField incomeTextField;
  @FXML private TextField incomeCategoryField;
  @FXML private TextField expenseTextField;
  @FXML private TextField expenseCategoryField;
  @FXML private ListView<Transaction> recentExpensesList;
  @FXML private ListView<Transaction> recentIncomesList;

  public HomePage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.ledger = model.ledger();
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
    subscriptions.add(ledger.onChange(transactions -> refresh()));
    refresh();
  }

  private void dispose() {
    subscriptions.forEach(Subscription::unsubscribe);
    subscriptions.clear();
  }

  @FXML
  private void handleIncomeSubmit() {
    submit(incomeTextField, incomeCategoryField, false);
  }

  @FXML
  private void handleExpenseSubmit() {
    submit(expenseTextField, expenseCategoryField, true);
  }

  private void submit(TextField amountField, TextField categoryField, boolean expense) {
    try {
      services
          .transactions()
          .registerToday(categoryField.getText(), amountField.getText(), expense);
      amountField.getStyleClass().remove(ERROR_CLASS);
      amountField.setTooltip(null);
      amountField.clear();
      categoryField.clear();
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
    recentExpensesList.getItems().setAll(ledger.getRecentExpenses(RECENT_LIMIT));
    recentIncomesList.getItems().setAll(ledger.getRecentIncomes(RECENT_LIMIT));

    MonthlyReport month =
        new FinancialReport(ledger.getTransactions(), LocalDate.now()).currentMonth();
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
