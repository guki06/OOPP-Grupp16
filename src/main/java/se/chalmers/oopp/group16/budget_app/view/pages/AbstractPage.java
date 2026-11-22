package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.layout.StackPane;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

public abstract class AbstractPage extends StackPane {

  ILogger logger;
  Model model;
  Controllers controllers;

  public AbstractPage(ILogger logger, Model model, Controllers controllers) {
    this.logger = logger;
    this.model = model;
    this.controllers = controllers;
  }

  public AbstractPage(Model model, Controllers controllers) {
    this.logger = LoggerFactory.createVoidLogger();
    this.model = model;
    this.controllers = controllers;
  }
}
