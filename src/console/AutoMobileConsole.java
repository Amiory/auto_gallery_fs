package console;

import models.AutoMobile;
import services.AutoMobileService;
import utils.InputUtils;

import java.util.List;

public class AutoMobileConsole {
  private final AutoMobileService autoService = new AutoMobileService();

  public void start() {
    while (true) {
      System.out.println("\n--- AutoMobiles Menu ---");
      System.out.println("1. Add AutoMobile");
      System.out.println("2. View AutoMobiles");
      System.out.println("3. Update AutoMobile");
      System.out.println("4. Delete AutoMobile");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) { // Ctrl+C or EOF
        System.out.println("\nInput interrupted. Returning to main menu...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addAutoMobile();
          case "2" -> viewAutoMobiles();
          case "3" -> updateAutoMobile();
          case "4" -> deleteAutoMobile();
          case "0" -> {
            return;
          }
          default -> System.out.println("Invalid option!");
        }
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  private void addAutoMobile() {
    String make = InputUtils.safeReadLine("Make: ");
    if (make == null)
      return;

    String model = InputUtils.safeReadLine("Model: ");
    if (model == null)
      return;

    String yearStr = InputUtils.safeReadLine("Year: ");
    if (yearStr == null)
      return;
    int year = Integer.parseInt(yearStr);

    String priceStr = InputUtils.safeReadLine("Price: ");
    if (priceStr == null)
      return;
    double price = Double.parseDouble(priceStr);

    String status = InputUtils.safeReadLine("Status: ");
    if (status == null)
      return;

    autoService.addAutoMobile(new AutoMobile(make, model, year, price, status));
    System.out.println("AutoMobile added successfully!");
  }

  private void viewAutoMobiles() {
    List<AutoMobile> list = autoService.getAllAutoMobiles();
    if (list.isEmpty()) {
      System.out.println("No automobiles found.");
    } else {
      list.forEach(System.out::println);
    }
  }

  private void updateAutoMobile() {
    String id = InputUtils.safeReadLine("AutoMobile ID to update: ");
    if (id == null)
      return;

    String make = InputUtils.safeReadLine("New Make (or enter to skip): ", "");
    String model = InputUtils.safeReadLine("New Model (or enter to skip): ", "");
    String yearStr = InputUtils.safeReadLine("New Year (or enter to skip): ", "");
    String priceStr = InputUtils.safeReadLine("New Price (or enter to skip): ", "");
    String status = InputUtils.safeReadLine("New Status (or enter to skip): ", "");

    Integer year = yearStr.isBlank() ? null : Integer.parseInt(yearStr);
    Double price = priceStr.isBlank() ? null : Double.parseDouble(priceStr);

    autoService.updateAutoMobile(id,
        make.isBlank() ? null : make,
        model.isBlank() ? null : model,
        year,
        price,
        status.isBlank() ? null : status);

    System.out.println("AutoMobile updated successfully!");
  }

  private void deleteAutoMobile() {
    String id = InputUtils.safeReadLine("AutoMobile ID to delete: ");
    if (id == null)
      return;

    autoService.deleteAutoMobile(id);
    System.out.println("AutoMobile deleted successfully!");
  }
}
