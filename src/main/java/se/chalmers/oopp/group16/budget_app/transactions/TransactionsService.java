package se.chalmers.oopp.group16.budget_app.transactions;

import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionsService {
  private final TransactionsModel model;
  private final ILogger logger;

  public TransactionsService(TransactionsModel model, ILogger logger) {
    this.model = model;
    this.logger = logger;
  }

  public void editTransaction(Transaction transaction) {
    logger.info("Edit transaction: " + transaction);
  }

  public void selectDateRange(DateRange range) {
    model.setDateRange(range);
  }

  public void deleteTransaction(Transaction transaction) {
    model.removeTransaction(transaction);
    logger.info("Delete transaction: " + transaction);
  }
}
