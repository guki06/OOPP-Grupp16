package se.chalmers.oopp.group16.budget_app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CategoryTest {
  @Test
  void differentCapitalizationsResolveToTheSameMapEntry() {
    var spending = Map.of(Category.of("Food"), 100);

    assertEquals(100, spending.get(Category.of("food")));
  }

  @Test
  void trimsSurroundingWhitespaceAndKeepsCapitalization() {
    var category = Category.of(" \tGrOcErIeS\n");

    assertEquals("GrOcErIeS", category.name());
    assertEquals(Category.of("Groceries"), category);
  }

  @Test
  void rejectsMissingOrBlankNames() {
    assertThrows(IllegalArgumentException.class, () -> Category.of(""));
    assertThrows(IllegalArgumentException.class, () -> Category.of(" \t\n "));
    assertThrows(IllegalArgumentException.class, () -> Category.of(null));
  }
}
