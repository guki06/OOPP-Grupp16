package se.chalmers.oopp.group16.budget_app.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.home.HomePageModel;
import se.chalmers.oopp.group16.budget_app.model.transactions.DateRange;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsPageModel;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository.TransactionDraft;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/**
 * Loads the models of the home and transactions pages, and registers, edits and deletes
 * transactions. The database is written first and the page's ledger is only updated when that
 * succeeds, so a failed save leaves the model unchanged.
 */
public class TransactionsService {
  /** What the user typed in the transaction dialog, before it is validated. */
  public record TransactionInput(
      LocalDate date,
      String account,
      String notes,
      Long categoryId,
      String amountText,
      boolean expense) {}

  private final TransactionRepository repository;
  private final CategoryRepository categories;
  private final Clock clock;
  private final ILogger logger;

  public TransactionsService(
      TransactionRepository repository,
      CategoryRepository categories,
      Clock clock,
      ILogger logger) {
    this.repository = repository;
    this.categories = categories;
    this.clock = clock;
    this.logger = logger;
  }

  /**
   * Loads the stored transactions for a newly opened transactions page.
   *
   * @throws PersistenceException if the transactions could not be read
   */
  public TransactionsPageModel loadTransactionsPage() throws PersistenceException {
    return new TransactionsPageModel(TransactionLedger.of(repository.findAll()), clock);
  }

  /**
   * Loads the stored transactions for a newly opened home page.
   *
   * @throws PersistenceException if the transactions could not be read
   */
  public HomePageModel loadHomePage() throws PersistenceException {
    return new HomePageModel(TransactionLedger.of(repository.findAll()), clock);
  }

  /** The stored categories, for the category picker. */
  public List<CategoryEntry> listCategories() throws PersistenceException {
    return categories.findAll();
  }

  /**
   * Saves a new transaction and adds it to {@code ledger}.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if it could not be saved; the ledger is then unchanged
   */
  public Transaction createTransaction(TransactionLedger ledger, TransactionInput input)
      throws PersistenceException, IllegalArgumentException {
    Amount amount = Amount.parseEntry(input.amountText(), input.expense());
    Transaction saved = repository.create(toDraft(input, amount, trimAccount(input.account())));
    ledger.addTransaction(saved);
    return saved;
  }

  /**
   * Registers an income or expense dated today, as from the quick entry on the home page, and adds
   * it to {@code ledger}.
   *
   * @param categoryName a category name, created if it does not exist yet; blank for none
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   */
  public Transaction registerToday(
      TransactionLedger ledger, String categoryName, String amountText, boolean expense)
      throws PersistenceException, IllegalArgumentException {
    Amount amount = Amount.parseEntry(amountText, expense);
    Long categoryId = null;
    if (categoryName != null && !categoryName.isBlank()) {
      categoryId = categories.findOrCreate(Category.of(categoryName)).id();
    }
    Transaction saved =
        repository.create(new TransactionDraft(LocalDate.now(clock), null, "", categoryId, amount));
    ledger.addTransaction(saved);
    return saved;
  }

  /**
   * Saves the changes to {@code original} and replaces it in {@code ledger}.
   *
   * @throws IllegalArgumentException with a message for the user if the input is invalid
   * @throws PersistenceException if it could not be saved; the ledger is then unchanged
   */
  public Transaction editTransaction(
      TransactionLedger ledger, Transaction original, TransactionInput input)
      throws PersistenceException, IllegalArgumentException {
    boolean sameAmount =
        input.expense() == original.isExpense()
            && hasMagnitude(input.amountText(), original.amount());
    Amount amount =
        sameAmount ? original.amount() : Amount.parseEntry(input.amountText(), input.expense());
    String account =
        input.account().equals(Objects.toString(original.account(), ""))
            ? original.account()
            : trimAccount(input.account());
    Transaction saved = repository.edit(original.id(), toDraft(input, amount, account));
    ledger.replaceTransaction(saved);
    return saved;
  }

  /**
   * Whether {@code text} is the same number as the magnitude of {@code amount}, so that an
   * unchanged amount is kept as it is, even if it has more decimals than the user may type.
   */
  private static boolean hasMagnitude(String text, Amount amount) {
    try {
      var typed = new BigDecimal(text.strip().replace(',', '.'));
      return typed.compareTo(amount.magnitudeInKronor()) == 0;
    } catch (NumberFormatException ex) {
      return false;
    }
  }

  private TransactionDraft toDraft(TransactionInput input, Amount amount, String account)
      throws IllegalArgumentException {
    if (input.date() == null) {
      throw new IllegalArgumentException("Choose a date.");
    }
    return new TransactionDraft(input.date(), account, input.notes(), input.categoryId(), amount);
  }

  private String trimAccount(String account) {
    if (account == null) {
      return null;
    }
    String trimmed = account.strip();
    return trimmed.isEmpty() ? null : trimmed;
  }

  /** Chooses which transactions {@code page} shows. */
  public void selectDateRange(TransactionsPageModel page, DateRange range) {
    page.setDateRange(range);
  }

  /**
   * Deletes the transaction and removes it from {@code ledger}; returns false and keeps it if the
   * database delete fails.
   */
  public boolean deleteTransaction(TransactionLedger ledger, Transaction transaction) {
    try {
      repository.delete(transaction.id());
      ledger.removeTransaction(transaction);
      return true;
    } catch (PersistenceException ex) {
      logger.error("Could not delete transaction: " + ex.getMessage());
      return false;
    }
  }
}
