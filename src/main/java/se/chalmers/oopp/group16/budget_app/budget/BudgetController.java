package se.chalmers.oopp.group16.budget_app.budget;

import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentIncome;

public class BudgetController {
  BudgetModel model;

  public BudgetController(BudgetModel model) {
    this.model = model;
  }

  public void addNewRecentExpense(RecentExpense expense) {
    model.addRecentExpense(expense);
  }

  public void addNewRecentIncome(RecentIncome income) {
    model.addRecentIncome(income);
  }
}
