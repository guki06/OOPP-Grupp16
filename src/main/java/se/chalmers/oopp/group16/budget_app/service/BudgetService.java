package se.chalmers.oopp.group16.budget_app.service;

import java.sql.SQLException;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;

/**
 * Turns user input into budget operations. Validation errors come from the domain objects. The
 * database is written first and the model is only changed when that succeeds.
 */
public class BudgetService {
  private final Budget budget;
  private final BudgetLimitRepository repository;

  public BudgetService(Budget budget, BudgetLimitRepository repository) {
    this.budget = Objects.requireNonNull(budget, "budget");
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Sets the monthly limit for a category, replacing any earlier limit for it.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws SQLException if the limit could not be saved; the budget is then unchanged
   */
  public BudgetLimit setLimit(String categoryName, String limitText) throws SQLException {
    if (categoryName == null || categoryName.isBlank()) {
      throw new IllegalArgumentException("Enter a category.");
    }
    var limit = new BudgetLimit(new Category(categoryName), Amount.parsePositive(limitText));
    repository.save(limit);
    budget.addLimit(limit);
    return limit;
  }

  /**
   * Removes the limit for {@code category}.
   *
   * @throws SQLException if the limit could not be deleted; the budget is then unchanged
   */
  public void removeLimit(Category category) throws SQLException {
    repository.delete(category);
    budget.removeLimit(category);
  }
}
