package se.chalmers.oopp.group16.budget_app.repository;

import java.sql.SQLException;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;

/**
 * Stores the monthly category limits of the {@link
 * se.chalmers.oopp.group16.budget_app.model.budget.Budget}.
 */
public interface BudgetLimitRepository {
  /** Returns every stored limit, ordered by category name. */
  List<BudgetLimit> findAll() throws SQLException;

  /** Stores {@code limit}, replacing any earlier limit for the same category. */
  void save(BudgetLimit limit) throws SQLException;

  /** Removes the limit for {@code category}; does nothing if there is none. */
  void delete(Category category) throws SQLException;
}
