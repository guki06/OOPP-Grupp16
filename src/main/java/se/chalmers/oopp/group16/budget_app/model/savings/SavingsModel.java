package se.chalmers.oopp.group16.budget_app.model.savings;

import java.util.List;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class SavingsModel {
  private final ObservableList<SavingsGoal> goals = new ObservableList<>();

  public List<SavingsGoal> getSavingsGoals() {
    return goals.get();
  }

  public Subscription onSavingsGoalsChange(Consumer<List<SavingsGoal>> listener) {
    return goals.subscribe(listener);
  }

  public void addSavingsGoal(SavingsGoal goal) {
    goals.add(goal);
  }
}
