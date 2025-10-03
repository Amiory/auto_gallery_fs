package console;

import models.Customer;
import services.CustomerService;
import utils.InputUtils;

import java.util.List;

public class CustomerConsole {
  private final CustomerService customerService = new CustomerService();

  public void start() {
    while (true) {
      System.out.println("\n--- Customers Menu ---");
      System.out.println("1. Add Customer");
      System.out.println("2. View Customers");
      System.out.println("3. Update Customer");
      System.out.println("4. Delete Customer");
      System.out.println("0. Back");

      String choice = InputUtils.safeReadLine("Choice: ");
      if (choice == null) { // Ctrl+C or EOF
        System.out.println("\nInput interrupted. Returning to main menu...");
        break;
      }

      try {
        switch (choice) {
          case "1" -> addCustomer();
          case "2" -> viewCustomers();
          case "3" -> updateCustomer();
          case "4" -> deleteCustomer();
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

  private void addCustomer() {
    String name = InputUtils.safeReadLine("Name: ");
    if (name == null)
      return;

    String phone = InputUtils.safeReadLine("Phone: ");
    if (phone == null)
      return;

    String email = InputUtils.safeReadLine("Email: ");
    if (email == null)
      return;

    String address = InputUtils.safeReadLine("Address: ");
    if (address == null)
      return;

    customerService.addCustomer(new Customer(name, phone, email, address));
    System.out.println("Customer added successfully!");
  }

  private void viewCustomers() {
    List<Customer> list = customerService.getAllCustomers();
    if (list.isEmpty()) {
      System.out.println("No customers found.");
    } else {
      list.forEach(System.out::println);
    }
  }

  private void updateCustomer() {
    String id = InputUtils.safeReadLine("Customer ID to update: ");
    if (id == null)
      return;

    String name = InputUtils.safeReadLine("New Name (or enter to skip): ", "");
    String phone = InputUtils.safeReadLine("New Phone (or enter to skip): ", "");
    String email = InputUtils.safeReadLine("New Email (or enter to skip): ", "");
    String address = InputUtils.safeReadLine("New Address (or enter to skip): ", "");

    customerService.updateCustomer(id,
        name.isBlank() ? null : name,
        phone.isBlank() ? null : phone,
        email.isBlank() ? null : email,
        address.isBlank() ? null : address);

    System.out.println("Customer updated successfully!");
  }

  private void deleteCustomer() {
    String id = InputUtils.safeReadLine("Customer ID to delete: ");
    if (id == null)
      return;

    customerService.deleteCustomer(id);
    System.out.println("Customer deleted successfully!");
  }
}
