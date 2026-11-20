package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.budget.BudgetController;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationController;

public class Controllers {
  private final BudgetController budget;
  private final NavigationController nav;

  public Controllers(Model model) {
    this.budget = new BudgetController(model.budget());
    this.nav = new NavigationController(model.nav());
  }

  public BudgetController budget() {
    return this.budget;
  }

  public NavigationController nav() {
    return this.nav;
  }
}
