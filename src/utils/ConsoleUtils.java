package utils;

import console.CustomerConsole;

public class ConsoleUtils {
  public void start() {
    while (true) {
      System.out.println("\n=== Auto Gallery ===");
      System.out.println("1. Customers");
      System.out.println("0. Exit");

      String choice = InputUtils.safeReadLine("Choose an option: ");
      if (choice == null) {
        System.out.println("\nInput interrupted. Exiting...");
        break;
      }

      switch (choice) {
        case "1" -> new CustomerConsole().start();
        case "0" -> {
          System.out.println("Exiting... Goodbye!");
          return;
        }
        default -> System.out.println("Invalid option! Try again.");
      }
    }
  }
}
