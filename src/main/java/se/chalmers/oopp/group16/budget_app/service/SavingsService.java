package se.chalmers.oopp.group16.budget_app.service;

import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;

/**
 * Loads the savings page's model and turns user input into savings operations. Validation errors
 * come from the domain objects. Every operation is validated by the model first, then written to
 * the database, and only then applied to the model, so a failed save leaves the plan unchanged.
 */
public class SavingsService {
  private final SavingsGoalRepository repository;

  public SavingsService(SavingsGoalRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Loads the stored savings goals.
   *
   * @throws PersistenceException if the goals could not be read
   */
  public SavingsPlan loadPlan() throws PersistenceException {
    return SavingsPlan.of(repository.findAll());
  }

  /**
   * Creates a goal in {@code plan} with nothing saved yet.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if the goal could not be saved
   */
  public SavingsGoal createGoal(SavingsPlan plan, String name, String targetText)
      throws PersistenceException, IllegalArgumentException {
    var goal = SavingsGoal.of(name, Amount.parsePositive(targetText));
    plan.checkCanAdd(goal);
    save(goal);
    plan.addGoal(goal);
    return goal;
  }

  /**
   * Adds a deposit to {@code goal} in {@code plan} and returns the updated goal.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if the deposit could not be saved
   */
  public SavingsGoal deposit(SavingsPlan plan, SavingsGoal goal, String amountText)
      throws PersistenceException, IllegalArgumentException {
    SavingsGoal updated = plan.requireGoal(goal).deposit(Amount.parsePositive(amountText));
    save(updated);
    plan.replaceGoal(goal, updated);
    return updated;
  }

  /**
   * Removes {@code goal} from {@code plan}.
   *
   * @throws PersistenceException if the goal could not be deleted; the plan is then unchanged
   */
  public void removeGoal(SavingsPlan plan, SavingsGoal goal) throws PersistenceException {
    repository.deleteByKey(goal.nameKey());
    plan.removeGoal(goal);
  }

  private void save(SavingsGoal goal) throws PersistenceException {
    repository.insertOrUpdate(goal.name(), goal.targetAmount(), goal.savedAmount());
  }
}
