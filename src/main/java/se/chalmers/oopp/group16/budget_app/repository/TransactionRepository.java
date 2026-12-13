package se.chalmers.oopp.group16.budget_app.repository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel.Transaction;

public interface TransactionRepository {
  record TransactionDraft(
      LocalDate date, String account, String notes, Long categoryId, Amount amount) {}

  List<Transaction> findAll() throws SQLException;

  Transaction create(TransactionDraft draft) throws SQLException;

  Transaction edit(long id, TransactionDraft draft) throws SQLException;

  void delete(long id) throws SQLException;
}
