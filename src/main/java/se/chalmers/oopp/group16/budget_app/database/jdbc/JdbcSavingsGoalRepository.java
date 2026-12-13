package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;

/** SQLite implementation of {@link SavingsGoalRepository}. */
public class JdbcSavingsGoalRepository implements SavingsGoalRepository {
  private final DataSource dataSource;

  public JdbcSavingsGoalRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<SavingsGoal> findAll() throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows =
            statement.executeQuery(
                "SELECT name, target_milliunits, saved_milliunits FROM savings_goals ORDER BY id")) {
      var goals = new ArrayList<SavingsGoal>();
      while (rows.next()) {
        goals.add(
            new SavingsGoal(
                rows.getString("name"),
                Amount.fromMilliunits(rows.getLong("target_milliunits")),
                Amount.fromMilliunits(rows.getLong("saved_milliunits"))));
      }
      return goals;
    } catch (SQLException ex) {
      throw new PersistenceException("Could not read savings goals", ex);
    }
  }

  @Override
  public void save(SavingsGoal goal) throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement =
            connection.prepareStatement(
                """
                INSERT INTO savings_goals (name, name_key, target_milliunits, saved_milliunits)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(name_key) DO UPDATE SET
                  name = excluded.name,
                  target_milliunits = excluded.target_milliunits,
                  saved_milliunits = excluded.saved_milliunits
                """)) {
      statement.setString(1, goal.name());
      statement.setString(2, nameKey(goal));
      statement.setLong(3, goal.targetAmount().milliunits());
      statement.setLong(4, goal.savedAmount().milliunits());
      statement.executeUpdate();
    } catch (SQLException ex) {
      throw new PersistenceException("Could not save savings goals", ex);
    }
  }

  @Override
  public void delete(SavingsGoal goal) throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement =
            connection.prepareStatement("DELETE FROM savings_goals WHERE name_key = ?")) {
      statement.setString(1, nameKey(goal));
      statement.executeUpdate();
    } catch (SQLException ex) {
      throw new PersistenceException("Could not delete savings goals", ex);
    }
  }

  private static String nameKey(SavingsGoal goal) {
    return goal.name().toLowerCase(Locale.ROOT);
  }
}
