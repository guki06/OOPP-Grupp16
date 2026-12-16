package se.chalmers.oopp.group16.budget_app.model.savings;

import java.util.Comparator;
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

  private SavingsPlan() {}

  /** Creates a plan without goals. */
  public static SavingsPlan empty() {
    return new SavingsPlan();
  }

  /**
   * Creates a plan with stored goals, for example loaded from the database.
   *
   * @throws IllegalArgumentException if two goals have the same name
   */
  public static SavingsPlan of(List<SavingsGoal> initialGoals) throws IllegalArgumentException {
    var plan = new SavingsPlan();
    initialGoals.forEach(plan::addGoal);
    return plan;
  }

  /** Returns a snapshot of the goals, in the order they were added. */
  public List<SavingsGoal> getGoals() {
    return List.copyOf(goals.get());
  }

  /** Returns a snapshot of the goals, sorted by {@code order}. */
  public List<SavingsGoal> getGoals(Comparator<SavingsGoal> order) {
    Objects.requireNonNull(order, "order");
    return goals.get().stream().sorted(order).toList();
  }

  /**
   * The target of {@code goal} as a share of the largest target in the plan, from 0 to 1. Lets
   * goals be drawn at sizes that compare with each other.
   *
   * @throws IllegalArgumentException if the goal is not in the plan
   */
  public double getTargetShare(SavingsGoal goal) throws IllegalArgumentException {
    requireGoal(goal);
    Amount largest =
        goals.get().stream()
            .map(SavingsGoal::targetAmount)
            .max(Comparator.naturalOrder())
            .orElseThrow();
    return goal.targetAmount().percentageOf(largest) / 100;
  }

  /**
   * Checks that {@code goal} could be added, without changing the plan. Lets a caller validate a
   * goal before saving it elsewhere.
   *
   * @throws IllegalArgumentException if a goal with the same name already exists
   */
  public void checkCanAdd(SavingsGoal goal) throws IllegalArgumentException {
    Objects.requireNonNull(goal, "goal");
    if (goals.get().stream().anyMatch(existing -> existing.hasSameName(goal.name()))) {
      throw new IllegalArgumentException("There is already a goal called " + goal.name() + ".");
    }
  }

  /**
   * Adds a new goal at the end of the plan.
   *
   * @throws IllegalArgumentException if a goal with the same name already exists
   */
  public void addGoal(SavingsGoal goal) throws IllegalArgumentException {
    checkCanAdd(goal);
    goals.add(goal);
  }

  /** Removes {@code goal}; does nothing if it is not in the plan. */
  public void removeGoal(SavingsGoal goal) {
    goals.remove(goal);
  }

  /**
   * Returns {@code goal} if it is in the plan.
   *
   * @throws IllegalArgumentException if the goal has been removed or replaced
   */
  public SavingsGoal requireGoal(SavingsGoal goal) throws IllegalArgumentException {
    if (!goals.get().contains(goal)) {
      throw new IllegalArgumentException("That savings goal no longer exists.");
    }
    return goal;
  }

  /**
   * Puts {@code updated} in the place of {@code original}, for example after a deposit.
   *
   * @throws IllegalArgumentException if {@code original} is not in the plan or the goals have
   *     different names
   */
  public void replaceGoal(SavingsGoal original, SavingsGoal updated)
      throws IllegalArgumentException {
    Objects.requireNonNull(updated, "updated");
    int index = goals.get().indexOf(requireGoal(original));
    if (!original.hasSameName(updated.name())) {
      throw new IllegalArgumentException("A goal can only be replaced by a goal with its name.");
    }
    goals.set(index, updated);
  }

  /** Notifies {@code listener} with a snapshot of the goals whenever they change. */
  public Subscription onChange(Consumer<List<SavingsGoal>> listener) {
    return goals.subscribe(items -> listener.accept(getGoals()));
  }
}
