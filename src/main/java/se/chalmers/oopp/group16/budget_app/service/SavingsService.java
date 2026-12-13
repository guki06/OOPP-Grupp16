package se.chalmers.oopp.group16.budget_app.service;

import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;

/** Turns user input into savings operations. Validation errors come from the domain objects. */
public class SavingsService {
  private final SavingsPlan plan;

  public SavingsService(SavingsPlan plan) {
    this.plan = plan;
  }

  /**
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   */
  public SavingsGoal createGoal(String name, String targetText) {
    var goal = new SavingsGoal(name, Amount.parsePositive(targetText));
    plan.addGoal(goal);
    return goal;
  }

  /**
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   */
  public SavingsGoal deposit(SavingsGoal goal, String amountText) {
    return plan.deposit(goal, Amount.parsePositive(amountText));
  }

  public void removeGoal(SavingsGoal goal) {
    plan.removeGoal(goal);
  }
}
