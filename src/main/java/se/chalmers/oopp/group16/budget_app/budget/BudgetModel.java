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

  public record RecentIncome(String description, int amount, String date) {}

  public record RecentExpense(String description, int amount, String date) {}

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

  }

  void addRecentExpense(RecentExpense expense) {
    recentExpenses.add(expense);
    totalExpenses += expense.amount();
    notifyRecentExpensesListeners();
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

  public Iterable<RecentExpense> getRecentExpenses() {
    return recentExpenses;
  }

  public Iterable<RecentIncome> getRecentIncomes() {
    return recentIncomes;
  }

  public void onRecentExpensesChange(Consumer<List<RecentExpense>> listener) {
    recentExpensesListeners.add(listener);
  }

  public void onRecentIncomesChange(Consumer<List<RecentIncome>> listener) {
    recentIncomeListeners.add(listener);
  }
}
