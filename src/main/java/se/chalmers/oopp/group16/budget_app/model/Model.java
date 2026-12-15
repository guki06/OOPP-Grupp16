package se.chalmers.oopp.group16.budget_app.model;

import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;

/**
 * The state that is shared by the whole application: which page is shown. Each page has its own
 * model, such as {@link
 * se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsPageModel}, which its service
 * loads from the database when the page is opened. The database is therefore the single source of
 * truth, and no page model depends on another. The model knows nothing about JavaFX or the
 * database.
 */
public class Model {
  private final NavigationModel navModel;

  public Model(NavigationModel navModel) {
    this.navModel = navModel;
  }

  /** Creates the model for a new start of the application. */
  public static Model defaultModel() {
    return new Model(NavigationModel.defaultModel());
  }

  /** The page the user is on. */
  public NavigationModel nav() {
    return navModel;
  }
}
