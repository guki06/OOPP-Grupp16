package se.chalmers.oopp.group16.budget_app.model.navigation;

import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/** Which page is shown. The main layout observes it and swaps the page when it changes. */
public class NavigationModel {

  /** The pages of the application. */
  public enum Page {
    HomePage,
    BudgetPage,
    StatisticsPage,
    TransactionsPage,
    SavingsPage,
  }

  private final ObservableValue<Page> currentPage;

  public NavigationModel(Page currentPage) {
    this.currentPage = new ObservableValue<>(currentPage);
  }

  /** A model that starts on the home page. */
  public static NavigationModel defaultModel() {
    return new NavigationModel(Page.HomePage);
  }

  public Page getCurrentPage() {
    return currentPage.get();
  }

  /** Notifies {@code consumer} with the new page whenever it changes. */
  public Subscription onCurrentPageChange(Consumer<Page> consumer) {
    return currentPage.subscribe(consumer);
  }

  public void setCurrentPage(Page page) {
    currentPage.set(page);
  }
}
