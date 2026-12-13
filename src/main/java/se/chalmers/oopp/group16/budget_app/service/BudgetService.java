package se.chalmers.oopp.group16.budget_app.service;

import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;

/** Turns user input into budget operations. Validation errors come from the domain objects. */
public class BudgetService {
  private final Budget budget;

  public BudgetService(Budget budget) {
    this.budget = budget;
  }

  /**
   * Sets the monthly limit for a category, replacing any earlier limit for it.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   */
  public BudgetLimit setLimit(String categoryName, String limitText) {
    if (categoryName == null || categoryName.isBlank()) {
      throw new IllegalArgumentException("Enter a category.");
    }
    var limit = new BudgetLimit(new Category(categoryName), Amount.parsePositive(limitText));
    budget.addLimit(limit);
    return limit;
  }

  public void removeLimit(Category category) {
    budget.removeLimit(category);
  }
}
