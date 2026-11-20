package se.chalmers.oopp.group16.budget_app.navigation;

import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;

public class NavigationController {

  private final NavigationModel navModel;

  public NavigationController(NavigationModel navModel) {
    this.navModel = navModel;
  }

  public void goToPage(Page page) {
    navModel.setCurrentPage(page);
  }
}
