package se.chalmers.oopp.group16.budget_app.model;

import java.util.Locale;

/** A trimmed display name with case-insensitive equality. */
public final class Category {
  private final String name;
  private final String matchingKey;

  private Category(String name) {
    this.name = name;
    this.matchingKey = name.toLowerCase(Locale.ROOT);
  }

  /**
   * Creates a category; surrounding whitespace is removed from the name.
   *
   * @throws IllegalArgumentException if the name is blank
   */
  public static Category of(String name) throws IllegalArgumentException {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Category name must not be blank");
    }
    return new Category(name.strip());
  }

  public String name() {
    return name;
  }

  /**
   * The lower-case name used to compare and store categories, so that "Food" and "food" are the
   * same category.
   */
  public String matchingKey() {
    return matchingKey;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Category category && matchingKey.equals(category.matchingKey);
  }

  @Override
  public int hashCode() {
    return matchingKey.hashCode();
  }

  @Override
  public String toString() {
    return name;
  }
}
