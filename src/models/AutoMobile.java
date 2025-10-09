package models;

import java.io.Serializable;
import java.util.UUID;

public class AutoMobile implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private String make; // e.g., Toyota, Ford
  private String model; // e.g., Corolla, Mustang
  private int year;
  private double price;
  private String status; // Available, Sold, Reserved

  public AutoMobile(String make, String model, int year, double price, String status) {
    this.id = UUID.randomUUID().toString();
    this.make = make;
    this.model = model;
    this.year = year;
    this.price = price;
    this.status = status;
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

  public String getStatus() {
    return status;
  }

  // Setters
  public void setMake(String make) {
    this.make = make;
  }

  public void setModel(String model) {
    this.model = model;
  }

  public void setYear(int year) {
    this.year = year;
  }

  public void setPrice(double price) {
    this.price = price;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  @Override
  public String toString() {
    return "AutoMobile{" +
        "id='" + id + '\'' +
        ", make='" + make + '\'' +
        ", model='" + model + '\'' +
        ", year=" + year +
        ", price=" + price +
        ", status='" + status + '\'' +
        '}';
  }
}
