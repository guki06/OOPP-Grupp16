package se.chalmers.oopp.group16.budget_app.utils.logger;

/**
 * Writes log messages. Code depends on this interface so tests can use a logger that writes
 * nothing.
 */
public interface ILogger {
  public void debug(String msg);

  public void info(String msg);

  public void warn(String msg);

  public void error(String msg);
}
