package services;

import models.SalesMan;
import utils.IndexedFileStorage;

import java.util.*;
import java.util.stream.Collectors;

public class SalesManService {
  private IndexedFileStorage<SalesMan> storage;
  private int operationCount = 0;
  private static final int COMPACTION_THRESHOLD = 1000;

  public SalesManService() {
    this.storage = new IndexedFileStorage<>("salesmen");
  }

  /**
   * Adds a new salesman to the system
   * 
   * @param salesman The salesman to add
   * @throws IllegalArgumentException if salesman is null or ID already exists
   */
  public void addSalesMan(SalesMan salesman) {
    if (salesman == null) {
      throw new IllegalArgumentException("Salesman cannot be null");
    }

    if (salesman.getId() == null || salesman.getId().trim().isEmpty()) {
      throw new IllegalArgumentException("Salesman ID cannot be null or empty");
    }

    // Check if salesman already exists
    if (getSalesManById(salesman.getId()) != null) {
      throw new IllegalArgumentException("Salesman with ID " + salesman.getId() + " already exists");
    }

    try {
      storage.create(salesman.getId(), salesman.toFileString());
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add salesman: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves a salesman by their ID
   * 
   * @param id The salesman ID to search for
   * @return SalesMan object if found, null otherwise
   */
  public SalesMan getSalesManById(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }

    try {
      String data = storage.read(id);
      return data != null ? SalesMan.fromFileString(data) : null;
    } catch (Exception e) {
      throw new RuntimeException("Failed to get salesman by ID: " + e.getMessage(), e);
    }
  }

  /**
   * Retrieves all salesmen in the system
   * 
   * @return List of all salesmen (empty list if no salesmen)
   */
  public List<SalesMan> getAllSalesMen() {
    try {
      List<String> records = storage.readAll();
      return records.stream()
          .map(SalesMan::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to get all salesmen: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing salesman
   * 
   * @param id              The ID of the salesman to update
   * @param updatedSalesMan The updated salesman data
   * @return true if update was successful, false if salesman not found
   * @throws IllegalArgumentException if updatedSalesMan is null or IDs don't
   *                                  match
   */
  public boolean updateSalesMan(String id, SalesMan updatedSalesMan) {
    if (updatedSalesMan == null) {
      throw new IllegalArgumentException("Updated salesman cannot be null");
    }

    if (!id.equals(updatedSalesMan.getId())) {
      throw new IllegalArgumentException(
          "ID in parameter (" + id + ") doesn't match salesman ID (" + updatedSalesMan.getId() + ")");
    }

    // Verify salesman exists
    if (getSalesManById(id) == null) {
      return false;
    }

    try {
      storage.update(id, updatedSalesMan.toFileString());
      checkCompaction();
      return true;
    } catch (Exception e) {
      throw new RuntimeException("Failed to update salesman: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes a salesman by ID
   * 
   * @param id The ID of the salesman to delete
   * @return true if deletion was successful, false if salesman not found
   */
  public boolean deleteSalesMan(String id) {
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
      throw new RuntimeException("Failed to delete salesman: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for salesmen by name (case-insensitive partial match)
   * 
   * @param name The name to search for
   * @return List of matching salesmen (empty list if no matches)
   */
  public List<SalesMan> findByName(String name) {
    if (name == null || name.trim().isEmpty()) {
      return new ArrayList<>();
    }

    try {
      String searchName = name.toLowerCase();
      List<String> records = storage.search(record -> {
        SalesMan salesman = SalesMan.fromFileString(record);
        return salesman != null && salesman.getName().toLowerCase().contains(searchName);
      });

      return records.stream()
          .map(SalesMan::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search salesmen by name: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for salesmen by email (case-insensitive exact match)
   * 
   * @param email The email to search for
   * @return SalesMan with matching email, null if not found
   */
  public SalesMan findByEmail(String email) {
    if (email == null || email.trim().isEmpty()) {
      return null;
    }

    try {
      String searchEmail = email.toLowerCase();
      List<String> records = storage.search(record -> {
        SalesMan salesman = SalesMan.fromFileString(record);
        return salesman != null && salesman.getEmail().toLowerCase().equals(searchEmail);
      });

      return records.isEmpty() ? null : SalesMan.fromFileString(records.get(0));
    } catch (Exception e) {
      throw new RuntimeException("Failed to find salesman by email: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for salesmen by commission rate range
   * 
   * @param minCommission Minimum commission rate (inclusive)
   * @param maxCommission Maximum commission rate (inclusive)
   * @return List of salesmen within the commission range
   */
  public List<SalesMan> findByCommissionRange(double minCommission, double maxCommission) {
    try {
      List<String> records = storage.search(record -> {
        SalesMan salesman = SalesMan.fromFileString(record);
        return salesman != null && salesman.getCommission() >= minCommission
            && salesman.getCommission() <= maxCommission;
      });

      return records.stream()
          .map(SalesMan::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search salesmen by commission range: " + e.getMessage(), e);
    }
  }

  /**
   * Searches for salesmen with commission rate above a threshold
   * 
   * @param minCommission Minimum commission rate
   * @return List of salesmen with commission >= minCommission
   */
  public List<SalesMan> findByMinCommission(double minCommission) {
    try {
      List<String> records = storage.search(record -> {
        SalesMan salesman = SalesMan.fromFileString(record);
        return salesman != null && salesman.getCommission() >= minCommission;
      });

      return records.stream()
          .map(SalesMan::fromFileString)
          .filter(Objects::nonNull)
          .collect(Collectors.toList());
    } catch (Exception e) {
      throw new RuntimeException("Failed to search salesmen by minimum commission: " + e.getMessage(), e);
    }
  }

  /**
   * Adds multiple salesmen in batch
   * 
   * @param salesmen List of salesmen to add
   */
  public void addSalesMenBatch(List<SalesMan> salesmen) {
    if (salesmen == null || salesmen.isEmpty()) {
      return;
    }

    // Validate all salesmen first
    for (SalesMan salesman : salesmen) {
      if (salesman == null || salesman.getId() == null || salesman.getId().trim().isEmpty()) {
        throw new IllegalArgumentException("Invalid salesman in batch: null or empty ID");
      }
      if (getSalesManById(salesman.getId()) != null) {
        throw new IllegalArgumentException("Salesman with ID " + salesman.getId() + " already exists");
      }
    }

    try {
      for (SalesMan salesman : salesmen) {
        storage.create(salesman.getId(), salesman.toFileString());
      }
      checkCompaction();
    } catch (Exception e) {
      throw new RuntimeException("Failed to add salesmen batch: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes multiple salesmen in batch
   * 
   * @param ids List of salesman IDs to delete
   * @return Number of successfully deleted salesmen
   */
  public int deleteSalesMenBatch(List<String> ids) {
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
      throw new RuntimeException("Failed to delete salesmen batch: " + e.getMessage(), e);
    }
  }

  /**
   * Checks if a salesman exists by ID
   * 
   * @param id The salesman ID to check
   * @return true if salesman exists, false otherwise
   */
  public boolean salesManExists(String id) {
    return getSalesManById(id) != null;
  }

  /**
   * Gets the total number of salesmen in the system
   * 
   * @return Number of salesmen
   */
  public int getSalesMenCount() {
    return storage.size();
  }

  /**
   * Gets all salesman IDs in the system
   * 
   * @return Set of all salesman IDs
   */
  public Set<String> getAllSalesManIds() {
    return storage.getAllIds();
  }

  /**
   * Gets the average commission rate of all salesmen
   * 
   * @return Average commission rate, or 0 if no salesmen
   */
  public double getAverageCommission() {
    List<SalesMan> salesmen = getAllSalesMen();
    if (salesmen.isEmpty()) {
      return 0.0;
    }

    double total = 0.0;
    for (SalesMan salesman : salesmen) {
      total += salesman.getCommission();
    }
    return total / salesmen.size();
  }

  /**
   * Gets the salesman with the highest commission rate
   * 
   * @return SalesMan with highest commission, or null if no salesmen
   */
  public SalesMan getTopPerformer() {
    List<SalesMan> salesmen = getAllSalesMen();
    if (salesmen.isEmpty()) {
      return null;
    }

    SalesMan topPerformer = salesmen.get(0);
    for (SalesMan salesman : salesmen) {
      if (salesman.getCommission() > topPerformer.getCommission()) {
        topPerformer = salesman;
      }
    }
    return topPerformer;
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
      System.err.println("Error closing salesman service: " + e.getMessage());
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