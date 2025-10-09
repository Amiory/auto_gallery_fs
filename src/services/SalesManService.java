package services;

import models.SalesMan;
import utils.FileStorage;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SalesManService {
  private final List<SalesMan> salesMen;
  private final FileStorage<SalesMan> storage;

  public SalesManService() {
    this.storage = new FileStorage<>("data/SalesMan.dat");
    this.salesMen = new ArrayList<>(storage.load());
  }

  // Add salesman
  public void addSalesMan(SalesMan s) {
    if (s.getName() == null || s.getName().isBlank()) {
      throw new IllegalArgumentException("SalesMan name cannot be empty.");
    }
    salesMen.add(s);
    storage.save(salesMen);
  }

  // Get all
  public List<SalesMan> getAllSalesMen() {
    return new ArrayList<>(salesMen);
  }

  // Get by ID
  public SalesMan getSalesManById(String id) {
    return salesMen.stream()
        .filter(s -> s.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("SalesMan not found with ID: " + id));
  }

  // Update
  public void updateSalesMan(String id, String newName, String newPhone, String newEmail, Date newHireDate) {
    SalesMan s = getSalesManById(id);

    if (newName != null && !newName.isBlank())
      s.setName(newName);
    if (newPhone != null && !newPhone.isBlank())
      s.setPhone(newPhone);
    if (newEmail != null && !newEmail.isBlank())
      s.setEmail(newEmail);
    if (newHireDate != null)
      s.setHireDate(newHireDate);

    storage.save(salesMen);
  }

  // Delete
  public void deleteSalesMan(String id) {
    boolean removed = salesMen.removeIf(s -> s.getId().equals(id));
    if (!removed) {
      throw new IllegalArgumentException("Cannot delete. SalesMan not found with ID: " + id);
    }
    storage.save(salesMen);
  }
}
