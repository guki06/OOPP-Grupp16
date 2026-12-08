package se.chalmers.oopp.group16.budget_app.budget;

import java.util.Map;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentIncome;
import se.chalmers.oopp.group16.budget_app.category.Category;

public class BudgetService {
  BudgetModel model;

  public BudgetService(BudgetModel model) {
    this.model = model;
  }

  public void addNewRecentExpense(RecentExpense expense) {
    model.addRecentExpense(expense);
  }

  public void addNewRecentIncome(RecentIncome income) {
    model.addRecentIncome(income);
  }

  public Map<Category, Integer> getCategoryLimits() {
    return model.getCategoryLimits();
  }

  public void setCategoryLimit(Category category, int limit) {
    model.setCategoryLimit(category, limit);
  }

  public void removeCategoryLimit(Category category) {
    model.removeCategoryLimit(category);
  }
}
