package se.chalmers.oopp.group16.budget_app.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.statistics.FinancialReport;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;

/** Loads the statistics page's model. The statistics page only reads, so nothing is saved here. */
public class StatisticsService {
  private final TransactionRepository transactions;
  private final Clock clock;

  public StatisticsService(TransactionRepository transactions, Clock clock) {
    this.transactions = Objects.requireNonNull(transactions, "transactions");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /**
   * Loads every stored transaction into a report relative to today.
   *
   * @throws PersistenceException if the transactions could not be read
   */
  public FinancialReport loadReport() throws PersistenceException {
    return new FinancialReport(transactions.findAll(), LocalDate.now(clock));
  }
}
