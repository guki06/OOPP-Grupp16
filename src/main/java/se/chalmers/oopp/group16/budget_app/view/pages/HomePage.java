package se.chalmers.oopp.group16.budget_app.view.pages;

import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.model.home.HomePageModel;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.model.statistics.MonthlyReport;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.view.pages.home.CategoryRow;
import se.chalmers.oopp.group16.budget_app.view.pages.home.ListCard;
import se.chalmers.oopp.group16.budget_app.view.pages.home.TransactionRow;

/**
 * Controller for the home page: a summary of this month, the categories with the most spending, and
 * the latest incomes and expenses.
 */
public class HomePage extends GridPane {
  private static final int RECENT_LIMIT = 6;
  private static final int CATEGORY_LIMIT = 4;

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
  @FXML private ListCard mostSpentCard;
  @FXML private ListCard recentExpensesCard;
  @FXML private ListCard recentIncomesCard;

  public HomePage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("HomePage.fxml"));
  }

  @FXML
  private void initialize() {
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
    try {
      page = services.transactions().loadHomePage();
    } catch (PersistenceException ex) {
      logger.error("Could not load transactions: " + ex.getMessage());
      spentValue.setText("Could not load your transactions.");
      return;
    }
    subscriptions.add(page.onChange(this::refresh));
    refresh();
  }

  @FXML
  private void handleViewStatistics() {
    services.nav().goToPage(Page.StatisticsPage);
  }

  @FXML
  private void handleViewTransactions() {
    services.nav().goToPage(Page.TransactionsPage);
  }

  private void dispose() {
    subscriptions.forEach(Subscription::unsubscribe);
    subscriptions.clear();
  }

  private void refresh() {
    mostSpentCard.setRows(
        page.mostSpentCategories(CATEGORY_LIMIT).stream().map(CategoryRow::new).toList());
    recentExpensesCard.setRows(
        page.recentExpenses(RECENT_LIMIT).stream().map(TransactionRow::new).toList());
    recentIncomesCard.setRows(
        page.recentIncomes(RECENT_LIMIT).stream().map(TransactionRow::new).toList());

    MonthlyReport month = page.currentMonth();
    String income = MoneyFormatter.format(month.totalIncome());
    String expenses = MoneyFormatter.format(month.totalExpenses());
    double percentage = month.spendingPercentage();

    remainingValue.setText(MoneyFormatter.format(month.result()) + " kr");
    totalIncomeValue.setText(income);
    totalExpensesValue.setText(month.totalExpenses().isZero() ? expenses : "-" + expenses);
    spentValue.setText(expenses + " kr used of " + income + " kr");
    spendingProgress.setProgress(Math.min(percentage, 100) / 100);
    spendingPercentage.setText(month.totalIncome().isZero() ? "–" : Math.round(percentage) + "%");
  }
}
