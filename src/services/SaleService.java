package services;

import models.Sale;
import utils.FileStorage;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SaleService {
  private final List<Sale> sales;
  private final FileStorage<Sale> storage;

  public SaleService() {
    this.storage = new FileStorage<>("data/Sale.dat");
    this.sales = new ArrayList<>(storage.load());
  }

  // Add sale
  public void addSale(Sale sale) {
    if (sale.getAutoMobileId() == null || sale.getAutoMobileId().isBlank()) {
      throw new IllegalArgumentException("AutoMobile ID cannot be empty.");
    }
    if (sale.getCustomerId() == null || sale.getCustomerId().isBlank()) {
      throw new IllegalArgumentException("Customer ID cannot be empty.");
    }
    if (sale.getSalesManId() == null || sale.getSalesManId().isBlank()) {
      throw new IllegalArgumentException("SalesMan ID cannot be empty.");
    }
    if (sale.getFinalPrice() < 0) {
      throw new IllegalArgumentException("Final price cannot be negative.");
    }
    if (sale.getDate() == null) {
      sale.setDate(new Date());
    }

    sales.add(sale);
    storage.save(sales);
  }

  // Get all sales
  public List<Sale> getAllSales() {
    return new ArrayList<>(sales);
  }

  // Get sale by ID
  public Sale getSaleById(String id) {
    return sales.stream()
        .filter(s -> s.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Sale not found with ID: " + id));
  }

  // Update sale
  public void updateSale(String id, String newAutoMobileId, String newCustomerId, String newSalesManId, Date newDate,
      Double newFinalPrice) {
    Sale sale = getSaleById(id);

    if (newAutoMobileId != null && !newAutoMobileId.isBlank())
      sale.setAutoMobileId(newAutoMobileId);
    if (newCustomerId != null && !newCustomerId.isBlank())
      sale.setCustomerId(newCustomerId);
    if (newSalesManId != null && !newSalesManId.isBlank())
      sale.setSalesManId(newSalesManId);
    if (newDate != null)
      sale.setDate(newDate);
    if (newFinalPrice != null) {
      if (newFinalPrice < 0)
        throw new IllegalArgumentException("Final price cannot be negative.");
      sale.setFinalPrice(newFinalPrice);
    }

    storage.save(sales);
  }

  // Delete sale
  public void deleteSale(String id) {
    boolean removed = sales.removeIf(s -> s.getId().equals(id));
    if (!removed) {
      throw new IllegalArgumentException("Cannot delete. Sale not found with ID: " + id);
    }
    storage.save(sales);
  }
}
