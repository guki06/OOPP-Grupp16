package se.chalmers.oopp.group16.budget_app.service;

import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel.Page;

public class NavigationService {

  private final NavigationModel navModel;

  public NavigationService(NavigationModel navModel) {
    this.navModel = navModel;
  }

  public void goToPage(Page page) {
    navModel.setCurrentPage(page);
  }
}
