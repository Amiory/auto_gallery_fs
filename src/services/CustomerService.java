package services;

import models.Customer;
import utils.IndexedFileStorage;

import java.util.*;
import java.util.stream.Collectors;

public class CustomerService {
  private IndexedFileStorage<Customer> storage;
  private int operationCount = 0;
  private static final int COMPACTION_THRESHOLD = 1000;

  public CustomerService() {
    this.storage = new IndexedFileStorage<>("customers");
  }

  /**
   * Adds a new customer to the system
   * 
   * @param customer The customer to add
   * @throws IllegalArgumentException if customer is null or ID already exists
   */
  public void addCustomer(Customer customer) {
    if (customer == null) {
      throw new IllegalArgumentException("Customer cannot be null");
    }

    if (customer.getId() == null || customer.getId().trim().isEmpty()) {
      throw new IllegalArgumentException("Customer ID cannot be null or empty");
    }

    // Check if customer already exists
    if (getCustomerById(customer.getId()) != null) {
      throw new IllegalArgumentException("Customer with ID " + customer.getId() + " already exists");
    }

    try {
      storage.create(customer.getId(), customer.toFileString());
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add customer: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves a customer by their ID
   * 
   * @param id The customer ID to search for
   * @return Customer object if found, null otherwise
   */
  public Customer getCustomerById(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }

    try {
      String data = storage.read(id);
      return data != null ? Customer.fromFileString(data) : null;
    } catch (Exception e) {
      throw new RuntimeException("Failed to get customer by ID: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves all customers in the system
   * 
   * @return List of all customers (empty list if no customers)
   */
  public List<Customer> getAllCustomers() {
    try {
      List<String> records = storage.readAll();
      return records.stream()
          .map(Customer::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get all customers: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing customer
   * 
   * @param id              The ID of the customer to update
   * @param updatedCustomer The updated customer data
   * @return true if update was successful, false if customer not found
   * @throws IllegalArgumentException if updatedCustomer is null or IDs don't
   *                                  match
   */
  public boolean updateCustomer(String id, Customer updatedCustomer) {
    if (updatedCustomer == null) {
      throw new IllegalArgumentException("Updated customer cannot be null");
    }

    if (!id.equals(updatedCustomer.getId())) {
      throw new IllegalArgumentException(
          "ID in parameter (" + id + ") doesn't match customer ID (" + updatedCustomer.getId() + ")");
    }

    // Verify customer exists
    if (getCustomerById(id) == null) {
      return false;
    }

    try {
      storage.update(id, updatedCustomer.toFileString());
      checkCompaction();
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to update customer: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes a customer by ID
   * 
   * @param id The ID of the customer to delete
   * @return true if deletion was successful, false if customer not found
   */
  public boolean deleteCustomer(String id) {
    if (id == null || id.trim().isEmpty()) {
      return false;
    }

    try {
      boolean result = storage.delete(id);
      if (result) {
        checkCompaction();
      }
      return result;
    } catch (Exception e) {
      throw new RuntimeException("Failed to delete customer: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for customers by name (case-insensitive partial match)
   * 
   * @param name The name to search for
   * @return List of matching customers (empty list if no matches)
   */
  public List<Customer> findByName(String name) {
    if (name == null || name.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      String searchName = name.toLowerCase();
      List<String> records = storage.search(record -> {
        Customer customer = Customer.fromFileString(record);
        return customer != null && customer.getName().toLowerCase().contains(searchName);
      });

      return records.stream()
          .map(Customer::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search customers by name: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for customers by email (case-insensitive exact match)
   * 
   * @param email The email to search for
   * @return Customer with matching email, null if not found
   */
  public Customer findByEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return null;
    }

    try {
      String searchEmail = email.toLowerCase();
      List<String> records = storage.search(record -> {
        Customer customer = Customer.fromFileString(record);
        return customer != null && customer.getEmail().toLowerCase().equals(searchEmail);
      });

      return records.isEmpty() ? null : Customer.fromFileString(records.get(0));
    } catch (Exception e) {
      throw new RuntimeException("Failed to find customer by email: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for customers by phone number (partial match)
   * 
   * @param phone The phone number to search for
   * @return List of matching customers (empty list if no matches)
   */
  public List<Customer> findByPhone(String phone) {
    if (phone == null || phone.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      List<String> records = storage.search(record -> {
        Customer customer = Customer.fromFileString(record);
        return customer != null && customer.getPhone().contains(phone);
      });

      return records.stream()
          .map(Customer::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search customers by phone: " + e.getMessage(), e);
    }
  }

  /**
   * Adds multiple customers in batch (more efficient than individual adds)
   * 
   * @param customers List of customers to add
   */
  public void addCustomersBatch(List<Customer> customers) {
    if (customers == null || customers.isEmpty()) {
      return;
    }

    // Validate all customers first
    for (Customer customer : customers) {
      if (customer == null || customer.getId() == null || customer.getId().trim().isEmpty()) {
        throw new IllegalArgumentException("Invalid customer in batch: null or empty ID");
      }
      if (getCustomerById(customer.getId()) != null) {
        throw new IllegalArgumentException("Customer with ID " + customer.getId() + " already exists");
      }
    }

    try {
      for (Customer customer : customers) {
        storage.create(customer.getId(), customer.toFileString());
      }
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add customers batch: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes multiple customers in batch
   * 
   * @param ids List of customer IDs to delete
   * @return Number of successfully deleted customers
   */
  public int deleteCustomersBatch(List<String> ids) {
    if (ids == null || ids.isEmpty()) {
      return 0;
    }

    int deletedCount = 0;
    try {
      for (String id : ids) {
        if (storage.delete(id)) {
          deletedCount++;
        }
      }
      if (deletedCount > 0) {
        checkCompaction();
      }
      return deletedCount;
    } catch (Exception e) {
      throw new RuntimeException("Failed to delete customers batch: " + e.getMessage(), e);
    }
  }

  /**
   * Checks if a customer exists by ID
   * 
   * @param id The customer ID to check
   * @return true if customer exists, false otherwise
   */
  public boolean customerExists(String id) {
    return getCustomerById(id) != null;
  }

  /**
   * Gets the total number of customers in the system
   * 
   * @return Number of customers
   */
  public int getCustomerCount() {
    return storage.size();
  }

  /**
   * Gets all customer IDs in the system
   * 
   * @return Set of all customer IDs
   */
  public Set<String> getAllCustomerIds() {
    return storage.getAllIds();
  }

  /**
   * Performs compaction to optimize storage
   * Call this manually if needed, otherwise it runs automatically
   */
  public void compact() {
    try {
      storage.compact();
      operationCount = 0;
    } catch (Exception e) {
      throw new RuntimeException("Compaction failed: " + e.getMessage(), e);
    }
  }

  /**
   * Closes the storage and releases resources
   * Call this when shutting down the application
   */
  public void close() {
    try {
      storage.close();
    } catch (Exception e) {
      System.err.println("Error closing customer service: " + e.getMessage());
    }
  }

  // PRIVATE METHODS

  /**
   * Checks if compaction is needed based on operation count
   * Runs compaction in background thread if threshold is reached
   */
  private void checkCompaction() {
    operationCount++;
    if (operationCount >= COMPACTION_THRESHOLD) {
      // Run compaction in background to avoid blocking
      new Thread(this::compact).start();
    }
  }
}