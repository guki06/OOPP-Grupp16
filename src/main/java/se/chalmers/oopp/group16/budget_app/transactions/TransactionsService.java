package se.chalmers.oopp.group16.budget_app.transactions;

import java.sql.SQLException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionsService {
  private final TransactionsModel model;
  private final TransactionRepository repository;
  private final ILogger logger;

  public TransactionsService(
      TransactionsModel model, TransactionRepository repository, ILogger logger) {
    this.model = model;
    this.repository = repository;
    this.logger = logger;
  }

  public void editTransaction(Transaction transaction) {
    logger.info("Edit transaction: " + transaction);
  }

  public void selectDateRange(DateRange range) {
    model.setDateRange(range);
  }

  public void deleteTransaction(Transaction transaction) {
    try {
      repository.delete(transaction.id());
      model.removeTransaction(transaction);
    } catch (SQLException ex) {
      logger.error("Could not delete transaction: " + ex.getMessage());
    }
  }
}
