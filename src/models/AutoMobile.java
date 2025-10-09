package models;

import utils.Validator;

public class AutoMobile {
  private String id;
  private String make;
  private String model;
  private int year;
  private double price;
  private boolean available;

  public AutoMobile(String id, String make, String model, int year, double price, boolean available) {

    Validator.requireNonBlank(id, "ID");
    Validator.requireNonBlank(make, "Make");
    Validator.requireNonBlank(model, "Model");
    Validator.requireValidYear(year, "Year");
    Validator.requirePositive(price, "Price");

    this.id = id;
    this.make = make;
    this.model = model;
    this.year = year;
    this.price = price;
    this.available = available;
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getMake() {
    return make;
  }

  public String getModel() {
    return model;
  }

  public int getYear() {
    return year;
  }

  public double getPrice() {
    return price;
  }

  public boolean isAvailable() {
    return available;
  }

  // Setters for fields that might need updating
  public void setPrice(double price) {
    this.price = price;
  }

  public void setAvailable(boolean available) {
    this.available = available;
  }

  /**
   * Converts AutoMobile object to file string format
   * Format: id|make|model|year|price|available
   * Example: "CAR001|Toyota|Camry|2023|25000.0|true"
   */
  public String toFileString() {
    return id + "|" + make + "|" + model + "|" + year + "|" + price + "|" + available;
  }

  /**
   * Creates AutoMobile object from file string
   * 
   * @param line The file string in format: id|make|model|year|price|available
   * @return AutoMobile object or null if format is invalid
   */
  public static AutoMobile fromFileString(String line) {
    if (line == null || line.trim().isEmpty()) {
      return null;
    }

    String[] parts = line.split("\\|", -1); // -1 to preserve empty fields
    if (parts.length == 6) {
      try {
        return new AutoMobile(
            parts[0].trim(), // id
            parts[1].trim(), // make
            parts[2].trim(), // model
            Integer.parseInt(parts[3].trim()), // year
            Double.parseDouble(parts[4].trim()), // price
            Boolean.parseBoolean(parts[5].trim()) // available
        );
      } catch (NumberFormatException e) {
        System.out.println("Error parsing numeric values in automobile record: " + line);
        return null;
      }
    }
    return null;
  }

  @Override
  public String toString() {
    String status = available ? "Available" : "Sold";
    return String.format("AutoMobile[ID: %s, %d %s %s, Price: $%,.2f, Status: %s]",
        id, year, make, model, price, status);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null || getClass() != obj.getClass())
      return false;
    AutoMobile autoMobile = (AutoMobile) obj;
    return id.equals(autoMobile.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}