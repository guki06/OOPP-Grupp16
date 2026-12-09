package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.category.Category;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;

public class JdbcCategoryRepository implements CategoryRepository {
  private final DataSource dataSource;

  public JdbcCategoryRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<CategoryEntry> findAll() throws SQLException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows = statement.executeQuery("SELECT id, name FROM categories ORDER BY name_key")) {
      var categories = new ArrayList<CategoryEntry>();
      while (rows.next()) {
        categories.add(new CategoryEntry(rows.getLong("id"), new Category(rows.getString("name"))));
      }
      return categories;
    }
  }
}
