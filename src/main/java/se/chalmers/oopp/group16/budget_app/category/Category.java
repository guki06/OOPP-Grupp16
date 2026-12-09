package se.chalmers.oopp.group16.budget_app.category;

import java.util.Locale;

/** A trimmed display name with case-insensitive equality. */
public final class Category {
  private final String name;
  private final String matchingKey;

  public Category(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Category name must not be blank");
    }
    this.name = name.strip();
    this.matchingKey = this.name.toLowerCase(Locale.ROOT);
  }

  public String name() {
    return name;
  }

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
