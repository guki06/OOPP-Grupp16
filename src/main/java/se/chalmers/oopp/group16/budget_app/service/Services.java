package se.chalmers.oopp.group16.budget_app.service;

import java.time.Clock;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/**
 * Creates and gives access to the application services. The views call services to change the
 * model; services coordinate the model with the repositories.
 */
public class Services {
  private final BudgetService budget;
  private final NavigationService nav;
  private final SavingsService savings;
  private final TransactionsService transactions;

  public Services(
      Model model,
      TransactionRepository repository,
      CategoryRepository categories,
      BudgetLimitRepository limits,
      SavingsGoalRepository goals,
      ILogger logger) {
    this.budget = new BudgetService(model.budget(), limits);
    this.nav = new NavigationService(model.nav());
    this.savings = new SavingsService(model.savings(), goals);
    this.transactions =
        new TransactionsService(
            model.ledger(),
            model.transactionFilter(),
            repository,
            categories,
            Clock.systemDefaultZone(),
            logger);
  }

  public BudgetService budget() {
    return budget;
  }

  public NavigationService nav() {
    return nav;
  }

  public SavingsService savings() {
    return savings;
  }

  public TransactionsService transactions() {
    return transactions;
  }
}
