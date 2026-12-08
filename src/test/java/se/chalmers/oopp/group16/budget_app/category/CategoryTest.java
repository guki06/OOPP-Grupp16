package se.chalmers.oopp.group16.budget_app.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CategoryTest {
  @Test
  void differentCapitalizationsResolveToTheSameMapEntry() {
    var spending = Map.of(new Category("Food"), 100);

    assertEquals(100, spending.get(new Category("food")));
  }

  @Test
  void trimsSurroundingWhitespaceAndKeepsCapitalization() {
    var category = new Category(" \tGrOcErIeS\n");

    assertEquals("GrOcErIeS", category.name());
    assertEquals(new Category("Groceries"), category);
  }

  @Test
  void rejectsMissingOrBlankNames() {
    assertThrows(IllegalArgumentException.class, () -> new Category(""));
    assertThrows(IllegalArgumentException.class, () -> new Category(" \t\n "));
    assertThrows(IllegalArgumentException.class, () -> new Category(null));
  }
}
