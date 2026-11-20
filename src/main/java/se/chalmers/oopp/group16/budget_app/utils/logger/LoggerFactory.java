package se.chalmers.oopp.group16.budget_app.utils.logger;

public class LoggerFactory {

  public static ILogger createStdoutLogger() {
    return new StdoutLogger();
  }

  public static ILogger createVoidLogger() {
    return new VoidLogger();
  }
}
