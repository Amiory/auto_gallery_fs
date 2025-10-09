package models;

import java.util.Date;

import utils.Validator;

public class Sale {
  private String id;
  private String automobileId;
  private String customerId;
  private String salesmanId;
  private Date saleDate;
  private double salePrice;
  private double commission;

  public Sale(String id, String automobileId, String customerId, String salesmanId,
      Date saleDate, double salePrice, double commission) {

    Validator.requireNonBlank(id, "ID");
    Validator.requireNonBlank(automobileId, "Automobile ID");
    Validator.requireNonBlank(customerId, "Customer ID");
    Validator.requireNonBlank(salesmanId, "Salesman ID");
    Validator.requireValidDate(saleDate, "Sale Date");
    Validator.requirePositive(salePrice, "Sale Price");
    Validator.requirePositive(commission, "Commission Fee");

    this.id = id;
    this.automobileId = automobileId;
    this.customerId = customerId;
    this.salesmanId = salesmanId;
    this.saleDate = saleDate;
    this.salePrice = salePrice;
    this.commission = commission;
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getAutomobileId() {
    return automobileId;
  }

  public String getCustomerId() {
    return customerId;
  }

  public String getSalesmanId() {
    return salesmanId;
  }

  public Date getSaleDate() {
    return saleDate;
  }

  public double getSalePrice() {
    return salePrice;
  }

  public double getCommission() {
    return commission;
  }

  public double getCommissionAmount() {
    return salePrice * (commission / 100.0);
  }

  /**
   * Converts Sale object to file string format
   * Format: id|automobileId|customerId|salesmanId|saleDate|salePrice|commission
   * Example: "SALE001|CAR001|CUST001|SALES001|1640995200000|25000.0|15.5"
   */
  public String toFileString() {
    return id + "|" + automobileId + "|" + customerId + "|" + salesmanId + "|" +
        saleDate.getTime() + "|" + salePrice + "|" + commission;
  }

  /**
   * Creates Sale object from file string
   * 
   * @param line The file string in format:
   *             id|automobileId|customerId|salesmanId|saleDate|salePrice|commission
   * @return Sale object or null if format is invalid
   */
  public static Sale fromFileString(String line) {
    if (line == null || line.trim().isEmpty()) {
      return null;
    }

    String[] parts = line.split("\\|", -1); // -1 to preserve empty fields
    if (parts.length == 7) {
      try {
        return new Sale(
            parts[0].trim(), // id
            parts[1].trim(), // automobileId
            parts[2].trim(), // customerId
            parts[3].trim(), // salesmanId
            new Date(Long.parseLong(parts[4].trim())), // saleDate
            Double.parseDouble(parts[5].trim()), // salePrice
            Double.parseDouble(parts[6].trim()) // commission
        );
      } catch (NumberFormatException e) {
        System.out.println("Error parsing numeric values in sale record: " + line);
        return null;
      }
    }
    return null;
  }

  @Override
  public String toString() {
    return String.format(
        "Sale[ID: %s, Auto: %s, Customer: %s, Salesman: %s, Date: %s, Price: $%,.2f, Commission: %.2f%% ($%,.2f)]",
        id, automobileId, customerId, salesmanId, saleDate, salePrice, commission, getCommissionAmount());
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null || getClass() != obj.getClass())
      return false;
    Sale sale = (Sale) obj;
    return id.equals(sale.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}