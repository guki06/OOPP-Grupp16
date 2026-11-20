package se.chalmers.oopp.group16.budget_app.model;

import java.util.ArrayList;
import java.util.Collection;

public class Model {

  public enum Page {
    HomePage,
    AnotherPage,
  }

  public Page currentPage;

  Collection<PaginationListener> paginationListeners = new ArrayList<>();

  public Model(Page currentPage) {
    this.currentPage = currentPage;
  }

  public Page getCurrentPage() {
    return currentPage;
  }

  public void setCurrentPage(Page page) {
    this.currentPage = page;

    System.out.println("Go to Page." + page.toString());

    for (PaginationListener listener : this.paginationListeners) {
      listener.handle(page);
    }
  }

  public void onPagination(PaginationListener listener) {
    this.paginationListeners.add(listener);
  }
}
