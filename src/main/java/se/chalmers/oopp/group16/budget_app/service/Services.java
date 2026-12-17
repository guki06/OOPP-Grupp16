package se.chalmers.oopp.group16.budget_app.service;

import java.time.Clock;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/**
 * Creates and gives access to the application services. The views call services to load their page
 * model and to change it; services coordinate the models with the repositories.
 */
public class Services {
  private final BudgetService budget;
  private final CategoryService categories;
  private final NavigationService nav;
  private final SavingsService savings;
  private final StatisticsService statistics;
  private final TransactionsService transactions;

  public Services(
      Model model,
      TransactionRepository repository,
      CategoryRepository categories,
      BudgetLimitRepository limits,
      SavingsGoalRepository goals,
      ILogger logger) {
    Clock clock = Clock.systemDefaultZone();
    this.budget = new BudgetService(limits, repository, clock);
    this.categories = new CategoryService(categories);
    this.nav = new NavigationService(model.nav());
    this.savings = new SavingsService(goals);
    this.statistics = new StatisticsService(repository, clock);
    this.transactions = new TransactionsService(repository, categories, clock, logger);
  }

  /** Loads the budget and sets and removes budget limits. */
  public BudgetService budget() {
    return budget;
  }

  /** Loads category catalogs and creates categories. */
  public CategoryService categories() {
    return categories;
  }

  /** Switches between pages. */
  public NavigationService nav() {
    return nav;
  }

  /** Loads the savings plan and creates, deposits to and removes savings goals. */
  public SavingsService savings() {
    return savings;
  }

  /** Loads the statistics. */
  public StatisticsService statistics() {
    return statistics;
  }

  /** Loads, registers, edits, deletes and filters transactions. */
  public TransactionsService transactions() {
    return transactions;
  }
}
