package console;

import models.*;
import services.*;
import utils.InputUtils;
import utils.SelectUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SaleConsole {
  private final SaleService saleService = new SaleService();
  private final CustomerService customerService = new CustomerService();
  private final SalesManService salesmanService = new SalesManService();
  private final AutoMobileService automobileService = new AutoMobileService();

  private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

  public void start() {
    while (true) {
      System.out.println("\n--- Sales Menu ---");
      System.out.println("1. Record New Sale");
      System.out.println("2. View All Sales");
      System.out.println("3. Find Sale by ID");
      System.out.println("4. View Sales by Customer");
      System.out.println("5. View Sales by Salesman");
      System.out.println("6. View Sales by Automobile");
      System.out.println("7. View Sales by Date Range");
      System.out.println("8. View Sales by Price Range");
      System.out.println("9. View Monthly Sales Report");
      System.out.println("10. Update Sale");
      System.out.println("11. Delete Sale");
      System.out.println("12. Sales Statistics & Reports");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted, Exiting...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> recordSale();
          case "2" -> viewAllSales();
          case "3" -> findSaleById();
          case "4" -> viewSalesByCustomer();
          case "5" -> viewSalesBySalesman();
          case "6" -> viewSalesByAutomobile();
          case "7" -> viewSalesByDateRange();
          case "8" -> viewSalesByPriceRange();
          case "9" -> viewMonthlyReport();
          case "10" -> updateSale();
          case "11" -> deleteSale();
          case "12" -> showStatistics();
          case "0" -> {
            saleService.close(); // Clean up resources
            return;
          }
          default -> System.out.println("Invalid option!");
        }
      } catch (IllegalStateException e) {
        System.out.println("Operation failed: " + e.getMessage());
        System.out.println("Please create the required records first.");
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  private void recordSale() {
    System.out.println("\n--- Record New Sale ---");

    // Validate that required entities exist
    validateRequiredEntities();

    // Generate ID
    String id = UUID.randomUUID().toString();

    // Check if sale already exists
    if (saleService.saleExists(id)) {
      System.out.println("Error: Sale with ID '" + id + "' already exists!");
      return;
    }

    // Select automobile from available automobiles
    System.out.println("\n=== Select Automobile ===");
    List<AutoMobile> availableAutos = automobileService.getAvailableAutomobiles();
    SelectUtils.validateRequiredList(availableAutos, "available automobile");
    AutoMobile selectedAuto = SelectUtils.selectRequiredFromList(
        availableAutos,
        "automobile",
        auto -> String.format("%s - %d %s %s ($%,.2f)",
            auto.getId(), auto.getYear(), auto.getMake(), auto.getModel(), auto.getPrice()));

    // Select customer
    System.out.println("\n=== Select Customer ===");
    List<Customer> customers = customerService.getAllCustomers();
    Customer selectedCustomer = SelectUtils.selectRequiredFromList(
        customers,
        "customer",
        customer -> String.format("%s - %s (%s)", customer.getId(), customer.getName(), customer.getEmail()));

    // Select salesman
    System.out.println("\n=== Select Salesman ===");
    List<SalesMan> salesmen = salesmanService.getAllSalesMen();
    SalesMan selectedSalesman = SelectUtils.selectRequiredFromList(
        salesmen,
        "salesman",
        salesman -> String.format("%s - %s (%.1f%%)", salesman.getId(), salesman.getName(), salesman.getCommission()));

    // Get sale date
    Date saleDate = new Date(); // default to current date
    String dateInput = InputUtils.safeReadLine("Sale Date (YYYY-MM-DD, leave blank for today): ", "");
    if (dateInput != null && !dateInput.trim().isEmpty()) {
      try {
        saleDate = dateFormat.parse(dateInput);
      } catch (Exception e) {
        System.out.println("Invalid date format. Using today's date.");
      }
    }

    // Get sale price with validation (pre-filled with automobile price)
    double salePrice = selectedAuto.getPrice();
    while (true) {
      String priceStr = InputUtils.safeReadLine("Sale Price [$" + salePrice + "]: ", String.valueOf(salePrice));
      if (priceStr == null)
        return;

      try {
        salePrice = Double.parseDouble(priceStr);
        if (salePrice <= 0) {
          System.out.println("Sale price must be positive. Please enter a valid amount.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid price. Please enter a valid number.");
      }
    }

    // Get commission rate with validation (pre-filled with salesman's commission)
    double commission = selectedSalesman.getCommission();
    while (true) {
      String commissionStr = InputUtils.safeReadLine("Commission Rate [" + commission + "%]: ",
          String.valueOf(commission));
      if (commissionStr == null)
        return;

      try {
        commission = Double.parseDouble(commissionStr);
        if (commission < 0 || commission > 100) {
          System.out.println("Commission rate must be between 0 and 100. Please enter a valid percentage.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid commission rate. Please enter a valid number.");
      }
    }

    try {
      Sale sale = new Sale(id, selectedAuto.getId(), selectedCustomer.getId(),
          selectedSalesman.getId(), saleDate, salePrice, commission);
      saleService.addSale(sale);

      // Mark the automobile as sold
      automobileService.markAsSold(selectedAuto.getId());

      System.out.println("Sale recorded successfully!");
      System.out.printf("Commission amount: $%,.2f\n", sale.getCommissionAmount());
      System.out.println("Automobile " + selectedAuto.getId() + " has been marked as sold.");
    } catch (Exception e) {
      System.out.println("Error recording sale: " + e.getMessage());
    }
  }

  private void viewSalesByCustomer() {
    System.out.println("\n--- Sales by Customer ---");

    List<Customer> customers = customerService.getAllCustomers();
    if (customers.isEmpty()) {
      System.out.println("No customers available.");
      return;
    }

    Customer selectedCustomer = SelectUtils.selectOptionalFromList(
        customers,
        "customer",
        customer -> String.format("%s - %s (%s)", customer.getId(), customer.getName(), customer.getEmail()));

    if (selectedCustomer == null)
      return;

    try {
      List<Sale> sales = saleService.findByCustomerId(selectedCustomer.getId());
      if (sales.isEmpty()) {
        System.out.println("No sales found for customer: " + selectedCustomer.getName());
      } else {
        System.out.println("Found " + sales.size() + " sale(s) for customer:");
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving customer sales: " + e.getMessage());
    }
  }

  private void viewSalesBySalesman() {
    System.out.println("\n--- Sales by Salesman ---");

    List<SalesMan> salesmen = salesmanService.getAllSalesMen();
    if (salesmen.isEmpty()) {
      System.out.println("No salesmen available.");
      return;
    }

    SalesMan selectedSalesman = SelectUtils.selectOptionalFromList(
        salesmen,
        "salesman",
        salesman -> String.format("%s - %s (%.1f%%)", salesman.getId(), salesman.getName(), salesman.getCommission()));

    if (selectedSalesman == null)
      return;

    try {
      List<Sale> sales = saleService.findBySalesmanId(selectedSalesman.getId());
      if (sales.isEmpty()) {
        System.out.println("No sales found for salesman: " + selectedSalesman.getName());
      } else {
        System.out.println("Found " + sales.size() + " sale(s) for salesman:");
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving salesman sales: " + e.getMessage());
    }
  }

  private void viewSalesByAutomobile() {
    System.out.println("\n--- Sales by Automobile ---");

    List<AutoMobile> automobiles = automobileService.getAllAutomobiles();
    if (automobiles.isEmpty()) {
      System.out.println("No automobiles available.");
      return;
    }

    AutoMobile selectedAuto = SelectUtils.selectOptionalFromList(
        automobiles,
        "automobile",
        auto -> String.format("%s - %d %s %s", auto.getId(), auto.getYear(), auto.getMake(), auto.getModel()));

    if (selectedAuto == null)
      return;

    try {
      List<Sale> sales = saleService.findByAutomobileId(selectedAuto.getId());
      if (sales.isEmpty()) {
        System.out.println("No sales found for automobile: " + selectedAuto.getMake() + " " + selectedAuto.getModel());
      } else {
        System.out.println("Found " + sales.size() + " sale(s) for automobile:");
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving automobile sales: " + e.getMessage());
    }
  }

  // Other methods remain the same as before...
  private void viewAllSales() {
    System.out.println("\n--- All Sales ---");
    try {
      List<Sale> sales = saleService.getAllSales();
      if (sales.isEmpty()) {
        System.out.println("No sales found.");
      } else {
        System.out.println("Total sales: " + sales.size());
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving sales: " + e.getMessage());
    }
  }

  private void findSaleById() {
    System.out.println("\n--- Find Sale by ID ---");
    String id = InputUtils.safeReadLine("Enter Sale ID: ");
    if (id == null)
      return;

    try {
      Sale sale = saleService.getSaleById(id);
      if (sale != null) {
        System.out.println("Sale found:");
        System.out.println(sale);
      } else {
        System.out.println("Sale with ID '" + id + "' not found.");
      }
    } catch (Exception e) {
      System.out.println("Error finding sale: " + e.getMessage());
    }
  }

  private void viewSalesByDateRange() {
    System.out.println("\n--- Sales by Date Range ---");

    // Get start date
    Date startDate = null;
    while (startDate == null) {
      String startInput = InputUtils.safeReadLine("Start Date (YYYY-MM-DD): ");
      if (startInput == null)
        return;

      try {
        startDate = dateFormat.parse(startInput);
      } catch (Exception e) {
        System.out.println("Invalid date format. Please use YYYY-MM-DD.");
      }
    }

    // Get end date
    Date endDate = null;
    while (endDate == null) {
      String endInput = InputUtils.safeReadLine("End Date (YYYY-MM-DD): ");
      if (endInput == null)
        return;

      try {
        endDate = dateFormat.parse(endInput);
        // Set end date to end of day
        Calendar cal = Calendar.getInstance();
        cal.setTime(endDate);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        endDate = cal.getTime();
      } catch (Exception e) {
        System.out.println("Invalid date format. Please use YYYY-MM-DD.");
      }
    }

    try {
      List<Sale> sales = saleService.findByDateRange(startDate, endDate);
      if (sales.isEmpty()) {
        System.out
            .println("No sales found between " + dateFormat.format(startDate) + " and " + dateFormat.format(endDate));
      } else {
        System.out.println("Found " + sales.size() + " sale(s) in date range:");
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving sales by date range: " + e.getMessage());
    }
  }

  private void viewSalesByPriceRange() {
    System.out.println("\n--- Sales by Price Range ---");

    // Get minimum price
    double minPrice = 0.0;
    while (true) {
      String minInput = InputUtils.safeReadLine("Minimum sale price: $");
      if (minInput == null)
        return;

      try {
        minPrice = Double.parseDouble(minInput);
        if (minPrice < 0) {
          System.out.println("Price cannot be negative. Please enter a valid amount.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid price. Please enter a valid number.");
      }
    }

    // Get maximum price
    double maxPrice = 0.0;
    while (true) {
      String maxInput = InputUtils.safeReadLine("Maximum sale price: $");
      if (maxInput == null)
        return;

      try {
        maxPrice = Double.parseDouble(maxInput);
        if (maxPrice < minPrice) {
          System.out.println("Maximum price cannot be less than minimum price.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid price. Please enter a valid number.");
      }
    }

    try {
      List<Sale> sales = saleService.findByPriceRange(minPrice, maxPrice);
      if (sales.isEmpty()) {
        System.out.println("No sales found between $" + minPrice + " and $" + maxPrice);
      } else {
        System.out.println("Found " + sales.size() + " sale(s) in price range:");
        System.out.println("-------------------");
        for (int i = 0; i < sales.size(); i++) {
          System.out.println((i + 1) + ". " + sales.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving sales by price range: " + e.getMessage());
    }
  }

  private void viewMonthlyReport() {
    System.out.println("\n--- Monthly Sales Report ---");

    // Get year
    int year = 0;
    while (true) {
      String yearStr = InputUtils.safeReadLine("Year: ");
      if (yearStr == null)
        return;

      try {
        year = Integer.parseInt(yearStr);
        if (year < 2000 || year > 2030) {
          System.out.println("Year must be between 2000 and 2030. Please enter a valid year.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid year. Please enter a valid number.");
      }
    }

    // Get month
    int month = 0;
    while (true) {
      String monthStr = InputUtils.safeReadLine("Month (1-12): ");
      if (monthStr == null)
        return;

      try {
        month = Integer.parseInt(monthStr);
        if (month < 1 || month > 12) {
          System.out.println("Month must be between 1 and 12. Please enter a valid month.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid month. Please enter a valid number.");
      }
    }

    try {
      List<Sale> monthlySales = saleService.getMonthlySales(year, month);
      if (monthlySales.isEmpty()) {
        System.out.println("No sales found for " + getMonthName(month) + " " + year);
      } else {
        double monthlyRevenue = 0.0;
        double monthlyCommission = 0.0;

        System.out.println("\nMonthly Sales Report - " + getMonthName(month) + " " + year);
        System.out.println("Total sales: " + monthlySales.size());
        System.out.println("-------------------");

        for (int i = 0; i < monthlySales.size(); i++) {
          Sale sale = monthlySales.get(i);
          System.out.println((i + 1) + ". " + sale);
          monthlyRevenue += sale.getSalePrice();
          monthlyCommission += sale.getCommissionAmount();
        }

        System.out.println("\nMonthly Summary:");
        System.out.printf("Total Revenue: $%,.2f\n", monthlyRevenue);
        System.out.printf("Total Commission: $%,.2f\n", monthlyCommission);
        System.out.printf("Average Sale Price: $%,.2f\n", monthlyRevenue / monthlySales.size());
      }
    } catch (Exception e) {
      System.out.println("Error generating monthly report: " + e.getMessage());
    }
  }

  private void updateSale() {
    System.out.println("\n--- Update Sale ---");
    String id = InputUtils.safeReadLine("Enter Sale ID to update: ");
    if (id == null)
      return;

    try {
      // First, get the existing sale
      Sale existingSale = saleService.getSaleById(id);
      if (existingSale == null) {
        System.out.println("Error: Sale with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Current sale details:");
      System.out.println(existingSale);
      System.out.println("\nEnter new values (press Enter to keep current value):");

      // Get updated values
      String automobileId = InputUtils.safeReadLine("Automobile ID [" + existingSale.getAutomobileId() + "]: ",
          existingSale.getAutomobileId());
      String customerId = InputUtils.safeReadLine("Customer ID [" + existingSale.getCustomerId() + "]: ",
          existingSale.getCustomerId());
      String salesmanId = InputUtils.safeReadLine("Salesman ID [" + existingSale.getSalesmanId() + "]: ",
          existingSale.getSalesmanId());

      // Get updated sale date
      Date saleDate = existingSale.getSaleDate();
      String dateInput = InputUtils.safeReadLine("Sale Date [" + dateFormat.format(saleDate) + "]: ",
          dateFormat.format(saleDate));
      if (dateInput != null && !dateInput.trim().isEmpty()) {
        try {
          saleDate = dateFormat.parse(dateInput);
        } catch (Exception e) {
          System.out.println("Invalid date format. Keeping current date.");
          saleDate = existingSale.getSaleDate();
        }
      }

      // Get updated sale price with validation
      double salePrice = existingSale.getSalePrice();
      String priceInput = InputUtils.safeReadLine("Sale Price [$" + salePrice + "]: ", String.valueOf(salePrice));
      if (priceInput != null && !priceInput.trim().isEmpty()) {
        try {
          salePrice = Double.parseDouble(priceInput);
          if (salePrice <= 0) {
            System.out.println("Sale price must be positive. Keeping current value.");
            salePrice = existingSale.getSalePrice();
          }
        } catch (NumberFormatException e) {
          System.out.println("Invalid price. Keeping current value.");
          salePrice = existingSale.getSalePrice();
        }
      }

      // Get updated commission rate with validation
      double commission = existingSale.getCommission();
      String commissionInput = InputUtils.safeReadLine("Commission Rate [" + commission + "%]: ",
          String.valueOf(commission));
      if (commissionInput != null && !commissionInput.trim().isEmpty()) {
        try {
          commission = Double.parseDouble(commissionInput);
          if (commission < 0 || commission > 100) {
            System.out.println("Commission rate must be between 0 and 100. Keeping current value.");
            commission = existingSale.getCommission();
          }
        } catch (NumberFormatException e) {
          System.out.println("Invalid commission rate. Keeping current value.");
          commission = existingSale.getCommission();
        }
      }

      // Create updated sale
      Sale updatedSale = new Sale(id, automobileId, customerId, salesmanId, saleDate, salePrice, commission);

      if (saleService.updateSale(id, updatedSale)) {
        System.out.println("Sale updated successfully!");
        System.out.printf("New commission amount: $%,.2f\n", updatedSale.getCommissionAmount());
      } else {
        System.out.println("Error: Failed to update sale.");
      }
    } catch (Exception e) {
      System.out.println("Error updating sale: " + e.getMessage());
    }
  }

  private void deleteSale() {
    System.out.println("\n--- Delete Sale ---");
    String id = InputUtils.safeReadLine("Enter Sale ID to delete: ");
    if (id == null)
      return;

    try {
      // First, confirm the sale exists
      Sale sale = saleService.getSaleById(id);
      if (sale == null) {
        System.out.println("Error: Sale with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Sale to delete:");
      System.out.println(sale);

      String confirmation = InputUtils.safeReadLine("Are you sure you want to delete this sale? (y/N): ");
      if (confirmation != null && confirmation.equalsIgnoreCase("y")) {
        if (saleService.deleteSale(id)) {
          System.out.println("Sale deleted successfully!");
        } else {
          System.out.println("Error: Failed to delete sale.");
        }
      } else {
        System.out.println("Deletion cancelled.");
      }
    } catch (Exception e) {
      System.out.println("Error deleting sale: " + e.getMessage());
    }
  }

  private void showStatistics() {
    System.out.println("\n--- Sales Statistics & Reports ---");
    try {
      int totalSales = saleService.getSaleCount();
      double totalRevenue = saleService.getTotalRevenue();
      double totalCommission = saleService.getTotalCommission();
      double averageSalePrice = saleService.getAverageSalePrice();
      String topSalesman = saleService.getTopSalesmanByRevenue();

      Map<String, Integer> salesBySalesman = saleService.getSalesCountBySalesman();
      Map<String, Double> revenueBySalesman = saleService.getRevenueBySalesman();
      Map<String, Double> commissionBySalesman = saleService.getCommissionBySalesman();

      System.out.println("Overall Statistics:");
      System.out.println("Total sales: " + totalSales);
      System.out.printf("Total revenue: $%,.2f\n", totalRevenue);
      System.out.printf("Total commission paid: $%,.2f\n", totalCommission);
      System.out.printf("Average sale price: $%,.2f\n", averageSalePrice);

      if (topSalesman != null) {
        System.out.println("Top salesman by revenue: " + topSalesman);
      }

      if (!salesBySalesman.isEmpty()) {
        System.out.println("\nSalesman Performance:");
        System.out.println("-------------------");
        for (Map.Entry<String, Integer> entry : salesBySalesman.entrySet()) {
          String salesmanId = entry.getKey();
          int salesCount = entry.getValue();
          double revenue = revenueBySalesman.getOrDefault(salesmanId, 0.0);
          double commission = commissionBySalesman.getOrDefault(salesmanId, 0.0);

          System.out.printf("Salesman %s: %d sales, $%,.2f revenue, $%,.2f commission\n",
              salesmanId, salesCount, revenue, commission);
        }
      }

      if (totalSales > 0) {
        System.out.println("\nAll sale IDs: " + String.join(", ", saleService.getAllSaleIds()));
      }
    } catch (Exception e) {
      System.out.println("Error retrieving statistics: " + e.getMessage());
    }
  }

  // Helper methods
  private String getMonthName(int month) {
    String[] monthNames = { "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December" };
    return monthNames[month - 1];
  }

  /**
   * Validates that all required entities exist before allowing sale operations
   */
  private void validateRequiredEntities() {
    List<Customer> customers = customerService.getAllCustomers();
    SelectUtils.validateRequiredList(customers, "customer");

    List<SalesMan> salesmen = salesmanService.getAllSalesMen();
    SelectUtils.validateRequiredList(salesmen, "salesman");

    List<AutoMobile> availableAutos = automobileService.getAvailableAutomobiles();
    SelectUtils.validateRequiredList(availableAutos, "available automobile");
  }

  public void forceCompaction() {
    System.out.println("Starting manual compaction...");
    try {
      saleService.compact();
      System.out.println("Compaction completed successfully!");
    } catch (Exception e) {
      System.out.println("Error during compaction: " + e.getMessage());
    }
  }
}