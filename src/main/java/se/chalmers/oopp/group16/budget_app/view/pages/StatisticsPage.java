package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
public class StatisticsPage extends AnchorPane {
  private final BudgetModel budget;

  @FXML private Label totalExpensesLabel;
  @FXML private Label totalIncomeLabel;
  @FXML private Label resultLabel;
  @FXML private Label largestCategoryLabel;
  @FXML private PieChart categoryChart;
  @FXML private LineChart<Number, Number> dailyExpensesChart;
  @FXML private BarChart<String, Number> monthlyResultChart;

  public StatisticsPage(ILogger logger, Model model, Services services) {
    this.budget = model.budget();
    ViewLoader.loadComponent(this, getClass().getResource("StatisticsPage.fxml"));
  }

  @FXML
  private void initialize() {
    LocalDate today = LocalDate.now();
    YearMonth currentMonth = YearMonth.from(today);
    Map<String, Long> expensesByCategory = new LinkedHashMap<>();
    Map<YearMonth, Long> monthlyResults = new LinkedHashMap<>();
    long[] dailyExpenses = new long[currentMonth.lengthOfMonth()];

    for (int monthsAgo = 11; monthsAgo >= 0; monthsAgo--) {
      monthlyResults.put(currentMonth.minusMonths(monthsAgo), 0L);
    }

    long totalExpenses = 0;
    for (var expense : budget.getRecentExpenses()) {
      LocalDate date = LocalDate.parse(expense.date());
      YearMonth month = YearMonth.from(date);
      monthlyResults.computeIfPresent(month, (key, result) -> result - expense.amount());

      if (month.equals(currentMonth)) {
        totalExpenses += expense.amount();
        dailyExpenses[date.getDayOfMonth() - 1] += expense.amount();
        String category = expense.category();
        if (category == null || category.isBlank()) {
          category = "Övrigt";
        }
        expensesByCategory.merge(category.strip(), (long) expense.amount(), Long::sum);
      }
    }

    long totalIncome = 0;
    for (var income : budget.getRecentIncomes()) {
      YearMonth month = YearMonth.from(LocalDate.parse(income.date()));
      monthlyResults.computeIfPresent(month, (key, result) -> result + income.amount());
      if (month.equals(currentMonth)) {
        totalIncome += income.amount();
      }
    }

    totalExpensesLabel.setText(totalExpenses + " kr");
    totalIncomeLabel.setText(totalIncome + " kr");
    long result = totalIncome - totalExpenses;
    resultLabel.setText((result > 0 ? "+" : "") + result + " kr");
    updateCategoryChart(expensesByCategory);

    var days = new XYChart.Series<Number, Number>();
    days.setName("Utgifter denna månad");
    var dayAxis = (NumberAxis) dailyExpensesChart.getXAxis();
    dayAxis.setAutoRanging(false);
    dayAxis.setLowerBound(1);
    dayAxis.setUpperBound(currentMonth.lengthOfMonth());
    dayAxis.setTickUnit(3);
    for (int day = 1; day <= today.getDayOfMonth(); day++) {
      days.getData().add(new XYChart.Data<>(day, dailyExpenses[day - 1]));
    }
    dailyExpensesChart.getData().setAll(List.of(days));

    var months = new XYChart.Series<String, Number>();
    months.setName("Inkomster − utgifter");
    monthlyResults.forEach(
      (month, value) -> months.getData().add(new XYChart.Data<>(month.toString(), value)));
    monthlyResultChart.getData().setAll(List.of(months));
  }

  private void updateCategoryChart(Map<String, Long> expensesByCategory) {
    var slices = new ArrayList<PieChart.Data>();
    String largestCategory = "Ingen data";
    long largestAmount = 0;
    for (var entry : expensesByCategory.entrySet()) {
      long amount = entry.getValue();
      if (amount > 0) {
        slices.add(new PieChart.Data(entry.getKey(), amount));
      }
      if (amount > largestAmount) {
        largestAmount = amount;
        largestCategory = entry.getKey() + " · " + amount + " kr";
      }
    }
    categoryChart.getData().setAll(slices);
    largestCategoryLabel.setText(largestCategory);
  }
}


/*
package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class StatisticsPage extends AnchorPane {
  ILogger logger;
  Model model;
  Services services;

  public StatisticsPage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("StatisticsPage.fxml"));
  }
}

 */
