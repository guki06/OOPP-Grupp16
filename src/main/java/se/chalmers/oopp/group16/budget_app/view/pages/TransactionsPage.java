package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionsPage extends AnchorPane {
  ILogger logger;
  Model model;
  Services services;

  public TransactionsPage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("TransactionsPage.fxml"));
  }
}
