package se.chalmers.oopp.group16.budget_app.repository;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.utils.PersistenceException;

/**
 * Stores the monthly category limits of the {@link
 * se.chalmers.oopp.group16.budget_app.model.budget.Budget}.
 */
public interface BudgetLimitRepository {
  /** Returns every stored limit, ordered by category name. */
  List<BudgetLimit> findAll() throws PersistenceException;

  /**
   * Stores {@code limit} for {@code category}, replacing any earlier limit for the same category.
   * The category is created if it does not exist yet.
   */
  void insertOrUpdate(Category category, Amount limit) throws PersistenceException;

  /**
   * Removes the limit for the category with {@code nameKey} (see {@link Category#matchingKey()});
   * does nothing if there is none.
   */
  void deleteByKey(String nameKey) throws PersistenceException;
}
