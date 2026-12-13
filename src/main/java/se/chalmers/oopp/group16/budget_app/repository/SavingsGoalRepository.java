package se.chalmers.oopp.group16.budget_app.repository;

import java.sql.SQLException;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;

/**
 * Stores the goals of the {@link se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan}. A
 * goal is identified by its name, ignoring case, since the plan does not allow two goals with the
 * same name.
 */
public interface SavingsGoalRepository {
  /** Returns every stored goal in the order they were created. */
  List<SavingsGoal> findAll() throws SQLException;

  /** Stores {@code goal}, replacing the stored goal with the same name if there is one. */
  void save(SavingsGoal goal) throws SQLException;

  /** Removes the goal with the same name as {@code goal}; does nothing if there is none. */
  void delete(SavingsGoal goal) throws SQLException;
}
