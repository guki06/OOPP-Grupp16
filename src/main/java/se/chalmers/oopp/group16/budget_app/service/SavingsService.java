package se.chalmers.oopp.group16.budget_app.service;

import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;

/**
 * Turns user input into savings operations. Validation errors come from the domain objects. Every
 * operation is validated by the model first, then written to the database, and only then applied to
 * the model, so a failed save leaves the plan unchanged.
 */
public class SavingsService {
  private final SavingsPlan plan;
  private final SavingsGoalRepository repository;

  public SavingsService(SavingsPlan plan, SavingsGoalRepository repository) {
    this.plan = Objects.requireNonNull(plan, "plan");
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Creates a goal with nothing saved yet.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if the goal could not be saved
   */
  public SavingsGoal createGoal(String name, String targetText)
      throws PersistenceException, IllegalArgumentException {
    var goal = new SavingsGoal(name, Amount.parsePositive(targetText));
    plan.checkCanAdd(goal);
    repository.insertOrUpdate(goal.name(), goal.targetAmount(), goal.savedAmount());
    plan.addGoal(goal);
    return goal;
  }

  /**
   * Adds a deposit to {@code goal} and returns the updated goal.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if the deposit could not be saved
   */
  public SavingsGoal deposit(SavingsGoal goal, String amountText)
      throws PersistenceException, IllegalArgumentException {
    SavingsGoal updated = plan.requireGoal(goal).deposit(Amount.parsePositive(amountText));
    repository.insertOrUpdate(updated.name(), updated.targetAmount(), updated.savedAmount());
    plan.replaceGoal(goal, updated);
    return updated;
  }

  /**
   * Removes {@code goal} from the plan.
   *
   * @throws PersistenceException if the goal could not be deleted; the plan is then unchanged
   */
  public void removeGoal(SavingsGoal goal) throws PersistenceException {
    repository.deleteByKey(goal.nameKey());
    plan.removeGoal(goal);
  }
}
