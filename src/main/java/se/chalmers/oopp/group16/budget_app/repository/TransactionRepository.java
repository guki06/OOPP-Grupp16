package se.chalmers.oopp.group16.budget_app.repository;

import java.time.LocalDate;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.PersistenceException;

/**
 * Stores transactions. The services depend on this interface, not on SQLite, so the domain and the
 * services can be tested without a database.
 */
public interface TransactionRepository {
  /** The data of a transaction that has no id yet, or the new data for an edit. */
  record TransactionDraft(
      LocalDate date, String account, String notes, Long categoryId, Amount amount) {}

  /** Returns every transaction with its category. */
  List<Transaction> findAll() throws PersistenceException;

  /** Stores a new transaction and returns it with its generated id. */
  Transaction create(TransactionDraft draft) throws PersistenceException;

  /** Replaces the data of the transaction with {@code id} and returns the result. */
  Transaction edit(long id, TransactionDraft draft) throws PersistenceException;

  /** Removes the transaction with {@code id}. */
  void delete(long id) throws PersistenceException;
}
