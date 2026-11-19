package se.chalmers.oopp.group16.budget_app.model;

public class Model {

  public enum Page {
    HomePage,
  }

  Page currentPage;

  public Model(Page currentPage) {
    this.currentPage = currentPage;
  }

  public Page getCurrentPage() {
    return currentPage;
  }
}
