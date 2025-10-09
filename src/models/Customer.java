package models;

import utils.Validator;

public class Customer {
  private String id;
  private String name;
  private String email;
  private String phone;
  private String address;

  public Customer(String id, String name, String email, String phone, String address) {

    Validator.requireNonBlank(id, "ID");
    Validator.requireNonBlank(name, "Name");
    Validator.requireNonBlank(email, "Email");
    Validator.requireValidPhone(phone, "Phone");
    Validator.requireNonBlank(address, "Address");

    this.id = id;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.address = address;
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getAddress() {
    return address;
  }

  /**
   * Converts Customer object to file string format
   * Format: id|name|email|phone|address
   * Example: "CUST123|John Doe|john@email.com|555-1234|123 Main St"
   */
  public String toFileString() {
    return id + "|" + name + "|" + email + "|" + phone + "|" + address;
  }

  /**
   * Creates Customer object from file string
   * 
   * @param line The file string in format: id|name|email|phone|address
   * @return Customer object or null if format is invalid
   */
  public static Customer fromFileString(String line) {
    if (line == null || line.trim().isEmpty()) {
      return null;
    }

    String[] parts = line.split("\\|", -1); // -1 to preserve empty fields
    if (parts.length == 5) {
      return new Customer(
          parts[0].trim(), // id
          parts[1].trim(), // name
          parts[2].trim(), // email
          parts[3].trim(), // phone
          parts[4].trim() // address
      );
    }
    return null;
  }

  @Override
  public String toString() {
    return String.format("Customer[ID: %s, Name: %s, Email: %s, Phone: %s, Address: %s]",
        id, name, email, phone, address);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null || getClass() != obj.getClass())
      return false;
    Customer customer = (Customer) obj;
    return id.equals(customer.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}