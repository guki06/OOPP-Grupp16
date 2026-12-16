package se.chalmers.oopp.group16.budget_app.repository;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.utils.PersistenceException;

/**
 * Stores the goals of the {@link se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan}. A
 * goal is identified by its name, ignoring case, since the plan does not allow two goals with the
 * same name.
 */
public interface SavingsGoalRepository {
  /** Returns every stored goal in the order they were created. */
  List<SavingsGoal> findAll() throws PersistenceException;

  /**
   * Stores a goal called {@code name}, replacing the stored goal with the same name if there is
   * one.
   */
  void insertOrUpdate(String name, Amount targetAmount, Amount savedAmount)
      throws PersistenceException;

  /**
   * Removes the goal with {@code nameKey} (see {@link SavingsGoal#nameKey()}); does nothing if
   * there is none.
   */
  void deleteByKey(String nameKey) throws PersistenceException;
}
