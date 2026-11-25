package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.budget.BudgetService;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationService;

public class Services {
  private final BudgetService budget;
  private final NavigationService nav;

  public Services(Model model) {
    this.budget = new BudgetService(model.budget());
    this.nav = new NavigationService(model.nav());
  }

  public BudgetService budget() {
    return this.budget;
  }

  public NavigationService nav() {
    return this.nav;
  }
}
