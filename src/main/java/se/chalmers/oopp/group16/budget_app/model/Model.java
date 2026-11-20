package se.chalmers.oopp.group16.budget_app.model;

import java.util.ArrayList;
import java.util.Collection;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

public class Model {

  public enum Page {
    HomePage,
    AnotherPage,
  }

  ILogger logger;
  Page currentPage;

  Collection<PaginationListener> paginationListeners = new ArrayList<>();

  public Model(ILogger logger, Page currentPage) {
    this.logger = logger;
    this.currentPage = currentPage;
  }

  public static Model defaultModel() {
    return new Model(LoggerFactory.createStdoutLogger(), Page.HomePage);
  }

  public Page getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Page page) {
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
