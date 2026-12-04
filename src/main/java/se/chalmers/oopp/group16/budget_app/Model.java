package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.savings.SavingsModel;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class Model {
  private final NavigationModel navModel;
  private final BudgetModel budgetModel;
  private final SavingsModel savingsModel;

  public Model(NavigationModel navModel, BudgetModel budgetModel, SavingsModel savingsModel) {
    this.navModel = navModel;
    this.budgetModel = budgetModel;
    this.savingsModel = savingsModel;
  }

  public static Model defaultModel(ILogger logger) {
    return new Model(
        NavigationModel.defaultModel(logger), BudgetModel.defaultModel(logger), new SavingsModel());
  }

  public NavigationModel nav() {
    return this.navModel;
  }

  public BudgetModel budget() {
    return this.budgetModel;
  }

  public SavingsModel savings() {
    return this.savingsModel;
  }
}
