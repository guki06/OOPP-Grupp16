package se.chalmers.oopp.group16.budget_app.navigation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class NavigationModel {

  public enum Page {
    HomePage,
    CalendarPage,
    StatisticsPage,
    TransactionsPage,
    SavingsPage,
  }

  ILogger logger;
  Page currentPage;

  Collection<Consumer<Page>> paginationListeners = new ArrayList<>();

  public NavigationModel(ILogger logger, Page currentPage) {
    this.logger = logger;
    this.currentPage = currentPage;
  }

  public static NavigationModel defaultModel(ILogger logger) {
    return new NavigationModel(logger, Page.HomePage);
  }

  public Page getCurrentPage() {
    return currentPage;
  }

  void setCurrentPage(Page page) {
    if (page == currentPage) return;

    this.currentPage = page;

    logger.debug("Go to Page." + page.toString());

    for (var listener : this.paginationListeners) {
      listener.accept(page);
    }
  }

  public void onPagination(Consumer<Page> listener) {
    this.paginationListeners.add(listener);
  }
}
