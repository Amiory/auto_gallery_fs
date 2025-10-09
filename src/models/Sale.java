package models;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class Sale implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private String autoMobileId; // links to AutoMobile
  private String customerId; // links to Customer
  private String salesManId; // links to SalesMan
  private Date date;
  private double finalPrice;

  public Sale(String autoMobileId, String customerId, String salesManId, Date date, double finalPrice) {
    this.id = UUID.randomUUID().toString();
    this.autoMobileId = autoMobileId;
    this.customerId = customerId;
    this.salesManId = salesManId;
    this.date = date;
    this.finalPrice = finalPrice;
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getAutoMobileId() {
    return autoMobileId;
  }

  public String getCustomerId() {
    return customerId;
  }

  public String getSalesManId() {
    return salesManId;
  }

  public Date getDate() {
    return date;
  }

  public double getFinalPrice() {
    return finalPrice;
  }

  // Setters
  public void setAutoMobileId(String autoMobileId) {
    this.autoMobileId = autoMobileId;
  }

  public void setCustomerId(String customerId) {
    this.customerId = customerId;
  }

  public void setSalesManId(String salesManId) {
    this.salesManId = salesManId;
  }

  public void setDate(Date date) {
    this.date = date;
  }

  public void setFinalPrice(double finalPrice) {
    this.finalPrice = finalPrice;
  }

  @Override
  public String toString() {
    return "Sale{" +
        "id='" + id + '\'' +
        ", autoMobileId='" + autoMobileId + '\'' +
        ", customerId='" + customerId + '\'' +
        ", salesManId='" + salesManId + '\'' +
        ", date=" + date +
        ", finalPrice=" + finalPrice +
        '}';
  }
}
