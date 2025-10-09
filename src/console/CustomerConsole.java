package console;

import models.Customer;
import services.CustomerService;
import utils.InputUtils;

import java.util.List;
import java.util.UUID;

public class CustomerConsole {
  private final CustomerService customerService = new CustomerService();

  public void start() {
    while (true) {
      System.out.println("\n--- Customers Menu ---");
      System.out.println("1. Add Customer");
      System.out.println("2. View All Customers");
      System.out.println("3. Find Customer by ID");
      System.out.println("4. Search Customers by Name");
      System.out.println("5. Search Customers by Email");
      System.out.println("6. Search Customers by Phone");
      System.out.println("7. Update Customer");
      System.out.println("8. Delete Customer");
      System.out.println("9. Customer Statistics");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) {
        System.out.println("\nInput interrupted, Exiting...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addCustomer();
          case "2" -> viewAllCustomers();
          case "3" -> findCustomerById();
          case "4" -> searchCustomersByName();
          case "5" -> searchCustomersByEmail();
          case "6" -> searchCustomersByPhone();
          case "7" -> updateCustomer();
          case "8" -> deleteCustomer();
          case "9" -> showStatistics();
          case "0" -> {
            customerService.close(); // Clean up resources
            return;
          }
          default -> System.out.println("Invalid option!");
        }
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  private void addCustomer() {
    System.out.println("\n--- Add New Customer ---");

    // Genarate customer id
    String id = UUID.randomUUID().toString();

    // Get customer details
    String name = InputUtils.safeReadLine("Name: ");
    if (name == null)
      return;

    String email = InputUtils.safeReadLine("Email: ");
    if (email == null)
      return;

    String phone = InputUtils.safeReadLine("Phone: ");
    if (phone == null)
      return;

    String address = InputUtils.safeReadLine("Address: ");
    if (address == null)
      return;

    try {
      Customer customer = new Customer(id, name, email, phone, address);
      customerService.addCustomer(customer);
      System.out.println("Customer added successfully!");
    } catch (Exception e) {
      System.out.println("Error adding customer: " + e.getMessage());
    }
  }

  private void viewAllCustomers() {
    System.out.println("\n--- All Customers ---");
    try {
      List<Customer> customers = customerService.getAllCustomers();
      if (customers.isEmpty()) {
        System.out.println("No customers found.");
      } else {
        System.out.println("Total customers: " + customers.size());
        System.out.println("-------------------");
        for (int i = 0; i < customers.size(); i++) {
          System.out.println((i + 1) + ". " + customers.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error retrieving customers: " + e.getMessage());
    }
  }

  private void findCustomerById() {
    System.out.println("\n--- Find Customer by ID ---");
    String id = InputUtils.safeReadLine("Enter Customer ID: ");
    if (id == null)
      return;

    try {
      Customer customer = customerService.getCustomerById(id);
      if (customer != null) {
        System.out.println("Customer found:");
        System.out.println(customer);
      } else {
        System.out.println("Customer with ID '" + id + "' not found.");
      }
    } catch (Exception e) {
      System.out.println("Error finding customer: " + e.getMessage());
    }
  }

  private void searchCustomersByName() {
    System.out.println("\n--- Search Customers by Name ---");
    String name = InputUtils.safeReadLine("Enter name to search: ");
    if (name == null)
      return;

    try {
      List<Customer> customers = customerService.findByName(name);
      if (customers.isEmpty()) {
        System.out.println("No customers found with name containing: " + name);
      } else {
        System.out.println("Found " + customers.size() + " customer(s):");
        System.out.println("-------------------");
        for (int i = 0; i < customers.size(); i++) {
          System.out.println((i + 1) + ". " + customers.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching customers: " + e.getMessage());
    }
  }

  private void searchCustomersByEmail() {
    System.out.println("\n--- Search Customers by Email ---");
    String email = InputUtils.safeReadLine("Enter email to search: ");
    if (email == null)
      return;

    try {
      Customer customer = customerService.findByEmail(email);
      if (customer != null) {
        System.out.println("Customer found:");
        System.out.println(customer);
      } else {
        System.out.println("No customer found with email: " + email);
      }
    } catch (Exception e) {
      System.out.println("Error searching customer by email: " + e.getMessage());
    }
  }

  private void searchCustomersByPhone() {
    System.out.println("\n--- Search Customers by Phone ---");
    String phone = InputUtils.safeReadLine("Enter phone number to search: ");
    if (phone == null)
      return;

    try {
      List<Customer> customers = customerService.findByPhone(phone);
      if (customers.isEmpty()) {
        System.out.println("No customers found with phone containing: " + phone);
      } else {
        System.out.println("Found " + customers.size() + " customer(s):");
        System.out.println("-------------------");
        for (int i = 0; i < customers.size(); i++) {
          System.out.println((i + 1) + ". " + customers.get(i));
        }
      }
    } catch (Exception e) {
      System.out.println("Error searching customers by phone: " + e.getMessage());
    }
  }

  private void updateCustomer() {
    System.out.println("\n--- Update Customer ---");
    String id = InputUtils.safeReadLine("Enter Customer ID to update: ");
    if (id == null)
      return;

    try {
      // First, get the existing customer
      Customer existingCustomer = customerService.getCustomerById(id);
      if (existingCustomer == null) {
        System.out.println("Error: Customer with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Current customer details:");
      System.out.println(existingCustomer);
      System.out.println("\nEnter new values (press Enter to keep current value):");

      // Get updated values
      String name = InputUtils.safeReadLine("Name [" + existingCustomer.getName() + "]: ", existingCustomer.getName());
      String email = InputUtils.safeReadLine("Email [" + existingCustomer.getEmail() + "]: ",
          existingCustomer.getEmail());
      String phone = InputUtils.safeReadLine("Phone [" + existingCustomer.getPhone() + "]: ",
          existingCustomer.getPhone());
      String address = InputUtils.safeReadLine("Address [" + existingCustomer.getAddress() + "]: ",
          existingCustomer.getAddress());

      // Create updated customer
      Customer updatedCustomer = new Customer(id, name, email, phone, address);

      if (customerService.updateCustomer(id, updatedCustomer)) {
        System.out.println("Customer updated successfully!");
      } else {
        System.out.println("Error: Failed to update customer.");
      }
    } catch (Exception e) {
      System.out.println("Error updating customer: " + e.getMessage());
    }
  }

  private void deleteCustomer() {
    System.out.println("\n--- Delete Customer ---");
    String id = InputUtils.safeReadLine("Enter Customer ID to delete: ");
    if (id == null)
      return;

    try {
      // First, confirm the customer exists
      Customer customer = customerService.getCustomerById(id);
      if (customer == null) {
        System.out.println("Error: Customer with ID '" + id + "' not found.");
        return;
      }

      System.out.println("Customer to delete:");
      System.out.println(customer);

      String confirmation = InputUtils.safeReadLine("Are you sure you want to delete this customer? (y/N): ");
      if (confirmation != null && confirmation.equalsIgnoreCase("y")) {
        if (customerService.deleteCustomer(id)) {
          System.out.println("Customer deleted successfully!");
        } else {
          System.out.println("Error: Failed to delete customer.");
        }
      } else {
        System.out.println("Deletion cancelled.");
      }
    } catch (Exception e) {
      System.out.println("Error deleting customer: " + e.getMessage());
    }
  }

  private void showStatistics() {
    System.out.println("\n--- Customer Statistics ---");
    try {
      int totalCustomers = customerService.getCustomerCount();
      System.out.println("Total customers: " + totalCustomers);

      if (totalCustomers > 0) {
        System.out.println("All customer IDs: " + String.join(", ", customerService.getAllCustomerIds()));
      }
    } catch (Exception e) {
      System.out.println("Error retrieving statistics: " + e.getMessage());
    }
  }

  // Method to manually trigger compaction (useful for maintenance)
  public void forceCompaction() {
    System.out.println("Starting manual compaction...");
    try {
      customerService.compact();
      System.out.println("Compaction completed successfully!");
    } catch (Exception e) {
      System.out.println("Error during compaction: " + e.getMessage());
    }
  }
}