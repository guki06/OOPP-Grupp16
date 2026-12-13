package se.chalmers.oopp.group16.budget_app.service;

import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsModel;

public class SavingsService {
  private final SavingsModel model;

  public SavingsService(SavingsModel model) {
    this.model = model;
  }

  public void addSavingsGoal(SavingsGoal goal) {
    model.addSavingsGoal(goal);
  }
}
