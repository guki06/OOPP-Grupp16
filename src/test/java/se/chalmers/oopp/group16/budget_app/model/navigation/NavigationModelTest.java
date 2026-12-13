package se.chalmers.oopp.group16.budget_app.model.navigation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.service.NavigationService;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class NavigationModelTest {

  @Test
  void navigatingToAnotherPage_notifiesListeners() {
    NavigationModel navigation =
        new NavigationModel(LoggerFactory.createVoidLogger(), Page.HomePage);
    NavigationService controller = new NavigationService(navigation);
    var notifications = new ArrayList<Page>();

    navigation.onCurrentPageChange(newPage -> notifications.add(newPage));

    controller.goToPage(Page.BudgetPage);

    assertEquals(notifications.size(), 1);
  }

  @Test
  void navigatingToTheSamePage_DoesNotNotifyListeners() {
    NavigationModel navigation =
        new NavigationModel(LoggerFactory.createVoidLogger(), Page.HomePage);
    NavigationService controller = new NavigationService(navigation);
    var notifications = new ArrayList<Page>();

    navigation.onCurrentPageChange(newPage -> notifications.add(newPage));

    controller.goToPage(Page.HomePage);

    assertEquals(notifications.size(), 0);
  }
}
