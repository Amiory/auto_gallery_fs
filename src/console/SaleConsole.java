package console;

import models.Sale;
import services.SaleService;
import utils.InputUtils;

import java.util.Date;
import java.util.List;

public class SaleConsole {
  private final SaleService saleService = new SaleService();

  public void start() {
    while (true) {
      System.out.println("\n--- Sales Menu ---");
      System.out.println("1. Add Sale");
      System.out.println("2. View Sales");
      System.out.println("3. Update Sale");
      System.out.println("4. Delete Sale");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted. Returning to main menu...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addSale();
          case "2" -> viewSales();
          case "3" -> updateSale();
          case "4" -> deleteSale();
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

  private void addSale() {
    String customerId = InputUtils.safeReadLine("Customer ID: ");
    if (customerId == null)
      return;

    String salesManId = InputUtils.safeReadLine("SalesMan ID: ");
    if (salesManId == null)
      return;

    String autoId = InputUtils.safeReadLine("AutoMobile ID: ");
    if (autoId == null)
      return;

    String dateStr = InputUtils.safeReadLine("Date (YYYY-MM-DD, leave blank for today): ", "");
    Date date = dateStr.isBlank() ? new Date() : java.sql.Date.valueOf(dateStr);

    String totalStr = InputUtils.safeReadLine("Total Amount: ");
    if (totalStr == null)
      return;
    double total = Double.parseDouble(totalStr);

    saleService.addSale(new Sale(customerId, salesManId, autoId, date, total));
    System.out.println("Sale added successfully!");
  }

  private void viewSales() {
    List<Sale> list = saleService.getAllSales();
    if (list.isEmpty()) {
      System.out.println("No sales found.");
    } else {
      list.forEach(System.out::println);
    }
  }

  private void updateSale() {
    String id = InputUtils.safeReadLine("Sale ID to update: ");
    if (id == null)
      return;

    String autoId = InputUtils.safeReadLine("New AutoMobile ID (or enter to skip): ", "");
    String customerId = InputUtils.safeReadLine("New Customer ID (or enter to skip): ", "");
    String salesManId = InputUtils.safeReadLine("New SalesMan ID (or enter to skip): ", "");
    String dateStr = InputUtils.safeReadLine("New Date (YYYY-MM-DD, leave blank to skip): ", "");
    String totalStr = InputUtils.safeReadLine("New Total Amount (leave blank to skip): ", "");

    Date date = dateStr.isBlank() ? null : java.sql.Date.valueOf(dateStr);
    Double total = totalStr.isBlank() ? null : Double.parseDouble(totalStr);

    saleService.updateSale(id,
        autoId.isBlank() ? null : autoId,
        customerId.isBlank() ? null : customerId,
        salesManId.isBlank() ? null : salesManId,
        date,
        total);

    System.out.println("Sale updated successfully!");
  }

  private void deleteSale() {
    String id = InputUtils.safeReadLine("Sale ID to delete: ");
    if (id == null)
      return;

    saleService.deleteSale(id);
    System.out.println("Sale deleted successfully!");
  }
}
