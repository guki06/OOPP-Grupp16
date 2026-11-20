package se.chalmers.oopp.group16.budget_app.navigation;

import java.util.ArrayList;
import java.util.Collection;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class NavigationModel {

  public enum Page {
    HomePage,
    AnotherPage,
  }

  @FunctionalInterface
  public interface PaginationListener {
    public abstract void handle(Page newPage);
  }

  ILogger logger;
  Page currentPage;

  Collection<PaginationListener> paginationListeners = new ArrayList<>();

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

    for (PaginationListener listener : this.paginationListeners) {
      listener.handle(page);
    }
  }

  public void onPagination(PaginationListener listener) {
    this.paginationListeners.add(listener);
  }
}
