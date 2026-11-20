package se.chalmers.oopp.group16.budget_app.utils.logger;

public class StdoutLogger implements ILogger {

  @Override
  public void debug(String msg) {
    System.out.println(gray("[Debug] " + msg));
  }

  @Override
  public void info(String msg) {
    System.out.println(green("[Info] " + msg));
  }

  @Override
  public void warn(String msg) {
    System.out.println(yellow("[Warn] " + msg));
  }

  @Override
  public void error(String msg) {
    System.out.println(red("[Error] " + msg));
  }

  private static String red(String msg) {
    return "\u001b[31m" + msg + "\u001b[0m";
  }

  private static String yellow(String msg) {
    return "\u001b[33m" + msg + "\u001b[0m";
  }

  private static String green(String msg) {
    return "\u001b[32m" + msg + "\u001b[0m";
  }

  private static String gray(String msg) {
    return "\u001b[2;37m" + msg + "\u001b[0m";
  }
}
