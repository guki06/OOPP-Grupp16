package se.chalmers.oopp.group16.budget_app.model.savings;

public class SavingsGoal {
  private final String name;
  private final int targetAmount;
  private final int savedAmount;

  public SavingsGoal(String name, int targetAmount, int savedAmount) {
    this.name = name;
    this.targetAmount = targetAmount;
    this.savedAmount = savedAmount;
  }

  public String getName() {
    return name;
  }

  public int getTargetAmount() {
    return targetAmount;
  }

  public int getSavedAmount() {
    return savedAmount;
  }

  public double getProgressPercentage() {
    return savedAmount * 100.0 / targetAmount;
  }

  public int getRemainingAmount() {
    return Math.max(0, targetAmount - savedAmount);
  }
}
