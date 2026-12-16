package se.chalmers.oopp.group16.budget_app.view.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.Objects;
import javafx.fxml.FXMLLoader;

public final class ViewLoader {
  private ViewLoader() {}

  public static <T> T loadComponent(Object component, URL resource) {
    return loadComponent(component, component, resource);
  }

  /**
   * Loads an {@code fx:root} FXML file into {@code root}, with {@code controller} handling its
   * {@code fx:id} fields and events. For components whose root node is not the component itself,
   * such as a dialog's pane.
   */
  public static <T> T loadComponent(Object root, Object controller, URL resource) {
    Objects.requireNonNull(resource, "FXML resource not found");

    var loader = new FXMLLoader(resource);
    loader.setRoot(root);
    loader.setController(controller);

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
