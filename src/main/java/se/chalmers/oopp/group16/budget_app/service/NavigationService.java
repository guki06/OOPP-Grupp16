package se.chalmers.oopp.group16.budget_app.service;

import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel.Page;

/** Changes the current page when the user selects one in the navigation. */
public class NavigationService {

  private final NavigationModel navModel;

  public NavigationService(NavigationModel navModel) {
    this.navModel = navModel;
  }

  /** Shows {@code page}. */
  public void goToPage(Page page) {
    navModel.setCurrentPage(page);
  }
}
