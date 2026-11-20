package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

class RecentExpenses extends VBox {
  private ILogger logger;
  private final Model model;
  private final Controllers controllers;

  Label heading = new Label("Senaste utgifter");
  VBox expenseListLayout = new VBox(6);

  class RecentExpenseItem extends HBox {
    Label descriptionLbl = new Label();
    Label amountLbl = new Label();
    Label dateLbl = new Label();

    public RecentExpenseItem(RecentExpense expense) {
      setSpacing(6);

      descriptionLbl.setText(expense.description());
      amountLbl.setText(Integer.toString(expense.amount()) + " kr");
      dateLbl.setText(expense.date());

      getChildren().setAll(descriptionLbl, amountLbl, dateLbl);
    }
  }

  public RecentExpenses(ILogger logger, Model model, Controllers controllers) {
    this.logger = logger;
    this.model = model;
    this.controllers = controllers;

    model
        .budget()
        .onRecentExpensesChange(
            event -> {
              updateListElements();
            });

    updateListElements();

    getChildren().setAll(heading, expenseListLayout);
  }

  void updateListElements() {
    var recentExpenses = model.budget().getRecentExpenses();
    logger.debug("Recent expenses: " + recentExpenses.toString());

    expenseListLayout.getChildren().clear();

    for (var expense : recentExpenses) {
      expenseListLayout.getChildren().add(new RecentExpenseItem(expense));
    }
  }
}
