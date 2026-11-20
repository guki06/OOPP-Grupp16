package se.chalmers.oopp.group16.budget_app.utils.logger;

public class StdoutLogger implements ILogger {

  private void print(String kind, String msg) {
    System.out.println("[" + kind + "] " + msg);
  }

  @Override
  public void debug(String msg) {
    print(dim("DEBUG"), msg);
  }

  @Override
  public void info(String msg) {
    print(blue("INFO"), msg);
  }

  @Override
  public void warn(String msg) {
    print(yellow("WARNING"), msg);
  }

  @Override
  public void error(String msg) {
    print(red("ERROR"), msg);
  }

  private static String red(String msg) {
    return "\u001b[31;1m" + msg + "\u001b[0m";
  }

  private static String yellow(String msg) {
    return "\u001b[33;1m" + msg + "\u001b[0m";
  }

  private static String blue(String msg) {
    return "\u001b[34;1m" + msg + "\u001b[0m";
  }

  private static String dim(String msg) {
    return "\u001b[37;1;2m" + msg + "\u001b[0m";
  }
}
