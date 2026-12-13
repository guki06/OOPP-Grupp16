package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;

/** SQLite implementation of {@link TransactionRepository}. */
public class JdbcTransactionRepository implements TransactionRepository {
  private static final String SELECT_TRANSACTIONS =
      """
      SELECT t.id, t.date, t.account, t.notes, t.amount_milliunits, c.name AS category_name
      FROM transactions t
      LEFT JOIN categories c ON c.id = t.category_id
      """;
  private final DataSource dataSource;

  public JdbcTransactionRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<Transaction> findAll() throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows =
            statement.executeQuery(SELECT_TRANSACTIONS + "ORDER BY t.date DESC, t.id DESC")) {
      var transactions = new ArrayList<Transaction>();
      while (rows.next()) {
        transactions.add(readTransaction(rows));
      }
      return transactions;
    } catch (SQLException ex) {
      throw new PersistenceException("Could not read transactions", ex);
    }
  }

  @Override
  public Transaction create(TransactionDraft draft) throws PersistenceException {
    try {
      return save(
          """
          INSERT INTO transactions (date, account, notes, category_id, amount_milliunits)
          VALUES (?, ?, ?, ?, ?)
          RETURNING id
          """,
          draft,
          null);
    } catch (SQLException ex) {
      throw new PersistenceException("Could not create transactions", ex);
    }
  }

  @Override
  public Transaction edit(long id, TransactionDraft draft) throws PersistenceException {
    try {
      return save(
          """
          UPDATE transactions SET date = ?, account = ?, notes = ?, category_id = ?,
                                  amount_milliunits = ?
          WHERE id = ?
          RETURNING id
          """,
          draft,
          id);
    } catch (SQLException ex) {
      throw new PersistenceException("Could not edit transactions", ex);
    }
  }

  private Transaction save(String sql, TransactionDraft draft, Long id) throws SQLException {
    try (var connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      try (var statement = connection.prepareStatement(sql)) {
        statement.setString(1, draft.date().toString());
        statement.setString(2, draft.account());
        statement.setString(3, draft.notes());
        statement.setObject(4, draft.categoryId());
        statement.setLong(5, draft.amount().milliunits());
        if (id != null) {
          statement.setLong(6, id);
        }
        long savedId;
        try (var rows = statement.executeQuery()) {
          if (!rows.next()) {
            throw new SQLException("No transaction was saved");
          }
          savedId = rows.getLong("id");
        }
        Transaction saved = findById(connection, savedId);
        connection.commit();
        return saved;
      } catch (SQLException ex) {
        try {
          connection.rollback();
        } catch (SQLException rollbackError) {
          ex.addSuppressed(rollbackError);
        }
        throw ex;
      }
    }
  }

  private Transaction findById(Connection connection, long id) throws SQLException {
    try (var statement = connection.prepareStatement(SELECT_TRANSACTIONS + "WHERE t.id = ?")) {
      statement.setLong(1, id);
      try (var rows = statement.executeQuery()) {
        if (!rows.next()) {
          throw new SQLException("Could not read the saved transaction");
        }
        return readTransaction(rows);
      }
    }
  }

  private Transaction readTransaction(ResultSet rows) throws SQLException {
    String category = rows.getString("category_name");
    return new Transaction(
        rows.getLong("id"),
        LocalDate.parse(rows.getString("date")),
        rows.getString("account"),
        rows.getString("notes"),
        category == null ? null : new Category(category),
        Amount.fromMilliunits(rows.getLong("amount_milliunits")));
  }

  @Override
  public void delete(long id) throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement = connection.prepareStatement("DELETE FROM transactions WHERE id = ?")) {
      statement.setLong(1, id);
      statement.executeUpdate();
    } catch (SQLException ex) {
      throw new PersistenceException("Could not delete transactions", ex);
    }
  }
}
