package se.chalmers.oopp.group16.budget_app;

import se.chalmers.oopp.group16.budget_app.budget.BudgetService;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationService;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.savings.SavingsService;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsService;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class Services {
  private final BudgetService budget;
  private final NavigationService nav;
  private final SavingsService savings;
  private final TransactionsService transactions;

  public Services(
      Model model,
      TransactionRepository repository,
      CategoryRepository categories,
      ILogger logger) {
    this.budget = new BudgetService(model.budget());
    this.nav = new NavigationService(model.nav());
    this.savings = new SavingsService(model.savings());
    this.transactions =
        new TransactionsService(model.transactions(), repository, categories, logger);
  }

  public BudgetService budget() {
    return this.budget;
  }

  public NavigationService nav() {
    return this.nav;
  }

  public SavingsService savings() {
    return this.savings;
  }

  public TransactionsService transactions() {
    return this.transactions;
  }
}
