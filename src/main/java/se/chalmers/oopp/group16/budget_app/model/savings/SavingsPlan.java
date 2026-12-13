package se.chalmers.oopp.group16.budget_app.model.savings;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * The user's savings goals. Operations either succeed and notify observers, or throw and leave the
 * plan unchanged.
 */
public class SavingsPlan {
  private final ObservableList<SavingsGoal> goals = new ObservableList<>();

  public List<SavingsGoal> getGoals() {
    return List.copyOf(goals.get());
  }

  /**
   * @throws IllegalArgumentException if a goal with the same name already exists
   */
  public void addGoal(SavingsGoal goal) {
    Objects.requireNonNull(goal, "goal");
    if (goals.get().stream().anyMatch(existing -> existing.hasSameName(goal.name()))) {
      throw new IllegalArgumentException("There is already a goal called " + goal.name() + ".");
    }
    goals.add(goal);
  }

  public void removeGoal(SavingsGoal goal) {
    goals.remove(goal);
  }

  /**
   * Deposits {@code amount} into {@code goal} and returns the updated goal.
   *
   * @throws IllegalArgumentException if the goal is not in the plan or the amount is not positive
   */
  public SavingsGoal deposit(SavingsGoal goal, Amount amount) {
    int index = goals.get().indexOf(goal);
    if (index < 0) {
      throw new IllegalArgumentException("That savings goal no longer exists.");
    }
    SavingsGoal updated = goal.deposit(amount);
    goals.set(index, updated);
    return updated;
  }

  public Amount getTotalSaved() {
    return goals.get().stream().map(SavingsGoal::savedAmount).reduce(Amount.ZERO, Amount::add);
  }

  public Subscription onChange(Consumer<List<SavingsGoal>> listener) {
    return goals.subscribe(items -> listener.accept(getGoals()));
  }
}
