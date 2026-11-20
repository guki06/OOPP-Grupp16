package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.Model;

public abstract class AbstractPage extends HBox {

  Model model;

  public AbstractPage(Model model) {
    this.model = model;
  }
}
