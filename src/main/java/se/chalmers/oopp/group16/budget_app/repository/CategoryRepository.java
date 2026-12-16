package se.chalmers.oopp.group16.budget_app.repository;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.utils.PersistenceException;

/** Stores the categories that transactions and budget limits refer to. */
public interface CategoryRepository {
  /** A stored category and its database id. */
  record CategoryEntry(long id, Category category) {}

  /** Returns every category, ordered by name. */
  List<CategoryEntry> findAll() throws PersistenceException;

  /** Returns the stored category that matches {@code category}, creating it if needed. */
  CategoryEntry findOrCreate(Category category) throws PersistenceException;
}
