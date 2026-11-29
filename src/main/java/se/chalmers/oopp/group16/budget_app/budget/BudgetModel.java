package se.chalmers.oopp.group16.budget_app.budget;

import java.util.List;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.repository.ExpenseRepository;
import se.chalmers.oopp.group16.budget_app.repository.IncomeRepository;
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

  public record RecentIncome(String description, int amount, String date, String category) {}

  public record RecentExpense(String description, int amount, String date, String category) {}

  public BudgetModel(ILogger logger, int totalIncome, int totalExpenses) {
    this.totalIncome = new ObservableValue<>(totalIncome);
    this.totalExpenses = new ObservableValue<>(totalExpenses);
    this.recentIncomes = new ObservableList<>();
    this.recentExpenses = new ObservableList<>();
  }

  public static BudgetModel initialize(
      IncomeRepository incomeRepo, ExpenseRepository expenseRepo, ILogger logger) {
    var model = defaultModel(logger);
    incomeRepo.findAll().forEach(model::addRecentIncome);
    expenseRepo.findAll().forEach(model::addRecentExpense);
    return model;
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
