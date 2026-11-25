package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;

class IncomeExpensesOverview extends VBox {
  private Label totalIncomeLbl = new Label();
  private Label totalExpensesLbl = new Label();

  public IncomeExpensesOverview(Model model, Controllers controllers) {
    updateIncome(model);
    updateExpenses(model);

    model.budget().onRecentIncomesChange(incomes -> updateIncome(model)); // NY
    model.budget().onRecentExpensesChange(expenses -> updateExpenses(model)); // NY

    //totalIncomeLbl.setText("Total inkomst: " + model.budget().getTotalIncome() + " kr");
    //totalExpensesLbl.setText("Totala utgifter: " + model.budget().getTotalExpenses() + " kr");

    getChildren().setAll(totalIncomeLbl, totalExpensesLbl);
  }
  private void updateIncome(Model model) { // NY
    totalIncomeLbl.setText("Total inkomst: " + model.budget().getTotalIncome() + " kr"); // NY
  } // NY
  private void updateExpenses(Model model) { // NY
    totalExpensesLbl.setText("Totala utgifter: " + model.budget().getTotalExpenses() + " kr"); // NY
  } // NY
}
