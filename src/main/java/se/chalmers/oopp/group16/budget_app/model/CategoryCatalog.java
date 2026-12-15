package se.chalmers.oopp.group16.budget_app.model;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/** The categories the user can choose from on a page. */
public class CategoryCatalog {
  private final ObservableList<Category> categories = new ObservableList<>();

  private CategoryCatalog() {}

  /** Creates an empty catalog. */
  public static CategoryCatalog empty() {
    return new CategoryCatalog();
  }

  /** Creates a catalog with stored categories. */
  public static CategoryCatalog of(Collection<Category> initialCategories) {
    var catalog = new CategoryCatalog();
    initialCategories.forEach(catalog::add);
    return catalog;
  }

  /** Every category, ordered by name. */
  public List<Category> getCategories() {
    return categories.get().stream().sorted(Comparator.comparing(Category::matchingKey)).toList();
  }

  /** Adds {@code category}; does nothing if the catalog already has it. */
  public void add(Category category) {
    Objects.requireNonNull(category, "category");
    if (!categories.get().contains(category)) {
      categories.add(category);
    }
  }

  /** Calls {@code listener} with all categories, ordered by name, after every change. */
  public Subscription onChange(Consumer<List<Category>> listener) {
    return categories.subscribe(items -> listener.accept(getCategories()));
  }
}
