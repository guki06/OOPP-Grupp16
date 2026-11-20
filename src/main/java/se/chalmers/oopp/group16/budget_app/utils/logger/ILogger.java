package se.chalmers.oopp.group16.budget_app.utils.logger;

public interface ILogger {
  public void debug(String msg);

  public void info(String msg);

  public void warn(String msg);

  public void error(String msg);
}
