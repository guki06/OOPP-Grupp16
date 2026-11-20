package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

public class Model {
  private final NavigationModel navModel;

  public Model(NavigationModel navModel) {
    this.navModel = navModel;
  }

  public static Model defaultModel() {
    ILogger logger = LoggerFactory.createStdoutLogger();
    return new Model(NavigationModel.defaultModel(logger));
  }

  public NavigationModel nav() {
    return this.navModel;
  }
}
