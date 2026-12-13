package se.chalmers.oopp.group16.budget_app.database.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;

/** SQLite implementation of {@link CategoryRepository}. */
public class JdbcCategoryRepository implements CategoryRepository {
  private final DataSource dataSource;

  public JdbcCategoryRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<CategoryEntry> findAll() throws PersistenceException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows = statement.executeQuery("SELECT id, name FROM categories ORDER BY name_key")) {
      var categories = new ArrayList<CategoryEntry>();
      while (rows.next()) {
        categories.add(new CategoryEntry(rows.getLong("id"), new Category(rows.getString("name"))));
      }
      return categories;
    } catch (SQLException ex) {
      throw new PersistenceException("Could not read categories", ex);
    }
  }

  @Override
  public CategoryEntry findOrCreate(Category category) throws PersistenceException {
    try (var connection = dataSource.getConnection()) {
      try (var insert =
          connection.prepareStatement(
              "INSERT INTO categories (name, name_key) VALUES (?, ?)"
                  + " ON CONFLICT(name_key) DO NOTHING")) {
        insert.setString(1, category.name());
        insert.setString(2, category.matchingKey());
        insert.executeUpdate();
      }
      try (var select =
          connection.prepareStatement("SELECT id, name FROM categories WHERE name_key = ?")) {
        select.setString(1, category.matchingKey());
        try (var rows = select.executeQuery()) {
          if (!rows.next()) {
            throw new SQLException("Could not read the saved category");
          }
          return new CategoryEntry(rows.getLong("id"), new Category(rows.getString("name")));
        }
      }
    } catch (SQLException ex) {
      throw new PersistenceException("Could not save categories", ex);
    }
  }
}
