package se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentIncome;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

class RecentIncomes extends VBox {
  private ILogger logger;
  private final Model model;
  private final Controllers controllers;

  Label heading = new Label("Senaste intäkter");
  VBox incomeListLayout = new VBox(6);

  class RecentIncomeItem extends HBox {
    Label descriptionLbl = new Label();
    Label amountLbl = new Label();
    Label dateLbl = new Label();

    public RecentIncomeItem(RecentIncome income) {
      setSpacing(6);

      descriptionLbl.setText(income.description());
      amountLbl.setText(Integer.toString(income.amount()) + " kr");
      dateLbl.setText(income.date());

      getChildren().setAll(descriptionLbl, amountLbl, dateLbl);
    }
  }

  public RecentIncomes(ILogger logger, Model model, Controllers controllers) {
    this.logger = logger;
    this.model = model;
    this.controllers = controllers;

    model
        .budget()
        .onRecentIncomesChange(
            event -> {
              updateListElements();
            });

    updateListElements();

    getChildren().setAll(heading, incomeListLayout);
  }

  void updateListElements() {
    var recentIncomes = model.budget().getRecentIncomes();
    logger.debug("Recent incomes: " + recentIncomes.toString());

    incomeListLayout.getChildren().clear();

    for (var income : recentIncomes) {
      incomeListLayout.getChildren().add(new RecentIncomeItem(income));
    }
  }
}
