package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentIncome;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

class AddNewIncomeAndExpenses extends VBox {
  HBox addNewIncomeLayout = new HBox(12);
  Label addNewIncomeLabel = new Label("Lägg till ny inkomst:");
  TextField addNewIncomeInput = new TextField();
  Label incomeKrLabel = new Label("kr");

  HBox addNewExpenseLayout = new HBox(12);
  Label addNewExpenseLabel = new Label("Lägg till ny utgift:");
  TextField addNewExpenseInput = new TextField();
  Label expenseKrLabel = new Label("kr");

  public AddNewIncomeAndExpenses(ILogger logger, Model model, Controllers controllers) {
    spacingProperty().set(32);

    addNewIncomeLayout.getChildren().setAll(addNewIncomeLabel, addNewIncomeInput, incomeKrLabel);
    addNewExpenseLayout
        .getChildren()
        .setAll(addNewExpenseLabel, addNewExpenseInput, expenseKrLabel);

    addNewIncomeInput.setOnAction(
        event -> {
          String val = addNewIncomeInput.getCharacters().toString();

          try {
            int num = Integer.parseInt(val);
            logger.debug("new income: " + val);

            controllers.budget().addNewRecentIncome(new RecentIncome("lorem ipsum", num, "12/02"));

            addNewIncomeInput.clear();
          } catch (NumberFormatException ex) {
            logger.error("Invalid input: " + val);
          }
        });

    addNewExpenseInput.setOnAction(
        event -> {
          String val = addNewExpenseInput.getCharacters().toString();

          try {
            int num = Integer.parseInt(val);
            logger.debug("new expense: " + val);

            controllers
                .budget()
                .addNewRecentExpense(new RecentExpense("lorem ipsum", num, "12/02"));

            addNewExpenseInput.clear();
          } catch (NumberFormatException ex) {
            logger.error("Invalid input: " + val);
          }
        });

    getChildren().setAll(addNewIncomeLayout, addNewExpenseLayout);
  }
}
