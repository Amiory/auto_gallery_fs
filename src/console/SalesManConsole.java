package console;

import models.SalesMan;
import services.SalesManService;
import utils.InputUtils;

import java.util.List;
import java.util.UUID;

public class SalesManConsole {
  private final SalesManService salesManService = new SalesManService();

  public void start() {
    while (true) {
      System.out.println("\n--- Salesmen Menu ---");
      System.out.println("1. Add Salesman");
      System.out.println("2. View All Salesmen");
      System.out.println("3. Find Salesman by ID");
      System.out.println("4. Search Salesmen by Name");
      System.out.println("5. Search Salesmen by Email");
      System.out.println("6. Search by Commission Range");
      System.out.println("7. View Top Performers");
      System.out.println("8. Update Salesman");
      System.out.println("9. Delete Salesman");
      System.out.println("10. Salesmen Statistics");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted, Exiting...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addSalesMan();
          case "2" -> viewAllSalesMen();
          case "3" -> findSalesManById();
          case "4" -> searchSalesMenByName();
          case "5" -> searchSalesMenByEmail();
          case "6" -> searchByCommissionRange();
          case "7" -> viewTopPerformers();
          case "8" -> updateSalesMan();
          case "9" -> deleteSalesMan();
          case "10" -> showStatistics();
          case "0" -> {
            salesManService.close(); // Clean up resources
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
    System.out.println("\n--- Add New Salesman ---");

    // Generate ID
    String id = UUID.randomUUID().toString();

    // Check if salesman already exists
    if (salesManService.salesManExists(id)) {
      System.out.println("Error: Salesman with ID '" + id + "' already exists!");
      return;
    }

    // Get salesman details
    String name = InputUtils.safeReadLine("Name: ");
    if (name == null)
      return;

    String email = InputUtils.safeReadLine("Email: ");
    if (email == null)
      return;

    String phone = InputUtils.safeReadLine("Phone: ");
    if (phone == null)
      return;

    // Get commission with validation
    double commission = 0.0;
    while (true) {
      String commissionInput = InputUtils.safeReadLine("Commission Rate (%): ");
      if (commissionInput == null)
        return;

      try {
        commission = Double.parseDouble(commissionInput);
        if (commission < 0) {
          System.out.println("Commission cannot be negative. Please enter a valid number.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid commission rate. Please enter a valid number.");
      }
    }

    try {
      SalesMan salesman = new SalesMan(id, name, email, phone, commission);
      salesManService.addSalesMan(salesman);
      System.out.println("Salesman added successfully!");
    } catch (Exception e) {
      System.out.println("Error adding salesman: " + e.getMessage());
    }
  }

  private void viewAllSalesMen() {
    System.out.println("\n--- All Salesmen ---");
    try {
      List<SalesMan> salesmen = salesManService.getAllSalesMen();
      if (salesmen.isEmpty()) {
        System.out.println("No salesmen found.");
      } else {
        System.out.println("Total salesmen: " + salesmen.size());
        System.out.println("-------------------");
        for (int i = 0; i < salesmen.size(); i++) {
          System.out.println((i + 1) + ". " + salesmen.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving salesmen: " + e.getMessage());
    }
  }

  private void findSalesManById() {
    System.out.println("\n--- Find Salesman by ID ---");
    String id = InputUtils.safeReadLine("Enter Salesman ID: ");
    if (id == null)
      return;

    try {
      SalesMan salesman = salesManService.getSalesManById(id);
      if (salesman != null) {
        System.out.println("Salesman found:");
        System.out.println(salesman);
      } else {
        System.out.println("Salesman with ID '" + id + "' not found.");
      }
    } catch (Exception e) {
      System.out.println("Error finding salesman: " + e.getMessage());
    }
  }

  private void searchSalesMenByName() {
    System.out.println("\n--- Search Salesmen by Name ---");
    String name = InputUtils.safeReadLine("Enter name to search: ");
    if (name == null)
      return;

    try {
      List<SalesMan> salesmen = salesManService.findByName(name);
      if (salesmen.isEmpty()) {
        System.out.println("No salesmen found with name containing: " + name);
      } else {
        System.out.println("Found " + salesmen.size() + " salesman(s):");
        System.out.println("-------------------");
        for (int i = 0; i < salesmen.size(); i++) {
          System.out.println((i + 1) + ". " + salesmen.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching salesmen: " + e.getMessage());
    }
  }

  private void searchSalesMenByEmail() {
    System.out.println("\n--- Search Salesmen by Email ---");
    String email = InputUtils.safeReadLine("Enter email to search: ");
    if (email == null)
      return;

    try {
      SalesMan salesman = salesManService.findByEmail(email);
      if (salesman != null) {
        System.out.println("Salesman found:");
        System.out.println(salesman);
      } else {
        System.out.println("No salesman found with email: " + email);
      }
    } catch (Exception e) {
      System.out.println("Error searching salesman by email: " + e.getMessage());
    }
  }

  private void searchByCommissionRange() {
    System.out.println("\n--- Search by Commission Range ---");

    // Get minimum commission
    double minCommission = 0.0;
    while (true) {
      String minInput = InputUtils.safeReadLine("Minimum commission (%): ");
      if (minInput == null)
        return;

      try {
        minCommission = Double.parseDouble(minInput);
        if (minCommission < 0) {
          System.out.println("Commission cannot be negative. Please enter a valid number.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid commission rate. Please enter a valid number.");
      }
    }

    // Get maximum commission
    double maxCommission = 0.0;
    while (true) {
      String maxInput = InputUtils.safeReadLine("Maximum commission (%): ");
      if (maxInput == null)
        return;

      try {
        maxCommission = Double.parseDouble(maxInput);
        if (maxCommission < minCommission) {
          System.out.println("Maximum commission cannot be less than minimum commission.");
          continue;
        }
        break;
      } catch (NumberFormatException e) {
        System.out.println("Invalid commission rate. Please enter a valid number.");
      }
    }

    try {
      List<SalesMan> salesmen = salesManService.findByCommissionRange(minCommission, maxCommission);
      if (salesmen.isEmpty()) {
        System.out
            .println("No salesmen found with commission between " + minCommission + "% and " + maxCommission + "%");
      } else {
        System.out.println("Found " + salesmen.size() + " salesman(s) in commission range:");
        System.out.println("-------------------");
        for (int i = 0; i < salesmen.size(); i++) {
          System.out.println((i + 1) + ". " + salesmen.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching salesmen by commission range: " + e.getMessage());
    }
  }

  private void viewTopPerformers() {
    System.out.println("\n--- Top Performers ---");
    try {
      SalesMan topPerformer = salesManService.getTopPerformer();
      if (topPerformer != null) {
        System.out.println("Top Performer:");
        System.out.println(topPerformer);

        // Also show average commission
        double avgCommission = salesManService.getAverageCommission();
        System.out.printf("\nAverage Commission Rate: %.2f%%\n", avgCommission);

        // Show high performers (above average)
        List<SalesMan> highPerformers = salesManService.findByMinCommission(avgCommission);
        if (!highPerformers.isEmpty()) {
          System.out.println("\nHigh Performers (above average):");
          for (int i = 0; i < highPerformers.size(); i++) {
            System.out.println((i + 1) + ". " + highPerformers.get(i));
          }
        }
      } else {
        System.out.println("No salesmen found.");
      }
    } catch (Exception e) {
      System.out.println("Error retrieving top performers: " + e.getMessage());
    }
  }

  private void updateSalesMan() {
    System.out.println("\n--- Update Salesman ---");
    String id = InputUtils.safeReadLine("Enter Salesman ID to update: ");
    if (id == null)
      return;

    try {
      // First, get the existing salesman
      SalesMan existingSalesMan = salesManService.getSalesManById(id);
      if (existingSalesMan == null) {
        System.out.println("Error: Salesman with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Current salesman details:");
      System.out.println(existingSalesMan);
      System.out.println("\nEnter new values (press Enter to keep current value):");

      // Get updated values
      String name = InputUtils.safeReadLine("Name [" + existingSalesMan.getName() + "]: ", existingSalesMan.getName());
      String email = InputUtils.safeReadLine("Email [" + existingSalesMan.getEmail() + "]: ",
          existingSalesMan.getEmail());
      String phone = InputUtils.safeReadLine("Phone [" + existingSalesMan.getPhone() + "]: ",
          existingSalesMan.getPhone());

      // Get updated commission with validation
      double commission = existingSalesMan.getCommission();
      String commissionInput = InputUtils.safeReadLine("Commission [" + commission + "%]: ",
          String.valueOf(commission));
      if (commissionInput != null && !commissionInput.trim().isEmpty()) {
        try {
          commission = Double.parseDouble(commissionInput);
          if (commission < 0) {
            System.out.println("Commission cannot be negative. Keeping current value.");
            commission = existingSalesMan.getCommission();
          }
        } catch (NumberFormatException e) {
          System.out.println("Invalid commission rate. Keeping current value.");
          commission = existingSalesMan.getCommission();
        }
      }

      // Create updated salesman
      SalesMan updatedSalesMan = new SalesMan(id, name, email, phone, commission);

      if (salesManService.updateSalesMan(id, updatedSalesMan)) {
        System.out.println("Salesman updated successfully!");
      } else {
        System.out.println("Error: Failed to update salesman.");
      }
    } catch (Exception e) {
      System.out.println("Error updating salesman: " + e.getMessage());
    }
  }

  private void deleteSalesMan() {
    System.out.println("\n--- Delete Salesman ---");
    String id = InputUtils.safeReadLine("Enter Salesman ID to delete: ");
    if (id == null)
      return;

    try {
      // First, confirm the salesman exists
      SalesMan salesman = salesManService.getSalesManById(id);
      if (salesman == null) {
        System.out.println("Error: Salesman with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Salesman to delete:");
      System.out.println(salesman);

      String confirmation = InputUtils.safeReadLine("Are you sure you want to delete this salesman? (y/N): ");
      if (confirmation != null && confirmation.equalsIgnoreCase("y")) {
        if (salesManService.deleteSalesMan(id)) {
          System.out.println("Salesman deleted successfully!");
        } else {
          System.out.println("Error: Failed to delete salesman.");
        }
      } else {
        System.out.println("Deletion cancelled.");
      }
    } catch (Exception e) {
      System.out.println("Error deleting salesman: " + e.getMessage());
    }
  }

  private void showStatistics() {
    System.out.println("\n--- Salesmen Statistics ---");
    try {
      int totalSalesmen = salesManService.getSalesMenCount();
      System.out.println("Total salesmen: " + totalSalesmen);

      if (totalSalesmen > 0) {
        double avgCommission = salesManService.getAverageCommission();
        System.out.printf("Average commission rate: %.2f%%\n", avgCommission);

        SalesMan topPerformer = salesManService.getTopPerformer();
        if (topPerformer != null) {
          System.out.println("Top performer: " + topPerformer.getName() + " (" + topPerformer.getCommission() + "%)");
        }

        System.out.println("All salesman IDs: " + String.join(", ", salesManService.getAllSalesManIds()));
      }
    } catch (Exception e) {
      System.out.println("Error retrieving statistics: " + e.getMessage());
    }
  }

  // Method to manually trigger compaction (useful for maintenance)
  public void forceCompaction() {
    System.out.println("Starting manual compaction...");
    try {
      salesManService.compact();
      System.out.println("Compaction completed successfully!");
    } catch (Exception e) {
      System.out.println("Error during compaction: " + e.getMessage());
    }
  }
}