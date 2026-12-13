package se.chalmers.oopp.group16.budget_app.model;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsModel;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class Model {
  private final NavigationModel navModel;
  private final BudgetModel budgetModel;
  private final SavingsModel savingsModel;
  private final TransactionsModel transactionsModel;

  public Model(
      NavigationModel navModel,
      BudgetModel budgetModel,
      SavingsModel savingsModel,
      TransactionsModel transactionsModel) {
    this.navModel = navModel;
    this.budgetModel = budgetModel;
    this.savingsModel = savingsModel;
    this.transactionsModel = transactionsModel;
  }

  public static Model defaultModel(ILogger logger, List<Transaction> transactions) {
    return new Model(
        NavigationModel.defaultModel(logger),
        BudgetModel.defaultModel(logger),
        new SavingsModel(),
        new TransactionsModel(transactions));
  }

  public NavigationModel nav() {
    return this.navModel;
  }

  public BudgetModel budget() {
    return this.budgetModel;
  }

  public SavingsModel savings() {
    return this.savingsModel;
  }

  public TransactionsModel transactions() {
    return this.transactionsModel;
  }
}
