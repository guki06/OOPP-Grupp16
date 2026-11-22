package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.view.pages.AbstractPage;

public class HomePage extends AbstractPage {

  GridPane layout = new GridPane(64, 64);
  IncomeExpensesOverview incomeAndExpenses;
  AddNewIncomeAndExpenses addNewIncomeAndExpense;
  RecentExpenses recentExpenses;
  RecentIncomes recentIncomes;

  public HomePage(ILogger logger, Model model, Controllers controllers) {
    super(logger, model, controllers);

    incomeAndExpenses = new IncomeExpensesOverview(model, controllers);
    GridPane.setColumnIndex(incomeAndExpenses, 0);
    GridPane.setRowIndex(incomeAndExpenses, 0);

    addNewIncomeAndExpense = new AddNewIncomeAndExpenses(logger, model, controllers);
    GridPane.setColumnIndex(addNewIncomeAndExpense, 0);
    GridPane.setRowIndex(addNewIncomeAndExpense, 1);

    recentExpenses = new RecentExpenses(logger, model, controllers);
    GridPane.setColumnIndex(recentExpenses, 1);
    GridPane.setRowIndex(recentExpenses, 0);

    recentIncomes = new RecentIncomes(logger, model, controllers);
    GridPane.setColumnIndex(recentIncomes, 2);
    GridPane.setRowIndex(recentIncomes, 0);

    layout.setPadding(new Insets(12));
    layout
        .getChildren()
        .setAll(incomeAndExpenses, addNewIncomeAndExpense, recentExpenses, recentIncomes);

    getChildren().add(layout);
  }
}
