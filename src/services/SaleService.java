package services;

import models.Sale;
import utils.IndexedFileStorage;

import java.util.*;
import java.util.stream.Collectors;

public class SaleService {
  private IndexedFileStorage<Sale> storage;
  private int operationCount = 0;
  private static final int COMPACTION_THRESHOLD = 1000;

  public SaleService() {
    this.storage = new IndexedFileStorage<>("sales");
  }

  /**
   * Records a new sale in the system
   * 
   * @param sale The sale to record
   * @throws IllegalArgumentException if sale is null or ID already exists
   */
  public void addSale(Sale sale) {
    if (sale == null) {
      throw new IllegalArgumentException("Sale cannot be null");
    }

    if (sale.getId() == null || sale.getId().trim().isEmpty()) {
      throw new IllegalArgumentException("Sale ID cannot be null or empty");
    }

    // Check if sale already exists
    if (getSaleById(sale.getId()) != null) {
      throw new IllegalArgumentException("Sale with ID " + sale.getId() + " already exists");
    }

    try {
      storage.create(sale.getId(), sale.toFileString());
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add sale: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves a sale by its ID
   * 
   * @param id The sale ID to search for
   * @return Sale object if found, null otherwise
   */
  public Sale getSaleById(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }

    try {
      String data = storage.read(id);
      return data != null ? Sale.fromFileString(data) : null;
    } catch (Exception e) {
      throw new RuntimeException("Failed to get sale by ID: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves all sales in the system
   * 
   * @return List of all sales (empty list if no sales)
   */
  public List<Sale> getAllSales() {
    try {
      List<String> records = storage.readAll();
      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get all sales: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing sale
   * 
   * @param id          The ID of the sale to update
   * @param updatedSale The updated sale data
   * @return true if update was successful, false if sale not found
   * @throws IllegalArgumentException if updatedSale is null or IDs don't match
   */
  public boolean updateSale(String id, Sale updatedSale) {
    if (updatedSale == null) {
      throw new IllegalArgumentException("Updated sale cannot be null");
    }

    if (!id.equals(updatedSale.getId())) {
      throw new IllegalArgumentException(
          "ID in parameter (" + id + ") doesn't match sale ID (" + updatedSale.getId() + ")");
    }

    // Verify sale exists
    if (getSaleById(id) == null) {
      return false;
    }

    try {
      storage.update(id, updatedSale.toFileString());
      checkCompaction();
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to update sale: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes a sale by ID
   * 
   * @param id The ID of the sale to delete
   * @return true if deletion was successful, false if sale not found
   */
  public boolean deleteSale(String id) {
    if (id == null || id.trim().isEmpty()) {
      return false;
    }

    try {
      boolean result = storage.delete(id);
      if (result) {
        checkCompaction();
      }
      return result;
    } catch (Exception e) {
      throw new RuntimeException("Failed to delete sale: " + e.getMessage(), e);
    }
  }

  /**
   * Finds all sales for a specific automobile
   * 
   * @param automobileId The automobile ID
   * @return List of sales for the automobile
   */
  public List<Sale> findByAutomobileId(String automobileId) {
    if (automobileId == null || automobileId.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      List<String> records = storage.search(record -> {
        Sale sale = Sale.fromFileString(record);
        return sale != null && sale.getAutomobileId().equals(automobileId);
      });

      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to find sales by automobile: " + e.getMessage(), e);
    }
  }

  /**
   * Finds all sales for a specific customer
   * 
   * @param customerId The customer ID
   * @return List of sales for the customer
   */
  public List<Sale> findByCustomerId(String customerId) {
    if (customerId == null || customerId.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      List<String> records = storage.search(record -> {
        Sale sale = Sale.fromFileString(record);
        return sale != null && sale.getCustomerId().equals(customerId);
      });

      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to find sales by customer: " + e.getMessage(), e);
    }
  }

  /**
   * Finds all sales for a specific salesman
   * 
   * @param salesmanId The salesman ID
   * @return List of sales for the salesman
   */
  public List<Sale> findBySalesmanId(String salesmanId) {
    if (salesmanId == null || salesmanId.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      List<String> records = storage.search(record -> {
        Sale sale = Sale.fromFileString(record);
        return sale != null && sale.getSalesmanId().equals(salesmanId);
      });

      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to find sales by salesman: " + e.getMessage(), e);
    }
  }

  /**
   * Finds sales within a date range
   * 
   * @param startDate Start date (inclusive)
   * @param endDate   End date (inclusive)
   * @return List of sales within the date range
   */
  public List<Sale> findByDateRange(Date startDate, Date endDate) {
    if (startDate == null || endDate == null) {
      return new ArrayList<>();
    }

    try {
      List<String> records = storage.search(record -> {
        Sale sale = Sale.fromFileString(record);
        if (sale == null)
          return false;
        Date saleDate = sale.getSaleDate();
        return !saleDate.before(startDate) && !saleDate.after(endDate);
      });

      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to find sales by date range: " + e.getMessage(), e);
    }
  }

  /**
   * Finds sales by price range
   * 
   * @param minPrice Minimum sale price (inclusive)
   * @param maxPrice Maximum sale price (inclusive)
   * @return List of sales within the price range
   */
  public List<Sale> findByPriceRange(double minPrice, double maxPrice) {
    try {
      List<String> records = storage.search(record -> {
        Sale sale = Sale.fromFileString(record);
        return sale != null && sale.getSalePrice() >= minPrice && sale.getSalePrice() <= maxPrice;
      });

      return records.stream()
          .map(Sale::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to find sales by price range: " + e.getMessage(), e);
    }
  }

  /**
   * Gets total sales revenue
   * 
   * @return Total revenue from all sales
   */
  public double getTotalRevenue() {
    List<Sale> sales = getAllSales();
    double total = 0.0;
    for (Sale sale : sales) {
      total += sale.getSalePrice();
    }
    return total;
  }

  /**
   * Gets total commission paid
   * 
   * @return Total commission paid to salesmen
   */
  public double getTotalCommission() {
    List<Sale> sales = getAllSales();
    double total = 0.0;
    for (Sale sale : sales) {
      total += sale.getCommissionAmount();
    }
    return total;
  }

  /**
   * Gets average sale price
   * 
   * @return Average sale price, or 0 if no sales
   */
  public double getAverageSalePrice() {
    List<Sale> sales = getAllSales();
    if (sales.isEmpty()) {
      return 0.0;
    }
    return getTotalRevenue() / sales.size();
  }

  /**
   * Gets sales count by salesman
   * 
   * @return Map of salesman ID to number of sales
   */
  public Map<String, Integer> getSalesCountBySalesman() {
    List<Sale> sales = getAllSales();
    Map<String, Integer> countMap = new HashMap<>();

    for (Sale sale : sales) {
      String salesmanId = sale.getSalesmanId();
      countMap.put(salesmanId, countMap.getOrDefault(salesmanId, 0) + 1);
    }

    return countMap;
  }

  /**
   * Gets revenue by salesman
   * 
   * @return Map of salesman ID to total revenue
   */
  public Map<String, Double> getRevenueBySalesman() {
    List<Sale> sales = getAllSales();
    Map<String, Double> revenueMap = new HashMap<>();

    for (Sale sale : sales) {
      String salesmanId = sale.getSalesmanId();
      revenueMap.put(salesmanId, revenueMap.getOrDefault(salesmanId, 0.0) + sale.getSalePrice());
    }

    return revenueMap;
  }

  /**
   * Gets commission by salesman
   * 
   * @return Map of salesman ID to total commission
   */
  public Map<String, Double> getCommissionBySalesman() {
    List<Sale> sales = getAllSales();
    Map<String, Double> commissionMap = new HashMap<>();

    for (Sale sale : sales) {
      String salesmanId = sale.getSalesmanId();
      commissionMap.put(salesmanId, commissionMap.getOrDefault(salesmanId, 0.0) + sale.getCommissionAmount());
    }

    return commissionMap;
  }

  /**
   * Gets top performing salesman by revenue
   * 
   * @return Salesman ID with highest revenue, or null if no sales
   */
  public String getTopSalesmanByRevenue() {
    Map<String, Double> revenueMap = getRevenueBySalesman();
    return revenueMap.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(Map.Entry::getKey)
        .orElse(null);
  }

  /**
   * Gets monthly sales report
   * 
   * @param year  The year for the report
   * @param month The month for the report (1-12)
   * @return List of sales for the specified month
   */
  public List<Sale> getMonthlySales(int year, int month) {
    Calendar startCal = Calendar.getInstance();
    startCal.set(year, month - 1, 1, 0, 0, 0);
    startCal.set(Calendar.MILLISECOND, 0);

    Calendar endCal = Calendar.getInstance();
    endCal.set(year, month - 1, startCal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
    endCal.set(Calendar.MILLISECOND, 999);

    return findByDateRange(startCal.getTime(), endCal.getTime());
  }

  /**
   * Adds multiple sales in batch
   * 
   * @param sales List of sales to add
   */
  public void addSalesBatch(List<Sale> sales) {
    if (sales == null || sales.isEmpty()) {
      return;
    }

    // Validate all sales first
    for (Sale sale : sales) {
      if (sale == null || sale.getId() == null || sale.getId().trim().isEmpty()) {
        throw new IllegalArgumentException("Invalid sale in batch: null or empty ID");
      }
      if (getSaleById(sale.getId()) != null) {
        throw new IllegalArgumentException("Sale with ID " + sale.getId() + " already exists");
      }
    }

    try {
      for (Sale sale : sales) {
        storage.create(sale.getId(), sale.toFileString());
      }
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add sales batch: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes multiple sales in batch
   * 
   * @param ids List of sale IDs to delete
   * @return Number of successfully deleted sales
   */
  public int deleteSalesBatch(List<String> ids) {
    if (ids == null || ids.isEmpty()) {
      return 0;
    }

    int deletedCount = 0;
    try {
      for (String id : ids) {
        if (storage.delete(id)) {
          deletedCount++;
        }
      }
      if (deletedCount > 0) {
        checkCompaction();
      }
      return deletedCount;
    } catch (Exception e) {
      throw new RuntimeException("Failed to delete sales batch: " + e.getMessage(), e);
    }
  }

  /**
   * Checks if a sale exists by ID
   * 
   * @param id The sale ID to check
   * @return true if sale exists, false otherwise
   */
  public boolean saleExists(String id) {
    return getSaleById(id) != null;
  }

  /**
   * Gets the total number of sales in the system
   * 
   * @return Number of sales
   */
  public int getSaleCount() {
    return storage.size();
  }

  /**
   * Gets all sale IDs in the system
   * 
   * @return Set of all sale IDs
   */
  public Set<String> getAllSaleIds() {
    return storage.getAllIds();
  }

  /**
   * Performs compaction to optimize storage
   * Call this manually if needed, otherwise it runs automatically
   */
  public void compact() {
    try {
      storage.compact();
      operationCount = 0;
    } catch (Exception e) {
      throw new RuntimeException("Compaction failed: " + e.getMessage(), e);
    }
  }

  /**
   * Closes the storage and releases resources
   * Call this when shutting down the application
   */
  public void close() {
    try {
      storage.close();
    } catch (Exception e) {
      System.err.println("Error closing sale service: " + e.getMessage());
    }
  }

  // PRIVATE METHODS

  /**
   * Checks if compaction is needed based on operation count
   * Runs compaction in background thread if threshold is reached
   */
  private void checkCompaction() {
    operationCount++;
    if (operationCount >= COMPACTION_THRESHOLD) {
      // Run compaction in background to avoid blocking
      new Thread(this::compact).start();
    }
  }
}