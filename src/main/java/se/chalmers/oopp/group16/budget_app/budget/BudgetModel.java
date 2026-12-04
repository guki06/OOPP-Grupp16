package se.chalmers.oopp.group16.budget_app.budget;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class BudgetModel {

  ILogger logger;

  ObservableValue<Integer> totalIncome;
  ObservableValue<Integer> totalExpenses;

  ObservableList<RecentIncome> recentIncomes;
  ObservableList<RecentExpense> recentExpenses;
  private final Map<String, Integer> categoryLimits = new LinkedHashMap<>();

  public record RecentIncome(String description, int amount, String date, String category) {}

  public record RecentExpense(String description, int amount, String date, String category) {}

  public BudgetModel(ILogger logger, int totalIncome, int totalExpenses) {
    this.totalIncome = new ObservableValue<>(totalIncome);
    this.totalExpenses = new ObservableValue<>(totalExpenses);
    this.recentIncomes = new ObservableList<>();
    this.recentExpenses = new ObservableList<>();
  }

  public static BudgetModel defaultModel(ILogger logger) {
    return new BudgetModel(logger, 0, 0);
  }

  public int getTotalIncome() {
    return this.totalIncome.get();
  }

  public int getTotalExpenses() {
    return this.totalExpenses.get();
  }

  public List<RecentIncome> getRecentIncomes() {
    return recentIncomes.get();
  }

  public List<RecentExpense> getRecentExpenses() {
    return this.recentExpenses.get();
  }

  public Map<String, Integer> getCategoryLimits() {
    return Collections.unmodifiableMap(new LinkedHashMap<>(categoryLimits));
  }

  void setCategoryLimit(String category, int limit) {
    boolean duplicate =
        categoryLimits.keySet().stream().anyMatch(existing -> existing.equalsIgnoreCase(category));
    if (!duplicate) {
      categoryLimits.put(category, limit);
    }
  }

  void removeCategoryLimit(String category) {
    categoryLimits.remove(category);
  }

  void addRecentIncome(RecentIncome income) {
    recentIncomes.add(income);
    totalIncome.set(totalIncome.get() + income.amount());
  }

  void addRecentExpense(RecentExpense expense) {
    recentExpenses.add(expense);
    totalExpenses.set(totalExpenses.get() + expense.amount());
  }

  public Subscription onRecentExpensesChange(Consumer<List<RecentExpense>> listener) {
    return recentExpenses.subscribe(listener);
  }

  public Subscription onRecentIncomesChange(Consumer<List<RecentIncome>> listener) {
    return recentIncomes.subscribe(listener);
  }

  public Subscription onTotalIncomeChange(Consumer<Integer> listener) {
    return totalIncome.subscribe(listener);
  }

  public Subscription onTotalExpensesChange(Consumer<Integer> listener) {
    return totalExpenses.subscribe(listener);
  }
}
