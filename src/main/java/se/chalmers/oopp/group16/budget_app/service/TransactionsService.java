package se.chalmers.oopp.group16.budget_app.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.transactions.DateRange;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository.TransactionDraft;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionsService {
  public record TransactionInput(
      LocalDate date,
      String account,
      String notes,
      Long categoryId,
      String amountText,
      boolean expense) {}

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

  public Transaction createTransaction(TransactionInput input) throws SQLException {
    Amount amount = Amount.parseEntry(input.amountText(), input.expense());
    Transaction saved = repository.create(toDraft(input, amount, trimAccount(input.account())));
    model.addTransaction(saved);
    return saved;
  }

  public Transaction editTransaction(Transaction original, TransactionInput input)
      throws SQLException {
    String amountText = input.amountText().strip().replace(',', '.');
    boolean sameAmount =
        input.expense() == (original.amount().milliunits() < 0)
            && amountText.equals(original.amount().magnitudeInKronor().toPlainString());
    Amount amount =
        sameAmount ? original.amount() : Amount.parseEntry(input.amountText(), input.expense());
    String account =
        input.account().equals(Objects.toString(original.account(), ""))
            ? original.account()
            : trimAccount(input.account());
    Transaction saved = repository.edit(original.id(), toDraft(input, amount, account));
    model.replaceTransaction(saved);
    return saved;
  }

  private TransactionDraft toDraft(TransactionInput input, Amount amount, String account) {
    if (input.date() == null) {
      throw new IllegalArgumentException("Choose a date.");
    }
    return new TransactionDraft(input.date(), account, input.notes(), input.categoryId(), amount);
  }

  private String trimAccount(String account) {
    String trimmed = account.strip();
    return trimmed.isEmpty() ? null : trimmed;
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
