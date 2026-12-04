package se.chalmers.oopp.group16.budget_app;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class Model {
  private final NavigationModel navModel;
  private final BudgetModel budgetModel;
  private final TransactionsModel transactionsModel;

  public Model(
      NavigationModel navModel, BudgetModel budgetModel, TransactionsModel transactionsModel) {
    this.navModel = navModel;
    this.budgetModel = budgetModel;
    this.transactionsModel = transactionsModel;
  }

  public static Model defaultModel(ILogger logger, List<Transaction> transactions) {
    return new Model(
        NavigationModel.defaultModel(logger),
        BudgetModel.defaultModel(logger),
        new TransactionsModel(transactions));
  }

  public NavigationModel nav() {
    return this.navModel;
  }

  public BudgetModel budget() {
    return this.budgetModel;
  }

  public TransactionsModel transactions() {
    return this.transactionsModel;
  }
}
