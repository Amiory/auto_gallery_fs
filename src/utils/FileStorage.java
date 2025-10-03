package utils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorage<T> {
  private final String filename;

  public FileStorage(String filename) {
    this.filename = filename;
  }

  // Save list to binary file
  public void save(List<T> data) {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
      oos.writeObject(data);
    } catch (IOException e) {
      throw new RuntimeException("Error saving data to file: " + filename, e);
    }
  }

  // Load list from binary file
  @SuppressWarnings("unchecked")
  public List<T> load() {
    File file = new File(filename);
    if (!file.exists())
      return new ArrayList<>();

    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
      return (List<T>) ois.readObject();
    } catch (IOException | ClassNotFoundException e) {
      throw new RuntimeException("Error loading data from file: " + filename, e);
    }
  }
}
