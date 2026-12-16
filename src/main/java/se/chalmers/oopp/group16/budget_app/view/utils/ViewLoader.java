package se.chalmers.oopp.group16.budget_app.view.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;
import javafx.fxml.FXMLLoader;

public final class ViewLoader {
  private ViewLoader() {}

  public static <T> T loadComponent(Object component, URL resource) {
    Objects.requireNonNull(resource, "FXML resource not found");

    var loader = new FXMLLoader(resource);
    loader.setRoot(component);
    loader.setController(component);

    return load(loader);
  }

  private static <T> T load(FXMLLoader loader) {
    try {
      return loader.load();
    } catch (IOException ex) {
      throw new UncheckedIOException(ex);
    }
  }
}
