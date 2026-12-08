package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.money.Amount;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;

public class JdbcTransactionRepository implements TransactionRepository {
  private final DataSource dataSource;

  public JdbcTransactionRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<Transaction> findAll() throws SQLException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows =
            statement.executeQuery("SELECT * FROM transactions ORDER BY date DESC, id DESC")) {
      var transactions = new ArrayList<Transaction>();
      while (rows.next()) {
        transactions.add(
            new Transaction(
                rows.getLong("id"),
                LocalDate.parse(rows.getString("date")),
                rows.getString("account"),
                rows.getString("notes"),
                rows.getString("category"),
                Amount.fromMilliunits(rows.getLong("amount_milliunits"))));
      }
      return transactions;
    }
  }

  @Override
  public void delete(long id) throws SQLException {
    try (var connection = dataSource.getConnection();
        var statement = connection.prepareStatement("DELETE FROM transactions WHERE id = ?")) {
      statement.setLong(1, id);
      statement.executeUpdate();
    }
  }
}
