package se.chalmers.oopp.group16.budget_app.view.components;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;

public class RecentExpenseItem extends HBox {

  @FXML Label descriptionLabel;
  @FXML Label amountLabel;
  @FXML Label dateLabel;

  public RecentExpenseItem(RecentExpense expense) {
    ViewLoader.loadComponent(this, getClass().getResource("RecentExpenseItem.fxml"));
    setExpense(expense);
  }

  public void setExpense(RecentExpense expense) {
    descriptionLabel.setText(expense.description());
    amountLabel.setText(expense.amount() + " kr");
    dateLabel.setText(expense.date());
  }
}
