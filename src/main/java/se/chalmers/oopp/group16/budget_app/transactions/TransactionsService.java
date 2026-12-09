package se.chalmers.oopp.group16.budget_app.transactions;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.money.Amount;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository.TransactionDraft;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionsService {
  private final TransactionsModel model;
  private final TransactionRepository repository;
  private final CategoryRepository categories;
  private final ILogger logger;

  public TransactionsService(
      TransactionsModel model,
      TransactionRepository repository,
      CategoryRepository categories,
      ILogger logger) {
    this.model = model;
    this.repository = repository;
    this.categories = categories;
    this.logger = logger;
  }

  public List<CategoryEntry> listCategories() throws SQLException {
    return categories.findAll();
  }

  public Transaction createTransaction(
      LocalDate date,
      String account,
      String notes,
      Long categoryId,
      String amountText,
      boolean expense)
      throws SQLException {
    if (date == null) {
      throw new IllegalArgumentException("Choose a date.");
    }
    Amount amount = Amount.parseEntry(amountText, expense);
    String accountName = account.strip();
    var draft =
        new TransactionDraft(
            date, accountName.isEmpty() ? null : accountName, notes, categoryId, amount);
    Transaction saved = repository.create(draft);
    model.addTransaction(saved);
    return saved;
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
