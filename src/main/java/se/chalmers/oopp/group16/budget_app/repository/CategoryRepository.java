package se.chalmers.oopp.group16.budget_app.repository;

import java.sql.SQLException;
import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Category;

public interface CategoryRepository {
  record CategoryEntry(long id, Category category) {}

  List<CategoryEntry> findAll() throws SQLException;

  /** Returns the stored category that matches {@code category}, creating it if needed. */
  CategoryEntry findOrCreate(Category category) throws SQLException;
}
