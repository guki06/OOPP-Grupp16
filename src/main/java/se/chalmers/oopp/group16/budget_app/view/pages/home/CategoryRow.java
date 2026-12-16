package se.chalmers.oopp.group16.budget_app.view.pages.home;

import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown.CategoryTotal;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/** One category in the home page's most spent list: its spending and share of all spending. */
public class CategoryRow extends VBox {
  private static final String UNCATEGORIZED = "Uncategorized";

  @FXML private Label nameLabel;
  @FXML private Label spentLabel;
  @FXML private ProgressBar shareBar;
  @FXML private Label shareLabel;

  public CategoryRow(CategoryTotal total) {
    ViewLoader.loadComponent(this, getClass().getResource("CategoryRow.fxml"));
    nameLabel.setText(total.category().map(Category::name).orElse(UNCATEGORIZED));
    spentLabel.setText(MoneyFormatter.format(total.spent()) + " kr");
    shareBar.setProgress(total.percentage() / 100);
    shareLabel.setText(String.format(Locale.ROOT, "%.1f%%", total.percentage()).replace('.', ','));
  }
}
