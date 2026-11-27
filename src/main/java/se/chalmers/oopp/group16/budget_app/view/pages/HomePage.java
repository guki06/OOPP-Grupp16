package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class HomePage extends GridPane {

  ILogger logger;
  Model model;
  Services services;

  @FXML Label totalIncome;
  @FXML Label totalExpenses;
  @FXML Label totalIncomeValue;
  @FXML Label totalExpensesValue;
  @FXML TextField incomeTextField;
  @FXML TextField expenseTextField;
  @FXML TextField incomeCategoryField;
  @FXML TextField expenseCategoryField;
  @FXML ListView<BudgetModel.RecentExpense> recentExpensesList;
  @FXML ListView<BudgetModel.RecentIncome> recentIncomesList;

  public HomePage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("HomePage.fxml"));
  }

  @FXML
  private void initialize() {

    recentExpensesList.setCellFactory(
        view ->
            new ListCell<>() {
              @Override
              protected void updateItem(BudgetModel.RecentExpense expense, boolean empty) {
                super.updateItem(expense, empty);

                if (empty || expense == null) {
                  setText(null);
                  setGraphic(null);
                } else {
                  setText(
                            expense.category()
                          + " - "
                          + expense.amount()
                          + " kr - "
                          + expense.date());
                }
              }
            });

    recentIncomesList.setCellFactory(
        view ->
            new ListCell<>() {
              @Override
              protected void updateItem(BudgetModel.RecentIncome income, boolean empty) {
                super.updateItem(income, empty);

                if (empty || income == null) {
                  setText(null);
                  setGraphic(null);
                } else {
                  setText(income.category() + " - " + income.amount() + " kr - " + income.date());
                }
              }
            });

    model
        .budget()
        .onRecentExpensesChange(
            expenses -> {
              recentExpensesList.getItems().setAll(expenses);
            });
    model
        .budget()
        .onRecentIncomesChange(
            incomes -> {
              recentIncomesList.getItems().setAll(incomes);
            });

    totalIncomeValue.setText(String.valueOf(model.budget().getTotalIncome()));
    totalExpensesValue.setText(String.valueOf(model.budget().getTotalExpenses()));

    model
        .budget()
        .onTotalIncomeChange(
            total -> {
              totalIncomeValue.setText(String.valueOf(total));
            });
    model
        .budget()
        .onTotalExpensesChange(
            total -> {
              totalExpensesValue.setText(String.valueOf(total));
            });

    recentExpensesList.getItems().setAll(model.budget().getRecentExpenses());
    recentIncomesList.getItems().setAll(model.budget().getRecentIncomes());

  }

  @FXML
  private void handleIncomeSubmit() {
    String text = incomeTextField.getText();
    String category = incomeCategoryField.getText();
    try {
      int amount = Integer.parseInt(text);
      services
          .budget()
          .addNewRecentIncome(
              new BudgetModel.RecentIncome("test", amount, LocalDate.now().toString(), category));
      incomeTextField.clear();
      incomeCategoryField.clear();
    } catch (NumberFormatException ex) {
      logger.error("Invalid income value: " + text);
    }
  }

  @FXML
  private void handleExpenseSubmit() {
    String text = expenseTextField.getText();
    String category = expenseCategoryField.getText();
    try {
      int amount = Integer.parseInt(text);
      services
          .budget()
          .addNewRecentExpense(
              new BudgetModel.RecentExpense("test", amount, LocalDate.now().toString(), category));
      expenseTextField.clear();
      expenseCategoryField.clear();
    } catch (NumberFormatException ex) {
      logger.error("Invalid expense value: " + text);
    }
  }
}
