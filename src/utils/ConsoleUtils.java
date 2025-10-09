package utils;

import console.AutoMobileConsole;
import console.CustomerConsole;
import console.SaleConsole;
import console.SalesManConsole;

public class ConsoleUtils {
  public void start() {
    while (true) {
      System.out.println("\n=== Auto Gallery ===");
      System.out.println("1. Customers");
      System.out.println("2. SalesMen");
      System.out.println("3. AutoMobiles");
      System.out.println("4. Sales");
      System.out.println("0. Exit");

      String choice = InputUtils.safeReadLine("Choose an option: ");
      if (choice == null) {
        System.out.println("\nInput interrupted, Exiting...");
        break;
      }

      switch (choice) {
        case "1" -> new CustomerConsole().start();
        case "2" -> new SalesManConsole().start();
        case "3" -> new AutoMobileConsole().start();
        case "4" -> new SaleConsole().start();
        case "0" -> {
          System.out.println("Exiting... Goodbye!");
          return;
        }
        default -> System.out.println("Invalid option! Try again.");
      }
    }
  }
}
