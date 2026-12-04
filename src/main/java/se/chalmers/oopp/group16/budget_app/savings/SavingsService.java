package se.chalmers.oopp.group16.budget_app.savings;

public class SavingsService {
  private final SavingsModel model;

  public SavingsService(SavingsModel model) {
    this.model = model;
  }

  public void addSavingsGoal(SavingsGoal goal) {
    model.addSavingsGoal(goal);
  }
}
