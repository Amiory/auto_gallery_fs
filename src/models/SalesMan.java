package models;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class SalesMan implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private String name;
  private String phone;
  private String email;
  private Date hireDate;

  public SalesMan(String name, String phone, String email, Date hireDate) {
    this.id = UUID.randomUUID().toString();
    this.name = name;
    this.phone = phone;
    this.email = email;
    this.hireDate = hireDate != null ? hireDate : new Date(); // default to today
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getPhone() {
    return phone;
  }

  public String getEmail() {
    return email;
  }

  public Date getHireDate() {
    return hireDate;
  }

  // Setters
  public void setName(String name) {
    this.name = name;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setHireDate(Date hireDate) {
    this.hireDate = hireDate;
  }

  @Override
  public String toString() {
    return "SalesMan{" +
        "id='" + id + '\'' +
        ", name='" + name + '\'' +
        ", phone='" + phone + '\'' +
        ", email='" + email + '\'' +
        ", hireDate=" + hireDate +
        '}';
  }
}
