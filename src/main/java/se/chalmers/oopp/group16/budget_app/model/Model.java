package se.chalmers.oopp.group16.budget_app.model;

import java.time.Clock;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionFilter;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/** The application state. Budget and statistics are calculated from the one shared ledger. */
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

  public static Model defaultModel(ILogger logger, List<Transaction> transactions) {
    var ledger = new TransactionLedger(transactions);
    return new Model(
        NavigationModel.defaultModel(logger),
        ledger,
        new TransactionFilter(ledger, Clock.systemDefaultZone()),
        new Budget(ledger),
        new SavingsPlan());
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
