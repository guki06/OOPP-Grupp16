package se.chalmers.oopp.group16.budget_app.money;

/** An exact SEK amount in signed milliunits (1,000 milliunits = 1 krona). */
public record Amount(long milliunits) {
  public static Amount fromMilliunits(long milliunits) {
    return new Amount(milliunits);
  }
}
