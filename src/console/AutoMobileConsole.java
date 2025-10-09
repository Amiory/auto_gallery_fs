package console;

import models.AutoMobile;
import services.AutoMobileService;
import utils.InputUtils;

import java.util.List;
import java.util.UUID;

public class AutoMobileConsole {
  private final AutoMobileService autoService = new AutoMobileService();

  public void start() {
    while (true) {
      System.out.println("\n--- Automobiles Menu ---");
      System.out.println("1. Add Automobile");
      System.out.println("2. View All Automobiles");
      System.out.println("3. View Available Automobiles");
      System.out.println("4. View Sold Automobiles");
      System.out.println("5. Find Automobile by ID");
      System.out.println("6. Search by Make");
      System.out.println("7. Search by Model");
      System.out.println("8. Search by Year");
      System.out.println("9. Search by Price Range");
      System.out.println("10. Mark as Sold");
      System.out.println("11. Mark as Available");
      System.out.println("12. Update Price");
      System.out.println("13. Update Automobile");
      System.out.println("14. Delete Automobile");
      System.out.println("15. Inventory Statistics");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted, Exiting...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addAutoMobile();
          case "2" -> viewAllAutomobiles();
          case "3" -> viewAvailableAutomobiles();
          case "4" -> viewSoldAutomobiles();
          case "5" -> findAutoMobileById();
          case "6" -> searchByMake();
          case "7" -> searchByModel();
          case "8" -> searchByYear();
          case "9" -> searchByPriceRange();
          case "10" -> markAsSold();
          case "11" -> markAsAvailable();
          case "12" -> updatePrice();
          case "13" -> updateAutoMobile();
          case "14" -> deleteAutoMobile();
          case "15" -> showStatistics();
          case "0" -> {
            autoService.close(); // Clean up resources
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
    System.out.println("\n--- Add New Automobile ---");

    // Generate ID
    String id = UUID.randomUUID().toString();

    // Check if automobile already exists
    if (autoService.autoMobileExists(id)) {
      System.out.println("Error: Automobile with ID '" + id + "' already exists!");
      return;
    }

    // Get automobile details
    String make = InputUtils.safeReadLine("Make: ");
    if (make == null)
      return;

    String model = InputUtils.safeReadLine("Model: ");
    if (model == null)
      return;

    // Get year with validation
    int year = 0;
    while (true) {
      String yearStr = InputUtils.safeReadLine("Year: ");
      if (yearStr == null)
        return;

      try {
        year = Integer.parseInt(yearStr);
        if (year < 1900 || year > 2030) {
          System.out.println("Year must be between 1900 and 2030. Please enter a valid year.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid year. Please enter a valid number.");
      }
    }

    // Get price with validation
    double price = 0.0;
    while (true) {
      String priceStr = InputUtils.safeReadLine("Price: $");
      if (priceStr == null)
        return;

      try {
        price = Double.parseDouble(priceStr);
        if (price <= 0) {
          System.out.println("Price must be positive. Please enter a valid amount.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid price. Please enter a valid number.");
      }
    }

    // Get availability status
    boolean available = true;
    String availabilityInput = InputUtils.safeReadLine("Available? (y/N): ", "y");
    if (availabilityInput != null) {
      available = availabilityInput.equalsIgnoreCase("y");
    }

    try {
      AutoMobile automobile = new AutoMobile(id, make, model, year, price, available);
      autoService.addAutoMobile(automobile);
      String status = available ? "Available" : "Sold";
      System.out.println("Automobile added successfully! Status: " + status);
    } catch (Exception e) {
      System.out.println("Error adding automobile: " + e.getMessage());
    }
  }

  private void viewAllAutomobiles() {
    System.out.println("\n--- All Automobiles ---");
    try {
      List<AutoMobile> automobiles = autoService.getAllAutomobiles();
      if (automobiles.isEmpty()) {
        System.out.println("No automobiles found.");
      } else {
        System.out.println("Total automobiles: " + automobiles.size());
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving automobiles: " + e.getMessage());
    }
  }

  private void viewAvailableAutomobiles() {
    System.out.println("\n--- Available Automobiles ---");
    try {
      List<AutoMobile> automobiles = autoService.getAvailableAutomobiles();
      if (automobiles.isEmpty()) {
        System.out.println("No available automobiles found.");
      } else {
        System.out.println("Available automobiles: " + automobiles.size());
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving available automobiles: " + e.getMessage());
    }
  }

  private void viewSoldAutomobiles() {
    System.out.println("\n--- Sold Automobiles ---");
    try {
      List<AutoMobile> automobiles = autoService.getSoldAutomobiles();
      if (automobiles.isEmpty()) {
        System.out.println("No sold automobiles found.");
      } else {
        System.out.println("Sold automobiles: " + automobiles.size());
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving sold automobiles: " + e.getMessage());
    }
  }

  private void findAutoMobileById() {
    System.out.println("\n--- Find Automobile by ID ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID: ");
    if (id == null)
      return;

    try {
      AutoMobile automobile = autoService.getAutoMobileById(id);
      if (automobile != null) {
        System.out.println("Automobile found:");
        System.out.println(automobile);
      } else {
        System.out.println("Automobile with ID '" + id + "' not found.");
      }
    } catch (Exception e) {
      System.out.println("Error finding automobile: " + e.getMessage());
    }
  }

  private void searchByMake() {
    System.out.println("\n--- Search by Make ---");
    String make = InputUtils.safeReadLine("Enter make to search: ");
    if (make == null)
      return;

    try {
      List<AutoMobile> automobiles = autoService.findByMake(make);
      if (automobiles.isEmpty()) {
        System.out.println("No automobiles found with make: " + make);
      } else {
        System.out.println("Found " + automobiles.size() + " automobile(s):");
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching automobiles: " + e.getMessage());
    }
  }

  private void searchByModel() {
    System.out.println("\n--- Search by Model ---");
    String model = InputUtils.safeReadLine("Enter model to search: ");
    if (model == null)
      return;

    try {
      List<AutoMobile> automobiles = autoService.findByModel(model);
      if (automobiles.isEmpty()) {
        System.out.println("No automobiles found with model: " + model);
      } else {
        System.out.println("Found " + automobiles.size() + " automobile(s):");
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching automobiles: " + e.getMessage());
    }
  }

  private void searchByYear() {
    System.out.println("\n--- Search by Year ---");

    int year = 0;
    while (true) {
      String yearStr = InputUtils.safeReadLine("Enter year: ");
      if (yearStr == null)
        return;

      try {
        year = Integer.parseInt(yearStr);
        if (year < 1900 || year > 2030) {
          System.out.println("Year must be between 1900 and 2030. Please enter a valid year.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid year. Please enter a valid number.");
      }
    }

    try {
      List<AutoMobile> automobiles = autoService.findByYear(year);
      if (automobiles.isEmpty()) {
        System.out.println("No automobiles found from year: " + year);
      } else {
        System.out.println("Found " + automobiles.size() + " automobile(s) from " + year + ":");
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching automobiles by year: " + e.getMessage());
    }
  }

  private void searchByPriceRange() {
    System.out.println("\n--- Search by Price Range ---");

    // Get minimum price
    double minPrice = 0.0;
    while (true) {
      String minInput = InputUtils.safeReadLine("Minimum price: $");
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
      String maxInput = InputUtils.safeReadLine("Maximum price: $");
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
      List<AutoMobile> automobiles = autoService.findByPriceRange(minPrice, maxPrice);
      if (automobiles.isEmpty()) {
        System.out.println("No automobiles found between $" + minPrice + " and $" + maxPrice);
      } else {
        System.out.println("Found " + automobiles.size() + " automobile(s) in price range:");
        System.out.println("-------------------");
        for (int i = 0; i < automobiles.size(); i++) {
          System.out.println((i + 1) + ". " + automobiles.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching automobiles by price range: " + e.getMessage());
    }
  }

  private void markAsSold() {
    System.out.println("\n--- Mark Automobile as Sold ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID to mark as sold: ");
    if (id == null)
      return;

    try {
      if (autoService.markAsSold(id)) {
        System.out.println("Automobile marked as sold successfully!");
      } else {
        System.out.println("Error: Automobile not found or already sold.");
      }
    } catch (Exception e) {
      System.out.println("Error marking automobile as sold: " + e.getMessage());
    }
  }

  private void markAsAvailable() {
    System.out.println("\n--- Mark Automobile as Available ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID to mark as available: ");
    if (id == null)
      return;

    try {
      if (autoService.markAsAvailable(id)) {
        System.out.println("Automobile marked as available successfully!");
      } else {
        System.out.println("Error: Automobile not found or already available.");
      }
    } catch (Exception e) {
      System.out.println("Error marking automobile as available: " + e.getMessage());
    }
  }

  private void updatePrice() {
    System.out.println("\n--- Update Automobile Price ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID: ");
    if (id == null)
      return;

    // Get current automobile to show current price
    try {
      AutoMobile currentAuto = autoService.getAutoMobileById(id);
      if (currentAuto == null) {
        System.out.println("Error: Automobile with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Current price: $" + currentAuto.getPrice());

      // Get new price with validation
      double newPrice = 0.0;
      while (true) {
        String priceStr = InputUtils.safeReadLine("New price: $");
        if (priceStr == null)
          return;

        try {
          newPrice = Double.parseDouble(priceStr);
          if (newPrice <= 0) {
            System.out.println("Price must be positive. Please enter a valid amount.");
            continue;
          }
          break;
        } catch (NumberFormatException e) {
          System.out.println("Invalid price. Please enter a valid number.");
        }
      }

      if (autoService.updatePrice(id, newPrice)) {
        System.out.println("Price updated successfully!");
      } else {
        System.out.println("Error: Failed to update price.");
      }
    } catch (Exception e) {
      System.out.println("Error updating price: " + e.getMessage());
    }
  }

  private void updateAutoMobile() {
    System.out.println("\n--- Update Automobile ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID to update: ");
    if (id == null)
      return;

    try {
      // First, get the existing automobile
      AutoMobile existingAuto = autoService.getAutoMobileById(id);
      if (existingAuto == null) {
        System.out.println("Error: Automobile with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Current automobile details:");
      System.out.println(existingAuto);
      System.out.println("\nEnter new values (press Enter to keep current value):");

      // Get updated values
      String make = InputUtils.safeReadLine("Make [" + existingAuto.getMake() + "]: ", existingAuto.getMake());
      String model = InputUtils.safeReadLine("Model [" + existingAuto.getModel() + "]: ", existingAuto.getModel());

      // Get updated year with validation
      int year = existingAuto.getYear();
      String yearInput = InputUtils.safeReadLine("Year [" + year + "]: ", String.valueOf(year));
      if (yearInput != null && !yearInput.trim().isEmpty()) {
        try {
          year = Integer.parseInt(yearInput);
          if (year < 1900 || year > 2030) {
            System.out.println("Year must be between 1900 and 2030. Keeping current value.");
            year = existingAuto.getYear();
          }
        } catch (NumberFormatException e) {
          System.out.println("Invalid year. Keeping current value.");
          year = existingAuto.getYear();
        }
      }

      // Get updated price with validation
      double price = existingAuto.getPrice();
      String priceInput = InputUtils.safeReadLine("Price [$" + price + "]: ", String.valueOf(price));
      if (priceInput != null && !priceInput.trim().isEmpty()) {
        try {
          price = Double.parseDouble(priceInput);
          if (price <= 0) {
            System.out.println("Price must be positive. Keeping current value.");
            price = existingAuto.getPrice();
          }
        } catch (NumberFormatException e) {
          System.out.println("Invalid price. Keeping current value.");
          price = existingAuto.getPrice();
        }
      }

      // Get updated availability
      boolean available = existingAuto.isAvailable();
      String availabilityInput = InputUtils.safeReadLine("Available? [" + (available ? "y" : "n") + "]: ",
          available ? "y" : "n");
      if (availabilityInput != null) {
        available = availabilityInput.equalsIgnoreCase("y");
      }

      // Create updated automobile
      AutoMobile updatedAuto = new AutoMobile(id, make, model, year, price, available);

      if (autoService.updateAutoMobile(id, updatedAuto)) {
        System.out.println("Automobile updated successfully!");
      } else {
        System.out.println("Error: Failed to update automobile.");
      }
    } catch (Exception e) {
      System.out.println("Error updating automobile: " + e.getMessage());
    }
  }

  private void deleteAutoMobile() {
    System.out.println("\n--- Delete Automobile ---");
    String id = InputUtils.safeReadLine("Enter Automobile ID to delete: ");
    if (id == null)
      return;

    try {
      // First, confirm the automobile exists
      AutoMobile automobile = autoService.getAutoMobileById(id);
      if (automobile == null) {
        System.out.println("Error: Automobile with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Automobile to delete:");
      System.out.println(automobile);

      String confirmation = InputUtils.safeReadLine("Are you sure you want to delete this automobile? (y/N): ");
      if (confirmation != null && confirmation.equalsIgnoreCase("y")) {
        if (autoService.deleteAutoMobile(id)) {
          System.out.println("Automobile deleted successfully!");
        } else {
          System.out.println("Error: Failed to delete automobile.");
        }
      } else {
        System.out.println("Deletion cancelled.");
      }
    } catch (Exception e) {
      System.out.println("Error deleting automobile: " + e.getMessage());
    }
  }

  private void showStatistics() {
    System.out.println("\n--- Inventory Statistics ---");
    try {
      int totalAutomobiles = autoService.getAutomobileCount();
      int availableCount = autoService.getAvailableCount();
      int soldCount = autoService.getSoldCount();
      double totalValue = autoService.getTotalInventoryValue();
      double averagePrice = autoService.getAveragePrice();
      AutoMobile mostExpensive = autoService.getMostExpensive();

      System.out.println("Total automobiles: " + totalAutomobiles);
      System.out.println("Available: " + availableCount);
      System.out.println("Sold: " + soldCount);
      System.out.printf("Total inventory value: $%,.2f\n", totalValue);
      System.out.printf("Average price: $%,.2f\n", averagePrice);

      if (mostExpensive != null) {
        System.out.println("Most expensive: " + mostExpensive.getMake() + " " + mostExpensive.getModel() + " - $"
            + mostExpensive.getPrice());
      }

      if (totalAutomobiles > 0) {
        System.out.println("All automobile IDs: " + String.join(", ", autoService.getAllAutoMobileIds()));
      }
    } catch (Exception e) {
      System.out.println("Error retrieving statistics: " + e.getMessage());
    }
  }

  // Method to manually trigger compaction (useful for maintenance)
  public void forceCompaction() {
    System.out.println("Starting manual compaction...");
    try {
      autoService.compact();
      System.out.println("Compaction completed successfully!");
    } catch (Exception e) {
      System.out.println("Error during compaction: " + e.getMessage());
    }
  }
}