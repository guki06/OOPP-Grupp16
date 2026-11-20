package se.chalmers.oopp.group16.budget_app.controller;

import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.Model.Page;

public class NavigationController {

  private final Model model;

  public NavigationController(Model model) {
    this.model = model;
  }

  public void goToPage(Page page) {
    this.model.setCurrentPage(page);
  }
}
