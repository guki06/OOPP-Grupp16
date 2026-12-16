package se.chalmers.oopp.group16.budget_app.service;

import java.time.Clock;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;

/**
 * Loads the budget page's model and turns user input into budget operations. Validation errors come
 * from the domain objects. The database is written first and the model is only changed when that
 * succeeds.
 */
public class BudgetService {
  private final BudgetLimitRepository limits;
  private final TransactionRepository transactions;
  private final Clock clock;

  public BudgetService(
      BudgetLimitRepository limits, TransactionRepository transactions, Clock clock) {
    this.limits = Objects.requireNonNull(limits, "limits");
    this.transactions = Objects.requireNonNull(transactions, "transactions");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * Loads the stored limits and the transactions they are evaluated against.
   *
   * @throws PersistenceException if the data could not be read
   */
  public Budget loadBudget() throws PersistenceException {
    return new Budget(TransactionLedger.of(transactions.findAll()), clock, limits.findAll());
  }

  /**
   * Sets the monthly limit for a category in {@code budget}, replacing any earlier limit for it.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if the limit could not be saved; the budget is then unchanged
   */
  public BudgetLimit setLimit(Budget budget, String categoryName, String limitText)
      throws PersistenceException, IllegalArgumentException {
    if (categoryName == null || categoryName.isBlank()) {
      throw new IllegalArgumentException("Enter a category.");
    }
    var limit = BudgetLimit.of(Category.of(categoryName), Amount.parsePositive(limitText));
    limits.insertOrUpdate(limit.category(), limit.limit());
    budget.addLimit(limit);
    return limit;
  }

  /**
   * Removes the limit for {@code category} from {@code budget}.
   *
   * @throws PersistenceException if the limit could not be deleted; the budget is then unchanged
   */
  public void removeLimit(Budget budget, Category category) throws PersistenceException {
    limits.deleteByKey(category.matchingKey());
    budget.removeLimit(category);
  }
}
