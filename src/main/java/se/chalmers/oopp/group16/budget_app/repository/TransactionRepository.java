package se.chalmers.oopp.group16.budget_app.repository;

import java.sql.SQLException;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;

public interface TransactionRepository {
  List<Transaction> findAll() throws SQLException;

  void delete(long id) throws SQLException;
}
