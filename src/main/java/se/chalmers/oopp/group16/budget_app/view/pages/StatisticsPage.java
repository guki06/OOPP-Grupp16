package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown.CategoryTotal;
import se.chalmers.oopp.group16.budget_app.model.statistics.FinancialReport;
import se.chalmers.oopp.group16.budget_app.model.statistics.MonthlyReport;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * Controller for the statistics page. All calculations happen in {@link FinancialReport} and the
 * classes it returns; this class only observes the transaction history and draws the results.
 */
public class StatisticsPage extends AnchorPane {
  private static final String UNCATEGORIZED = "Uncategorized";

  private final TransactionLedger ledger;
  private Subscription transactionsSub;

  @FXML private Label totalExpensesLabel;
  @FXML private Label totalIncomeLabel;
  @FXML private Label resultLabel;
  @FXML private Label largestCategoryLabel;
  @FXML private PieChart categoryChart;
  @FXML private LineChart<Number, Number> dailyExpensesChart;
  @FXML private BarChart<String, Number> monthlyResultChart;

  public StatisticsPage(ILogger logger, Model model, Services services) {
    this.ledger = model.ledger();
    ViewLoader.loadComponent(this, getClass().getResource("StatisticsPage.fxml"));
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
    // The full ledger, not the filtered view, so the Transactions page filter has no effect here.
    transactionsSub = ledger.onChange(this::refresh);
    refresh(ledger.getTransactions());
  }

  private void dispose() {
    if (transactionsSub != null) {
      transactionsSub.unsubscribe();
      transactionsSub = null;
    }
  }

  private void refresh(List<Transaction> history) {
    var report = new FinancialReport(history, LocalDate.now());
    MonthlyReport currentMonth = report.currentMonth();

    totalExpensesLabel.setText(formatKronor(currentMonth.totalExpenses()));
    totalIncomeLabel.setText(formatKronor(currentMonth.totalIncome()));
    Amount result = currentMonth.result();
    resultLabel.setText((result.isPositive() ? "+" : "") + formatKronor(result));

    showCategories(currentMonth.categoryBreakdown());
    showDailyExpenses(currentMonth, report.referenceDate());
    showMonthlyResults(report.lastTwelveMonths());
  }

  private void showCategories(CategoryBreakdown breakdown) {
    var slices = new ArrayList<PieChart.Data>();
    for (var total : breakdown.totals()) {
      slices.add(new PieChart.Data(categoryName(total), total.spent().inKronor().doubleValue()));
    }
    categoryChart.getData().setAll(slices);
    largestCategoryLabel.setText(
        breakdown
            .largest()
            .map(total -> categoryName(total) + " · " + formatKronor(total.spent()))
            .orElse("No data"));
  }

  private static String categoryName(CategoryTotal total) {
    return total.category().map(Category::name).orElse(UNCATEGORIZED);
  }

  private void showDailyExpenses(MonthlyReport month, LocalDate today) {
    YearMonth yearMonth = month.month();
    var dayAxis = (NumberAxis) dailyExpensesChart.getXAxis();
    dayAxis.setAutoRanging(false);
    dayAxis.setLowerBound(1);
    dayAxis.setUpperBound(yearMonth.lengthOfMonth());
    dayAxis.setTickUnit(3);

    int lastDay =
        yearMonth.equals(YearMonth.from(today)) ? today.getDayOfMonth() : yearMonth.lengthOfMonth();
    var days = new XYChart.Series<Number, Number>();
    days.setName("Expenses this month");
    List<Amount> daily = month.dailyExpenses();
    for (int day = 1; day <= lastDay; day++) {
      days.getData().add(new XYChart.Data<>(day, daily.get(day - 1).inKronor().doubleValue()));
    }
    dailyExpensesChart.getData().setAll(List.of(days));
  }

  private void showMonthlyResults(List<MonthlyReport> months) {
    var series = new XYChart.Series<String, Number>();
    series.setName("Incomes − expenses");
    for (var month : months) {
      series
          .getData()
          .add(
              new XYChart.Data<>(
                  month.month().toString(), month.result().inKronor().doubleValue()));
    }
    monthlyResultChart.getData().setAll(List.of(series));
  }

  private static String formatKronor(Amount amount) {
    return MoneyFormatter.format(amount) + " kr";
  }
}
