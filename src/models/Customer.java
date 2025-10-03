package models;

import utils.Validator;

import java.io.Serializable;
import java.util.UUID;

public class Customer implements Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private String name;
  private String phone;
  private String email;
  private String address;

  public Customer(String name, String phone, String email, String address) {
    Validator.requireNonBlank(name, "Name");
    Validator.requireValidPhone(phone, "Phone");
    Validator.requireNonBlank(email, "Email");
    Validator.requireNonBlank(address, "Address");

    this.id = UUID.randomUUID().toString();
    this.name = name;
    this.phone = phone;
    this.email = email;
    this.address = address;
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

  public String getAddress() {
    return address;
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

  public void setAddress(String address) {
    this.address = address;
  }

  @Override
  public String toString() {
    return "Customer{" +
        "id='" + id + '\'' +
        ", name='" + name + '\'' +
        ", phone='" + phone + '\'' +
        ", email='" + email + '\'' +
        ", address='" + address + '\'' +
        '}';
  }
}
