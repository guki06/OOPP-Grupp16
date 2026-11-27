package se.chalmers.oopp.group16.budget_app.navigation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class NavigationModelTest {

  @Test
  void navigatingToAnotherPage_notifiesListeners() {
    NavigationModel navigation =
        new NavigationModel(LoggerFactory.createVoidLogger(), Page.HomePage);
    NavigationService controller = new NavigationService(navigation);
    var notifications = new ArrayList<Page>();

    navigation.onPagination(
        newPage -> {
          notifications.add(newPage);
        });

    controller.goToPage(Page.CalendarPage);

    assertEquals(notifications.size(), 1);
  }

  @Test
  void navigatingToTheSamePage_DoesntNotifyListeners() {
    NavigationModel navigation =
        new NavigationModel(LoggerFactory.createVoidLogger(), Page.HomePage);
    NavigationService controller = new NavigationService(navigation);
    var notifications = new ArrayList<Page>();

    navigation.onPagination(
        newPage -> {
          notifications.add(newPage);
        });

    controller.goToPage(Page.HomePage);

    assertEquals(notifications.size(), 0);
  }
}
