package se.chalmers.oopp.group16.budget_app.model;

import java.time.Clock;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionFilter;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;

/**
 * The root of the domain model and the application state. Budget and statistics are calculated from
 * the one shared {@link TransactionLedger}, so an income or expense registered anywhere is seen
 * everywhere. The model knows nothing about JavaFX or the database.
 */
public class Model {
  private final NavigationModel navModel;
  private final TransactionLedger ledger;
  private final TransactionFilter transactionFilter;
  private final Budget budget;
  private final SavingsPlan savings;

  public Model(
      NavigationModel navModel,
      TransactionLedger ledger,
      TransactionFilter transactionFilter,
      Budget budget,
      SavingsPlan savings) {
    this.navModel = navModel;
    this.ledger = ledger;
    this.transactionFilter = transactionFilter;
    this.budget = budget;
    this.savings = savings;
  }

  /** Creates a model with no stored data, as for a first start. */
  public static Model defaultModel() {
    return defaultModel(List.of(), List.of(), List.of());
  }

  /** Creates a model from stored transactions, budget limits and savings goals. */
  public static Model defaultModel(
      List<Transaction> transactions, List<BudgetLimit> limits, List<SavingsGoal> goals) {
    var ledger = new TransactionLedger(transactions);
    return new Model(
        NavigationModel.defaultModel(),
        ledger,
        new TransactionFilter(ledger, Clock.systemDefaultZone()),
        new Budget(ledger, limits),
        new SavingsPlan(goals));
  }

  public NavigationModel nav() {
    return navModel;
  }

  public TransactionLedger ledger() {
    return ledger;
  }

  public TransactionFilter transactionFilter() {
    return transactionFilter;
  }

  public Budget budget() {
    return budget;
  }

  public SavingsPlan savings() {
    return savings;
  }
}
