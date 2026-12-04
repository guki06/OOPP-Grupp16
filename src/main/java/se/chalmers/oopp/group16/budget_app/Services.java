
package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.budget.BudgetService;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationService;
import se.chalmers.oopp.group16.budget_app.savings.SavingsService;

public class Services {
  private final BudgetService budget;
  private final NavigationService nav;
  private final SavingsService savings;

  public Services(Model model) {
    this.budget = new BudgetService(model.budget());
    this.nav = new NavigationService(model.nav());
    this.savings = new SavingsService(model.savings());
  }

  public BudgetService budget() {
    return this.budget;
  }

  public NavigationService nav() {
    return this.nav;
  }

  public SavingsService savings() {
    return this.savings;
  }
}
