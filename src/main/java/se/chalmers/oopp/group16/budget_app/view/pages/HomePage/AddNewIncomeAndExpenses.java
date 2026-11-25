package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import java.time.LocalDate; // NY
import java.time.format.DateTimeFormatter; // NY
import javafx.scene.control.Button; // NY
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
  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM");
  HBox addNewIncomeLayout = new HBox(12);
  Label addNewIncomeLabel = new Label("Lägg till ny inkomst:");
  TextField addNewIncomeAmountInput = new TextField();
  //TextField addNewIncomeInput = new TextField();
  Label incomeKrLabel = new Label("kr");
  TextField addNewIncomeCategoryInput = new TextField(); // Testa
  Button addIncomeButton = new Button("Lägg till"); //Testa

  HBox addNewExpenseLayout = new HBox(12);
  Label addNewExpenseLabel = new Label("Lägg till ny utgift:");
  //TextField addNewExpenseInput = new TextField();
  TextField addNewExpenseAmountInput = new TextField();
  Label expenseKrLabel = new Label("kr");
  TextField addNewExpenseCategoryInput = new TextField(); // Testa
  Button addExpenseButton = new Button("Lägg till"); //Testa



  public AddNewIncomeAndExpenses(ILogger logger, Model model, Controllers controllers) {
    spacingProperty().set(32);

    addNewIncomeAmountInput.setPromptText("Summa"); // NY
    addNewIncomeCategoryInput.setPromptText("Kategori"); // NY
    addNewExpenseAmountInput.setPromptText("Summa"); // NY
    addNewExpenseCategoryInput.setPromptText("Kategori"); // NY

    addNewIncomeLayout.getChildren().setAll(addNewIncomeLabel, addNewIncomeAmountInput, incomeKrLabel,addNewIncomeCategoryInput, // NY
      addIncomeButton);
    addNewExpenseLayout
        .getChildren()
        .setAll(addNewExpenseLabel, addNewExpenseAmountInput, expenseKrLabel,addNewExpenseCategoryInput, // NY
          addExpenseButton);

    /*addNewIncomeInput.setOnAction(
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
      */
    Runnable submitIncome = // NY (ersätter den gamla setOnAction-lambdan)
      () -> {
        String amountText = addNewIncomeAmountInput.getText().trim(); // ÄNDRAD
        String category = addNewIncomeCategoryInput.getText().trim(); // NY

        try {
          int amount = Integer.parseInt(amountText); // ÄNDRAD (num -> amount)

          if (category.isEmpty()) { // NY
            logger.error("Category is empty"); // NY
            return; // NY
          } // NY

          String date = LocalDate.now().format(DATE_FORMAT); // NY
          logger.debug("new income: " + amount + " " + category + " " + date); // ÄNDRAD

          controllers.budget().addNewRecentIncome(new RecentIncome(category, amount, date)); // ÄNDRAD (category och date istället för "lorem ipsum" och "12/02")

          addNewIncomeAmountInput.clear(); // ÄNDRAD (nytt namn)
          addNewIncomeCategoryInput.clear(); // NY
        } catch (NumberFormatException ex) {
          logger.error("Invalid input: " + amountText); // ÄNDRAD (val -> amountText)
        }
      };

    /*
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
    */
    Runnable submitExpense = // NY (ersätter den gamla setOnAction-lambdan)
      () -> {
        String amountText = addNewExpenseAmountInput.getText().trim(); // ÄNDRAD
        String category = addNewExpenseCategoryInput.getText().trim(); // NY

        try {
          int amount = Integer.parseInt(amountText); // ÄNDRAD (num -> amount)

          if (category.isEmpty()) { // NY
            logger.error("Category is empty"); // NY
            return; // NY
          } // NY

          String date = LocalDate.now().format(DATE_FORMAT); // NY
          logger.debug("new expense: " + amount + " " + category + " " + date); // ÄNDRAD

          controllers
            .budget()
            .addNewRecentExpense(new RecentExpense(category, amount, date)); // ÄNDRAD (category och date istället för "lorem ipsum" och "12/02")

          addNewExpenseAmountInput.clear(); // ÄNDRAD (nytt namn)
          addNewExpenseCategoryInput.clear(); // NY
        } catch (NumberFormatException ex) {
          logger.error("Invalid input: " + amountText); // ÄNDRAD (val -> amountText)
        }
      };

    addIncomeButton.setOnAction(event -> submitIncome.run()); // NY
    addNewIncomeAmountInput.setOnAction(event -> submitIncome.run()); // ÄNDRAD (kör nu submitIncome)
    addNewIncomeCategoryInput.setOnAction(event -> submitIncome.run()); // NY

    addExpenseButton.setOnAction(event -> submitExpense.run()); // NY
    addNewExpenseAmountInput.setOnAction(event -> submitExpense.run()); // ÄNDRAD (kör nu submitExpense)
    addNewExpenseCategoryInput.setOnAction(event -> submitExpense.run()); //NY

    getChildren().setAll(addNewIncomeLayout, addNewExpenseLayout);
  }
}
