package se.chalmers.oopp.group16.budget_app;

import java.io.IOException;

import se.chalmers.oopp.group16.budget_app.controller.Controller;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.view.View;

public class Main {
  public static void main(String[] args) throws IOException {
    Model model = new Model();
    View view = new View(model);
    Controller controller = new Controller(model);
    
    System.out.println("Hello World! Press any key to exit.");
    System.in.read(); // Wait for input
  }
}
