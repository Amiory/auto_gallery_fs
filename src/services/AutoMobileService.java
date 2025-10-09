package services;

import models.AutoMobile;
import utils.FileStorage;

import java.util.ArrayList;
import java.util.List;

public class AutoMobileService {
  private final List<AutoMobile> automobiles;
  private final FileStorage<AutoMobile> storage;

  public AutoMobileService() {
    this.storage = new FileStorage<>("data/AutoMobile.dat");
    this.automobiles = new ArrayList<>(storage.load());
  }

  // Add automobile
  public void addAutoMobile(AutoMobile auto) {
    if (auto.getMake() == null || auto.getMake().isBlank()) {
      throw new IllegalArgumentException("AutoMobile make cannot be empty.");
    }
    automobiles.add(auto);
    storage.save(automobiles);
  }

  // Get all
  public List<AutoMobile> getAllAutoMobiles() {
    return new ArrayList<>(automobiles);
  }

  // Get by ID
  public AutoMobile getAutoMobileById(String id) {
    return automobiles.stream()
        .filter(a -> a.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("AutoMobile not found with ID: " + id));
  }

  // Update
  public void updateAutoMobile(String id, String newMake, String newModel, Integer newYear, Double newPrice,
      String newStatus) {
    AutoMobile auto = getAutoMobileById(id);

    if (newMake != null && !newMake.isBlank())
      auto.setMake(newMake);
    if (newModel != null && !newModel.isBlank())
      auto.setModel(newModel);
    if (newYear != null)
      auto.setYear(newYear);
    if (newPrice != null)
      auto.setPrice(newPrice);
    if (newStatus != null && !newStatus.isBlank())
      auto.setStatus(newStatus);

    storage.save(automobiles);
  }

  // Delete
  public void deleteAutoMobile(String id) {
    boolean removed = automobiles.removeIf(a -> a.getId().equals(id));
    if (!removed) {
      throw new IllegalArgumentException("Cannot delete. AutoMobile not found with ID: " + id);
    }
    storage.save(automobiles);
  }
}
