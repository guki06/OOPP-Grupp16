package se.chalmers.oopp.group16.budget_app.repository;

/**
 * Thrown when stored data could not be read or written. Repositories wrap the storage's own errors
 * in this exception, so services and views do not depend on how data is stored (for example on
 * {@code java.sql.PersistenceException}).
 */
public class PersistenceException extends Exception {
  public PersistenceException(String message, Throwable cause) {
    super(message, cause);
  }

  public PersistenceException(String message) {
    super(message);
  }
}
