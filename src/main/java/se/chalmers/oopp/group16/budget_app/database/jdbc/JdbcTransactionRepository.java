package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.category.Category;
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
            statement.executeQuery(
                """
                SELECT t.id, t.date, t.account, t.notes, t.amount_milliunits, c.name AS category_name
                FROM transactions t
                LEFT JOIN categories c ON c.id = t.category_id
                ORDER BY t.date DESC, t.id DESC
                """)) {
      var transactions = new ArrayList<Transaction>();
      while (rows.next()) {
        String category = rows.getString("category_name");
        transactions.add(
            new Transaction(
                rows.getLong("id"),
                LocalDate.parse(rows.getString("date")),
                rows.getString("account"),
                rows.getString("notes"),
                category == null ? null : new Category(category),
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
