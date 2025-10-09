package console;

import models.SalesMan;
import services.SalesManService;
import utils.InputUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class SalesManConsole {
  private final SalesManService salesManService = new SalesManService();
  private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

  public void start() {
    while (true) {
      System.out.println("\n--- SalesMen Menu ---");
      System.out.println("1. Add SalesMan");
      System.out.println("2. View SalesMen");
      System.out.println("3. Update SalesMan");
      System.out.println("4. Delete SalesMan");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted. Returning to main menu...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addSalesMan();
          case "2" -> viewSalesMen();
          case "3" -> updateSalesMan();
          case "4" -> deleteSalesMan();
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

  private void addSalesMan() {
    String name = InputUtils.safeReadLine("Name: ");
    if (name == null)
      return;

    String phone = InputUtils.safeReadLine("Phone: ");
    if (phone == null)
      return;

    String email = InputUtils.safeReadLine("Email: ");
    if (email == null)
      return;

    Date hireDate = readDate("Hire Date (YYYY-MM-DD, leave blank for today): ");

    salesManService.addSalesMan(new SalesMan(name, phone, email, hireDate));
    System.out.println("SalesMan added successfully!");
  }

  private void viewSalesMen() {
    List<SalesMan> list = salesManService.getAllSalesMen();
    if (list.isEmpty()) {
      System.out.println("No salesmen found.");
    } else {
      list.forEach(System.out::println);
    }
  }

  private void updateSalesMan() {
    String id = InputUtils.safeReadLine("SalesMan ID to update: ");
    if (id == null)
      return;

    String name = InputUtils.safeReadLine("New Name (or enter to skip): ", "");
    String phone = InputUtils.safeReadLine("New Phone (or enter to skip): ", "");
    String email = InputUtils.safeReadLine("New Email (or enter to skip): ", "");
    Date hireDate = readDate("New Hire Date (YYYY-MM-DD, leave blank to skip): ");

    salesManService.updateSalesMan(id,
        name.isBlank() ? null : name,
        phone.isBlank() ? null : phone,
        email.isBlank() ? null : email,
        hireDate);

    System.out.println("SalesMan updated successfully!");
  }

  private void deleteSalesMan() {
    String id = InputUtils.safeReadLine("SalesMan ID to delete: ");
    if (id == null)
      return;

    salesManService.deleteSalesMan(id);
    System.out.println("SalesMan deleted successfully!");
  }

  private Date readDate(String prompt) {
    String input = InputUtils.safeReadLine(prompt, "");
    if (input.isBlank()) {
      return null;
    }
    try {
      return dateFormat.parse(input);
    } catch (ParseException e) {
      System.out.println("Invalid date format. Expected YYYY-MM-DD. Skipping input.");
      return null;
    }
  }
}
