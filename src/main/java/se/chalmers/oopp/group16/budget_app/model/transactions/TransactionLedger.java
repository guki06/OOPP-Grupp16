package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * A transaction history that observers can follow. Each page model holds a ledger loaded from the
 * database, and its service keeps the ledger in step with what it saves.
 */
public class TransactionLedger {
  /** Orders by date, newest first; transactions on the same date by id, highest first. */
  public static final Comparator<Transaction> NEWEST_FIRST =
      Comparator.comparing(Transaction::date).thenComparingLong(Transaction::id).reversed();

  private final ObservableList<Transaction> transactions = new ObservableList<>();

  private TransactionLedger() {}

  /** Creates a ledger without transactions. */
  public static TransactionLedger empty() {
    return new TransactionLedger();
  }

  /**
   * Creates a ledger with stored transactions.
   *
   * @throws IllegalArgumentException if two transactions have the same id
   */
  public static TransactionLedger of(Collection<Transaction> initialTransactions)
      throws IllegalArgumentException {
    var ledger = new TransactionLedger();
    initialTransactions.forEach(ledger::addTransaction);
    return ledger;
  }

  /** Every transaction, newest first. */
  public List<Transaction> getTransactions() {
    return transactions.get().stream().sorted(NEWEST_FIRST).toList();
  }

  /** The transactions within {@code range}, newest first. */
  public List<Transaction> getTransactions(DateRange range, LocalDate today) {
    return getTransactions().stream()
        .filter(transaction -> range.includes(transaction.date(), today))
        .toList();
  }

  /** The transactions in {@code category}, newest first; {@code null} means uncategorized. */
  public List<Transaction> getTransactions(Category category) {
    return getTransactions().stream()
        .filter(transaction -> transaction.hasCategory(category))
        .toList();
  }

  /**
   * At most {@code limit} transactions, newest first.
   *
   * @throws IllegalArgumentException if {@code limit} is negative
   */
  public List<Transaction> getRecentTransactions(int limit) throws IllegalArgumentException {
    if (limit < 0) {
      throw new IllegalArgumentException("limit must not be negative");
    }
    return getTransactions().stream().limit(limit).toList();
  }

  /** At most {@code limit} incomes, newest first. */
  public List<Transaction> getRecentIncomes(int limit) {
    return getTransactions().stream().filter(Transaction::isIncome).limit(limit).toList();
  }

  /** At most {@code limit} expenses, newest first. */
  public List<Transaction> getRecentExpenses(int limit) {
    return getTransactions().stream().filter(Transaction::isExpense).limit(limit).toList();
  }

  /** All incomes minus all expenses. */
  public Amount getBalance() {
    return transactions.get().stream().map(Transaction::amount).reduce(Amount.ZERO, Amount::add);
  }

  /** The transaction with {@code id}, if there is one. */
  public Optional<Transaction> findById(long id) {
    return transactions.get().stream().filter(transaction -> transaction.id() == id).findFirst();
  }

  public boolean isEmpty() {
    return transactions.get().isEmpty();
  }

  /**
   * @throws IllegalArgumentException if a transaction with the same id is already in the ledger
   */
  public void addTransaction(Transaction transaction) throws IllegalArgumentException {
    Objects.requireNonNull(transaction, "transaction");
    if (findById(transaction.id()).isPresent()) {
      throw new IllegalArgumentException("Duplicate transaction id " + transaction.id());
    }
    transactions.add(transaction);
  }

  /** Removes the transaction with the same id; does nothing if there is none. */
  public void removeTransaction(Transaction transaction) {
    findById(transaction.id()).ifPresent(transactions::remove);
  }

  /**
   * Replaces the transaction that has the same id.
   *
   * @throws IllegalArgumentException if no transaction has that id
   */
  public void replaceTransaction(Transaction transaction) throws IllegalArgumentException {
    var items = transactions.get();
    for (int index = 0; index < items.size(); index++) {
      if (items.get(index).id() == transaction.id()) {
        transactions.set(index, transaction);
        return;
      }
    }
    throw new IllegalArgumentException("No transaction with id " + transaction.id());
  }

  /** Calls {@code listener} with all transactions, newest first, after every change. */
  public Subscription onChange(Consumer<List<Transaction>> listener) {
    return transactions.subscribe(items -> listener.accept(getTransactions()));
  }
}
