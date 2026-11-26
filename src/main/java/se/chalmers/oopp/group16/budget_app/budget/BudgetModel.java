package se.chalmers.oopp.group16.budget_app.budget;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class BudgetModel {
  private int totalIncome;
  private int totalExpenses;

  private final List<RecentIncome> recentIncomes = new ArrayList<>();
  private final List<RecentExpense> recentExpenses = new ArrayList<>();

  private final List<Consumer<List<RecentIncome>>> recentIncomeListeners = new ArrayList<>();
  private final List<Consumer<List<RecentExpense>>> recentExpensesListeners = new ArrayList<>();

  private final List<Consumer<Integer>> totalIncomeListeners = new ArrayList<>();
  private final List<Consumer<Integer>> totalExpensesListeners = new ArrayList<>();

  public record RecentIncome(String description, int amount, String date, String category) {}

  public record RecentExpense(String description, int amount, String date, String category) {}

  public BudgetModel(ILogger logger, int totalIncome, int totalExpenses) {
    this.totalIncome = totalIncome;
    this.totalExpenses = totalExpenses;
  }

  public static BudgetModel defaultModel(ILogger logger) {
    return new BudgetModel(logger, 0, 0);
  }

  public int getTotalIncome() {
    return this.totalIncome;
  }

  public int getTotalExpenses() {
    return this.totalExpenses;
  }

  void addRecentIncome(RecentIncome income) {
    recentIncomes.add(income);
    totalIncome += income.amount();
    notifyRecentIncomesListeners();
    notifyTotalIncomeListeners();
  }

  void addRecentExpense(RecentExpense expense) {
    recentExpenses.add(expense);
    totalExpenses += expense.amount();
    notifyRecentExpensesListeners();
    notifyTotalExpensesListeners();
  }

  void notifyRecentIncomesListeners() {
    for (var listener : recentIncomeListeners) {
      listener.accept(recentIncomes);
    }
  }

  void notifyRecentExpensesListeners() {
    for (var listener : recentExpensesListeners) {
      listener.accept(recentExpenses);
    }
  }

  void notifyTotalIncomeListeners() {
    for (var listener : totalIncomeListeners) {
      listener.accept(totalIncome);
    }
  }

  void notifyTotalExpensesListeners() {
    for (var listener : totalExpensesListeners) {
      listener.accept(totalExpenses);
    }
  }

  public List<RecentExpense> getRecentExpenses() {
    return recentExpenses;
  }

  public List<RecentIncome> getRecentIncomes() {
    return recentIncomes;
  }

  public void onRecentExpensesChange(Consumer<List<RecentExpense>> listener) {
    recentExpensesListeners.add(listener);
  }

  public void onRecentIncomesChange(Consumer<List<RecentIncome>> listener) {
    recentIncomeListeners.add(listener);
  }

  public void onTotalIncomeChange(Consumer<Integer> listener) {
    totalIncomeListeners.add(listener);
  }

  public void onTotalExpensesChange(Consumer<Integer> listener) {
    totalExpensesListeners.add(listener);
  }
}
