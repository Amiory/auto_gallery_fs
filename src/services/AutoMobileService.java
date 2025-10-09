package services;

import models.AutoMobile;
import utils.IndexedFileStorage;

import java.util.*;
import java.util.stream.Collectors;

public class AutoMobileService {
  private IndexedFileStorage<AutoMobile> storage;
  private int operationCount = 0;
  private static final int COMPACTION_THRESHOLD = 1000;

  public AutoMobileService() {
    this.storage = new IndexedFileStorage<>("automobiles");
  }

  /**
   * Adds a new automobile to the system
   * 
   * @param automobile The automobile to add
   * @throws IllegalArgumentException if automobile is null or ID already exists
   */
  public void addAutoMobile(AutoMobile automobile) {
    if (automobile == null) {
      throw new IllegalArgumentException("Automobile cannot be null");
    }

    if (automobile.getId() == null || automobile.getId().trim().isEmpty()) {
      throw new IllegalArgumentException("Automobile ID cannot be null or empty");
    }

    // Check if automobile already exists
    if (getAutoMobileById(automobile.getId()) != null) {
      throw new IllegalArgumentException("Automobile with ID " + automobile.getId() + " already exists");
    }

    try {
      storage.create(automobile.getId(), automobile.toFileString());
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add automobile: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves an automobile by its ID
   * 
   * @param id The automobile ID to search for
   * @return AutoMobile object if found, null otherwise
   */
  public AutoMobile getAutoMobileById(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }

    try {
      String data = storage.read(id);
      return data != null ? AutoMobile.fromFileString(data) : null;
    } catch (Exception e) {
      throw new RuntimeException("Failed to get automobile by ID: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves all automobiles in the system
   * 
   * @return List of all automobiles (empty list if no automobiles)
   */
  public List<AutoMobile> getAllAutomobiles() {
    try {
      List<String> records = storage.readAll();
      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get all automobiles: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing automobile
   * 
   * @param id                The ID of the automobile to update
   * @param updatedAutoMobile The updated automobile data
   * @return true if update was successful, false if automobile not found
   * @throws IllegalArgumentException if updatedAutoMobile is null or IDs don't
   *                                  match
   */
  public boolean updateAutoMobile(String id, AutoMobile updatedAutoMobile) {
    if (updatedAutoMobile == null) {
      throw new IllegalArgumentException("Updated automobile cannot be null");
    }

    if (!id.equals(updatedAutoMobile.getId())) {
      throw new IllegalArgumentException(
          "ID in parameter (" + id + ") doesn't match automobile ID (" + updatedAutoMobile.getId() + ")");
    }

    // Verify automobile exists
    if (getAutoMobileById(id) == null) {
      return false;
    }

    try {
      storage.update(id, updatedAutoMobile.toFileString());
      checkCompaction();
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to update automobile: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes an automobile by ID
   * 
   * @param id The ID of the automobile to delete
   * @return true if deletion was successful, false if automobile not found
   */
  public boolean deleteAutoMobile(String id) {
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
      throw new RuntimeException("Failed to delete automobile: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for automobiles by make (case-insensitive partial match)
   * 
   * @param make The make to search for
   * @return List of matching automobiles (empty list if no matches)
   */
  public List<AutoMobile> findByMake(String make) {
    if (make == null || make.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      String searchMake = make.toLowerCase();
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.getMake().toLowerCase().contains(searchMake);
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search automobiles by make: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for automobiles by model (case-insensitive partial match)
   * 
   * @param model The model to search for
   * @return List of matching automobiles (empty list if no matches)
   */
  public List<AutoMobile> findByModel(String model) {
    if (model == null || model.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      String searchModel = model.toLowerCase();
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.getModel().toLowerCase().contains(searchModel);
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search automobiles by model: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for automobiles by year
   * 
   * @param year The year to search for
   * @return List of automobiles from the specified year
   */
  public List<AutoMobile> findByYear(int year) {
    try {
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.getYear() == year;
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search automobiles by year: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for automobiles by year range
   * 
   * @param minYear Minimum year (inclusive)
   * @param maxYear Maximum year (inclusive)
   * @return List of automobiles within the year range
   */
  public List<AutoMobile> findByYearRange(int minYear, int maxYear) {
    try {
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.getYear() >= minYear && automobile.getYear() <= maxYear;
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search automobiles by year range: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for automobiles by price range
   * 
   * @param minPrice Minimum price (inclusive)
   * @param maxPrice Maximum price (inclusive)
   * @return List of automobiles within the price range
   */
  public List<AutoMobile> findByPriceRange(double minPrice, double maxPrice) {
    try {
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.getPrice() >= minPrice && automobile.getPrice() <= maxPrice;
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search automobiles by price range: " + e.getMessage(), e);
    }
  }

  /**
   * Gets all available automobiles
   * 
   * @return List of available automobiles
   */
  public List<AutoMobile> getAvailableAutomobiles() {
    try {
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && automobile.isAvailable();
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get available automobiles: " + e.getMessage(), e);
    }
  }

  /**
   * Gets all sold automobiles
   * 
   * @return List of sold automobiles
   */
  public List<AutoMobile> getSoldAutomobiles() {
    try {
      List<String> records = storage.search(record -> {
        AutoMobile automobile = AutoMobile.fromFileString(record);
        return automobile != null && !automobile.isAvailable();
      });

      return records.stream()
          .map(AutoMobile::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get sold automobiles: " + e.getMessage(), e);
    }
  }

  /**
   * Marks an automobile as sold
   * 
   * @param id The ID of the automobile to mark as sold
   * @return true if successful, false if automobile not found or already sold
   */
  public boolean markAsSold(String id) {
    AutoMobile automobile = getAutoMobileById(id);
    if (automobile == null || !automobile.isAvailable()) {
      return false;
    }

    AutoMobile updated = new AutoMobile(
        automobile.getId(),
        automobile.getMake(),
        automobile.getModel(),
        automobile.getYear(),
        automobile.getPrice(),
        false // Mark as not available (sold)
    );

    return updateAutoMobile(id, updated);
  }

  /**
   * Marks an automobile as available
   * 
   * @param id The ID of the automobile to mark as available
   * @return true if successful, false if automobile not found or already
   *         available
   */
  public boolean markAsAvailable(String id) {
    AutoMobile automobile = getAutoMobileById(id);
    if (automobile == null || automobile.isAvailable()) {
      return false;
    }

    AutoMobile updated = new AutoMobile(
        automobile.getId(),
        automobile.getMake(),
        automobile.getModel(),
        automobile.getYear(),
        automobile.getPrice(),
        true // Mark as available
    );

    return updateAutoMobile(id, updated);
  }

  /**
   * Updates the price of an automobile
   * 
   * @param id       The ID of the automobile
   * @param newPrice The new price
   * @return true if successful, false if automobile not found
   */
  public boolean updatePrice(String id, double newPrice) {
    AutoMobile automobile = getAutoMobileById(id);
    if (automobile == null) {
      return false;
    }

    AutoMobile updated = new AutoMobile(
        automobile.getId(),
        automobile.getMake(),
        automobile.getModel(),
        automobile.getYear(),
        newPrice,
        automobile.isAvailable());

    return updateAutoMobile(id, updated);
  }

  /**
   * Adds multiple automobiles in batch
   * 
   * @param automobiles List of automobiles to add
   */
  public void addAutomobilesBatch(List<AutoMobile> automobiles) {
    if (automobiles == null || automobiles.isEmpty()) {
      return;
    }

    // Validate all automobiles first
    for (AutoMobile automobile : automobiles) {
      if (automobile == null || automobile.getId() == null || automobile.getId().trim().isEmpty()) {
        throw new IllegalArgumentException("Invalid automobile in batch: null or empty ID");
      }
      if (getAutoMobileById(automobile.getId()) != null) {
        throw new IllegalArgumentException("Automobile with ID " + automobile.getId() + " already exists");
      }
    }

    try {
      for (AutoMobile automobile : automobiles) {
        storage.create(automobile.getId(), automobile.toFileString());
      }
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add automobiles batch: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes multiple automobiles in batch
   * 
   * @param ids List of automobile IDs to delete
   * @return Number of successfully deleted automobiles
   */
  public int deleteAutomobilesBatch(List<String> ids) {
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
      throw new RuntimeException("Failed to delete automobiles batch: " + e.getMessage(), e);
    }
  }

  /**
   * Checks if an automobile exists by ID
   * 
   * @param id The automobile ID to check
   * @return true if automobile exists, false otherwise
   */
  public boolean autoMobileExists(String id) {
    return getAutoMobileById(id) != null;
  }

  /**
   * Gets the total number of automobiles in the system
   * 
   * @return Number of automobiles
   */
  public int getAutomobileCount() {
    return storage.size();
  }

  /**
   * Gets the number of available automobiles
   * 
   * @return Number of available automobiles
   */
  public int getAvailableCount() {
    return getAvailableAutomobiles().size();
  }

  /**
   * Gets the number of sold automobiles
   * 
   * @return Number of sold automobiles
   */
  public int getSoldCount() {
    return getSoldAutomobiles().size();
  }

  /**
   * Gets all automobile IDs in the system
   * 
   * @return Set of all automobile IDs
   */
  public Set<String> getAllAutoMobileIds() {
    return storage.getAllIds();
  }

  /**
   * Gets the total value of all automobiles in inventory
   * 
   * @return Total value of all automobiles
   */
  public double getTotalInventoryValue() {
    List<AutoMobile> automobiles = getAllAutomobiles();
    double total = 0.0;
    for (AutoMobile auto : automobiles) {
      total += auto.getPrice();
    }
    return total;
  }

  /**
   * Gets the average price of all automobiles
   * 
   * @return Average price, or 0 if no automobiles
   */
  public double getAveragePrice() {
    List<AutoMobile> automobiles = getAllAutomobiles();
    if (automobiles.isEmpty()) {
      return 0.0;
    }
    return getTotalInventoryValue() / automobiles.size();
  }

  /**
   * Gets the most expensive automobile
   * 
   * @return Most expensive AutoMobile, or null if no automobiles
   */
  public AutoMobile getMostExpensive() {
    List<AutoMobile> automobiles = getAllAutomobiles();
    if (automobiles.isEmpty()) {
      return null;
    }

    AutoMobile mostExpensive = automobiles.get(0);
    for (AutoMobile auto : automobiles) {
      if (auto.getPrice() > mostExpensive.getPrice()) {
        mostExpensive = auto;
      }
    }
    return mostExpensive;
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
      System.err.println("Error closing automobile service: " + e.getMessage());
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