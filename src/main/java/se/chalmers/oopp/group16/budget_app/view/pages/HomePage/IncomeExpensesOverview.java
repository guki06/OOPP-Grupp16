package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;

class IncomeExpensesOverview extends VBox {
  private Label totalIncomeLbl = new Label();

  private Label totalExpensesLbl = new Label();

  public IncomeExpensesOverview(Model model, Controllers controllers) {
    totalIncomeLbl.setText("Total inkomst: " + model.budget().getTotalIncome() + " kr");
    totalExpensesLbl.setText("Totala utgifter: " + model.budget().getTotalExpenses() + " kr");

    getChildren().setAll(totalIncomeLbl, totalExpensesLbl);
  }
}
