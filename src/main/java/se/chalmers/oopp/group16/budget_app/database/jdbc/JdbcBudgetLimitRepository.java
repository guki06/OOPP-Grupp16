package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;

/**
 * SQLite implementation of {@link BudgetLimitRepository}. A limit refers to a row in the {@code
 * categories} table, which is created when a limit is set for a new category.
 */
public class JdbcBudgetLimitRepository implements BudgetLimitRepository {
  private final DataSource dataSource;

  public JdbcBudgetLimitRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<BudgetLimit> findAll() throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows =
            statement.executeQuery(
                """
                SELECT c.name, l.limit_milliunits
                FROM budget_limits l
                JOIN categories c ON c.id = l.category_id
                ORDER BY c.name_key
                """)) {
      var limits = new ArrayList<BudgetLimit>();
      while (rows.next()) {
        limits.add(
            new BudgetLimit(
                new Category(rows.getString("name")),
                Amount.fromMilliunits(rows.getLong("limit_milliunits"))));
      }
      return limits;
    } catch (SQLException ex) {
      throw new PersistenceException("Could not read budget limits", ex);
    }
  }

  @Override
  public void save(BudgetLimit limit) throws PersistenceException {
    try (var connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      try (var insertCategory =
              connection.prepareStatement(
                  "INSERT INTO categories (name, name_key) VALUES (?, ?)"
                      + " ON CONFLICT(name_key) DO NOTHING");
          var upsertLimit =
              connection.prepareStatement(
                  """
                  INSERT INTO budget_limits (category_id, limit_milliunits)
                  VALUES ((SELECT id FROM categories WHERE name_key = ?), ?)
                  ON CONFLICT(category_id) DO UPDATE SET limit_milliunits = excluded.limit_milliunits
                  """)) {
        insertCategory.setString(1, limit.category().name());
        insertCategory.setString(2, limit.category().matchingKey());
        insertCategory.executeUpdate();
        upsertLimit.setString(1, limit.category().matchingKey());
        upsertLimit.setLong(2, limit.limit().milliunits());
        upsertLimit.executeUpdate();
        connection.commit();
      } catch (SQLException ex) {
        connection.rollback();
        throw ex;
      }
    } catch (SQLException ex) {
      throw new PersistenceException("Could not save budget limits", ex);
    }
  }

  @Override
  public void delete(Category category) throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement =
            connection.prepareStatement(
                """
                DELETE FROM budget_limits
                WHERE category_id = (SELECT id FROM categories WHERE name_key = ?)
                """)) {
      statement.setString(1, category.matchingKey());
      statement.executeUpdate();
    } catch (SQLException ex) {
      throw new PersistenceException("Could not delete budget limits", ex);
    }
  }
}
