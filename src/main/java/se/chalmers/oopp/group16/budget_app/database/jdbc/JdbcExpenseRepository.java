package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.repository.ExpenseRepository;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class JdbcExpenseRepository implements ExpenseRepository {

  private final DataSource dataSource;
  private final ILogger logger;

  public JdbcExpenseRepository(DataSource dataSource, ILogger logger) {
    this.dataSource = dataSource;
    this.logger = logger;
  }

  @Override
  public List<RecentExpense> findAll() {
    // RecentExpense(String description, int amount, String date, String category) {}
    String sql =
        """
      SELECT description, amount, date, category
      FROM expenses;
      """;

    try (var connection = dataSource.getConnection();
        var statement = connection.prepareStatement(sql)) {
      try (var result = statement.executeQuery()) {
        List<RecentExpense> items = new ArrayList<>();

        while (result.next()) {
          items.add(mapRow(result));
        }

        return items;
      }
    } catch (SQLException ex) {
      logger.error(ex.getMessage());
      return List.of();
    }
  }

  private static RecentExpense mapRow(ResultSet result) throws SQLException {
    return new RecentExpense(
        result.getString("description"),
        result.getInt("amount"),
        result.getString("date"),
        result.getString("category"));
  }

  @Override
  public void save(RecentExpense expense) {}
}
