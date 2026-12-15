package se.chalmers.oopp.group16.budget_app.service;

import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;

/**
 * Loads category catalogs and creates categories. The database is written first and the catalog is
 * only changed when that succeeds.
 */
public class CategoryService {
  private final CategoryRepository repository;

  public CategoryService(CategoryRepository repository) {
    this.repository = Objects.requireNonNull(repository, "repository");
  }

  /**
   * Loads the stored categories.
   *
   * @throws PersistenceException if the categories could not be read
   */
  public CategoryCatalog loadCatalog() throws PersistenceException {
    return CategoryCatalog.of(repository.findAll().stream().map(CategoryEntry::category).toList());
  }

  /**
   * Returns the stored category named {@code name}, creating it if it does not exist yet, and adds
   * it to {@code catalog}.
   *
   * @throws IllegalArgumentException if the name is blank
   * @throws PersistenceException if the category could not be saved; the catalog is then unchanged
   */
  public Category findOrCreate(CategoryCatalog catalog, String name)
      throws PersistenceException, IllegalArgumentException {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Enter a category.");
    }
    Category category = repository.findOrCreate(Category.of(name)).category();
    catalog.add(category);
    return category;
  }
}
