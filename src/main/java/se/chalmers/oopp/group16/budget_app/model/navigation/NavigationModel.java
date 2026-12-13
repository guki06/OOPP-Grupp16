package se.chalmers.oopp.group16.budget_app.model.navigation;

import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class NavigationModel {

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

  public static NavigationModel defaultModel() {
    return new NavigationModel(Page.HomePage);
  }

  public Page getCurrentPage() {
    return currentPage.get();
  }

  public Subscription onCurrentPageChange(Consumer<Page> consumer) {
    return currentPage.subscribe(consumer);
  }

  public void setCurrentPage(Page page) {
    currentPage.set(page);
  }
}
