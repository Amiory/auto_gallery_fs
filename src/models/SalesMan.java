package models;

import utils.Validator;

public class SalesMan {
  private String id;
  private String name;
  private String email;
  private String phone;
  private double commission;

  public SalesMan(String id, String name, String email, String phone, double commission) {

    Validator.requireNonBlank(id, "ID");
    Validator.requireNonBlank(name, "Name");
    Validator.requireNonBlank(email, "Email");
    Validator.requireValidPhone(phone, "Phone");
    Validator.requirePositive(commission, "Commission Fee");


    this.id = id;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.commission = commission;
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

  public double getCommission() {
    return commission;
  }

  /**
   * Converts SalesMan object to file string format
   * Format: id|name|email|phone|commission
   * Example: "SALES001|John Doe|john@email.com|555-1234|15.5"
   */
  public String toFileString() {
    return id + "|" + name + "|" + email + "|" + phone + "|" + commission;
  }

  /**
   * Creates SalesMan object from file string
   * 
   * @param line The file string in format: id|name|email|phone|commission
   * @return SalesMan object or null if format is invalid
   */
  public static SalesMan fromFileString(String line) {
    if (line == null || line.trim().isEmpty()) {
      return null;
    }

    String[] parts = line.split("\\|", -1); // -1 to preserve empty fields
    if (parts.length == 5) {
      try {
        return new SalesMan(
            parts[0].trim(), // id
            parts[1].trim(), // name
            parts[2].trim(), // email
            parts[3].trim(), // phone
            Double.parseDouble(parts[4].trim()) // commission
        );
      } catch (NumberFormatException e) {
        System.out.println("Error parsing commission: " + parts[4]);
        return null;
      }
    }
    return null;
  }

  @Override
  public String toString() {
    return String.format("SalesMan[ID: %s, Name: %s, Email: %s, Phone: %s, Commission: %.2f%%]",
        id, name, email, phone, commission);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null || getClass() != obj.getClass())
      return false;
    SalesMan salesMan = (SalesMan) obj;
    return id.equals(salesMan.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}