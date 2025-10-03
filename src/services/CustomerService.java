package services;

import models.Customer;
import utils.FileStorage;
import utils.Validator;

import java.util.ArrayList;
import java.util.List;

public class CustomerService {
  private final List<Customer> customers;
  private final FileStorage<Customer> storage;

  public CustomerService() {
    this.storage = new FileStorage<>("data/Customer.dat");
    this.customers = new ArrayList<>(storage.load());
  }

  // Add customer
  public void addCustomer(Customer customer) {
    Validator.requireNonBlank(customer.getName(), "Name");
    Validator.requireValidPhone(customer.getPhone(), "Phone");
    Validator.requireNonBlank(customer.getEmail(), "Email");
    Validator.requireNonBlank(customer.getAddress(), "Address");

    customers.add(customer);
    storage.save(customers);
  }

  // Get all
  public List<Customer> getAllCustomers() {
    return new ArrayList<>(customers);
  }

  // Get by ID
  public Customer getCustomerById(String id) {
    return customers.stream()
        .filter(c -> c.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Customer not found with ID: " + id));
  }

  // Update
  public void updateCustomer(String id, String newName, String newPhone, String newEmail, String newAddress) {
    Customer customer = getCustomerById(id);

    Validator.validateAndSetIfNotNull(newName, "Name", Validator::requireNonBlank, customer::setName);
    Validator.validateAndSetIfNotNull(newPhone, "Phone", Validator::requireValidPhone, customer::setPhone);
    Validator.validateAndSetIfNotNull(newEmail, "Email", Validator::requireNonBlank, customer::setEmail);
    Validator.validateAndSetIfNotNull(newAddress, "Address", Validator::requireNonBlank, customer::setAddress);

    storage.save(customers);
  }

  // Delete
  public void deleteCustomer(String id) {
    boolean removed = customers.removeIf(c -> c.getId().equals(id));
    if (!removed) {
      throw new IllegalArgumentException("Cannot delete. Customer not found with ID: " + id);
    }
    storage.save(customers);
  }
}
