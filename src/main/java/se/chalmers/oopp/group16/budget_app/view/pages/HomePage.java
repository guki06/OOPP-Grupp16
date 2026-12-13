package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class HomePage extends GridPane {

  private static final String ERROR_STYLE = "-fx-border-color: red; -fx-border-radius: 3;";
  private final ILogger logger;
  private final Model model;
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
  @FXML private ListView<BudgetModel.RecentExpense> recentExpensesList;
  @FXML private ListView<BudgetModel.RecentIncome> recentIncomesList;

  public HomePage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("HomePage.fxml"));
  }

  @FXML
  private void initialize() {
    setCellText(recentExpensesList, e -> formatRecentEntry(e.category(), e.amount(), e.date()));
    setCellText(recentIncomesList, i -> formatRecentEntry(i.category(), i.amount(), i.date()));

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

  private String formatRecentEntry(Category category, int amount, String date) {
    String prefix = category == null ? "" : category.name() + " - ";
    return prefix + amount + " kr - " + date;
  }

  private <T> void setCellText(ListView<T> list, Function<T, String> formatter) {
    list.setCellFactory(
        view ->
            new ListCell<>() {
              @Override
              protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatter.apply(item));
              }
            });
  }

  private void subscribeAndRefresh() {
    var budget = model.budget();

    subscriptions.add(
        budget.onRecentExpensesChange(expenses -> recentExpensesList.getItems().setAll(expenses)));
    subscriptions.add(
        budget.onRecentIncomesChange(incomes -> recentIncomesList.getItems().setAll(incomes)));
    subscriptions.add(budget.onTotalIncomeChange(total -> updateDashboard()));
    subscriptions.add(budget.onTotalExpensesChange(total -> updateDashboard()));

    recentExpensesList.getItems().setAll(budget.getRecentExpenses());
    recentIncomesList.getItems().setAll(budget.getRecentIncomes());
    updateDashboard();
  }

  private void dispose() {
    subscriptions.forEach(Subscription::unsubscribe);
    subscriptions.clear();
  }

  @FXML
  private void handleIncomeSubmit() {
    submit(
        incomeTextField,
        incomeCategoryField,
        (amount, category) ->
            services
                .budget()
                .addNewRecentIncome(
                    new BudgetModel.RecentIncome(
                        "test", amount, LocalDate.now().toString(), category)));
  }

  @FXML
  private void handleExpenseSubmit() {
    submit(
        expenseTextField,
        expenseCategoryField,
        (amount, category) ->
            services
                .budget()
                .addNewRecentExpense(
                    new BudgetModel.RecentExpense(
                        "test", amount, LocalDate.now().toString(), category)));
  }

  private void submit(
      TextField amountField, TextField categoryField, BiConsumer<Integer, Category> save) {
    String text = amountField.getText().trim();
    int amount = parseAmount(text);

    amountField.setStyle(amount <= 0 ? ERROR_STYLE : "");
    if (amount <= 0) {
      logger.error("Invalid input: amount='" + text + "'");
      return;
    }

    String categoryName = categoryField.getText();
    Category category =
        categoryName == null || categoryName.isBlank() ? null : new Category(categoryName);
    save.accept(amount, category);
    amountField.clear();
    categoryField.clear();
  }

  /** Returnerar 0 om texten inte är ett heltal. */
  private int parseAmount(String text) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException ex) {
      return 0;
    }
  }

  private void updateDashboard() {
    double income = model.budget().getTotalIncome();
    double expenses = model.budget().getTotalExpenses();
    double ratio = income > 0 ? expenses / income : (expenses > 0 ? 1 : 0);

    remainingValue.setText(Math.round(income - expenses) + " kr");
    totalIncomeValue.setText(String.valueOf(Math.round(income)));
    totalExpensesValue.setText(String.valueOf(Math.round(expenses)));
    spentValue.setText(Math.round(expenses) + " kr used of " + Math.round(income) + " kr");
    spendingProgress.setProgress(Math.min(ratio, 1));
    spendingPercentage.setText(income > 0 ? Math.round(ratio * 100) + "%" : "–");
  }
}
