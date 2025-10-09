package utils;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class IndexedFileStorage<T> {
  private final String dataFile;
  private final String indexFile;
  private final Map<String, Long> index = new ConcurrentHashMap<>();
  private RandomAccessFile dataRAF;
  private int operationCount = 0;
  private static final int INDEX_SAVE_FREQUENCY = 100;
  private static final String DELETED_MARKER = "DELETED";

  public IndexedFileStorage(String baseName) {
    this.dataFile = "data/" + baseName + ".dat";
    this.indexFile = "data/" + baseName + ".idx";
    new File("data").mkdirs();
    loadIndex();
  }

  // CREATE - Simply append to data file and update index
  public void create(String id, String data) throws IOException {
    ensureFileOpen("rw");

    long position = dataRAF.length();
    dataRAF.seek(position);

    // Simple format: just write the data + newline
    dataRAF.writeBytes(data + "\n");
    index.put(id, position);

    checkPeriodicSave();
  }

  // READ - Use index to find record quickly
  public String read(String id) throws IOException {
    Long position = index.get(id);
    if (position == null)
      return null;

    ensureFileOpen("r");
    dataRAF.seek(position);

    // Simply read the line
    return dataRAF.readLine();
  }

  // UPDATE - Mark old as deleted, add new version at the end
  public void update(String id, String newData) throws IOException {
    Long oldPosition = index.get(id);
    if (oldPosition != null) {
      // Mark old record as deleted
      markAsDeleted(oldPosition);
    }

    // Create new record at the end (this updates the index to new position)
    create(id, newData);
  }

  // DELETE - Mark record as deleted
  public boolean delete(String id) throws IOException {
    Long position = index.get(id);
    if (position != null) {
      markAsDeleted(position);
      index.remove(id);
      checkPeriodicSave();
      return true;
    }
    return false;
  }

  // READ ALL - Only read active records using index
  public List<String> readAll() throws IOException {
    List<String> records = new ArrayList<>();
    for (String id : index.keySet()) {
      String record = read(id);
      if (record != null && !record.startsWith(DELETED_MARKER)) {
        records.add(record);
      }
    }
    return records;
  }

  // SEARCH - Scan all records that match predicate
  public List<String> search(java.util.function.Predicate<String> predicate) throws IOException {
    List<String> results = new ArrayList<>();
    for (String id : index.keySet()) {
      String record = read(id);
      if (record != null && !record.startsWith(DELETED_MARKER) && predicate.test(record)) {
        results.add(record);
      }
    }
    return results;
  }

  // COMPACTION - Remove deleted records and rebuild files
  public void compact() throws IOException {
    if (dataRAF != null) {
      dataRAF.close();
    }

    List<String> activeRecords = readAll();

    // Create new compacted files
    File oldDataFile = new File(dataFile);
    File newDataFile = new File(dataFile + ".new");
    File newIndexFile = new File(indexFile + ".new");

    // Create the new index map
    Map<String, Long> newIndex = new ConcurrentHashMap<>();

    // Write all active records to new file
    try (PrintWriter writer = new PrintWriter(new FileWriter(newDataFile))) {
      long position = 0;

      for (String record : activeRecords) {
        writer.println(record);
        // Extract ID from the record (first field before |)
        String id = record.split("\\|")[0];
        newIndex.put(id, position);

        // Update position for next record
        // Each record takes: record length + newline character
        position += record.length() + System.lineSeparator().length();
      }
    }

    // Save new index
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(newIndexFile))) {
      oos.writeObject(newIndex);
    }

    // Replace old files with new ones
    if (oldDataFile.exists()) {
      oldDataFile.delete();
    }
    File oldIndexFile = new File(indexFile);
    if (oldIndexFile.exists()) {
      oldIndexFile.delete();
    }
    newDataFile.renameTo(oldDataFile);
    newIndexFile.renameTo(oldIndexFile);

    // Reload with the new files
    loadIndex();
    dataRAF = new RandomAccessFile(dataFile, "rw");
    operationCount = 0;
  }

  // PRIVATE HELPER METHODS

  private void ensureFileOpen(String mode) throws IOException {
    if (dataRAF == null) {
      dataRAF = new RandomAccessFile(dataFile, mode);
    }
  }

  private void markAsDeleted(long position) throws IOException {
    ensureFileOpen("rw");
    dataRAF.seek(position);

    // Read the current line to get its length
    String currentLine = dataRAF.readLine();
    if (currentLine == null)
      return;

    // Go back to the beginning of this record
    dataRAF.seek(position);

    // Write "DELETED" followed by spaces to maintain the same line length
    // This ensures the file structure remains intact
    String deletedMarker = DELETED_MARKER;
    int padding = currentLine.length() - deletedMarker.length();

    if (padding >= 0) {
      // If "DELETED" is shorter, pad with spaces
      dataRAF.writeBytes(deletedMarker);
      for (int i = 0; i < padding; i++) {
        dataRAF.writeByte(' ');
      }
    } else {
      // If "DELETED" is longer (shouldn't happen), truncate it
      dataRAF.writeBytes(deletedMarker.substring(0, currentLine.length()));
    }
  }

  private void checkPeriodicSave() {
    operationCount++;
    if (operationCount % INDEX_SAVE_FREQUENCY == 0) {
      saveIndex();
    }
  }

  @SuppressWarnings("unchecked")
  private void loadIndex() {
    index.clear();
    File file = new File(indexFile);
    if (file.exists()) {
      try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
        Map<String, Long> loadedIndex = (Map<String, Long>) ois.readObject();
        index.putAll(loadedIndex);
      } catch (Exception e) {
        System.out.println("Error loading index, rebuilding...");
        rebuildIndex();
      }
    } else {
      rebuildIndex();
    }
  }

  private void saveIndex() {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(indexFile))) {
      oos.writeObject(new ConcurrentHashMap<>(index));
    } catch (IOException e) {
      System.out.println("Error saving index: " + e.getMessage());
    }
  }

  private void rebuildIndex() {
    index.clear();
    File file = new File(dataFile);
    if (!file.exists())
      return;

    try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
      long position = 0;
      String line;

      while ((line = raf.readLine()) != null) {
        // Only index non-deleted records
        if (!line.startsWith(DELETED_MARKER)) {
          try {
            String id = line.split("\\|")[0];
            index.put(id, position);
          } catch (Exception e) {
            // Skip malformed records
            System.out.println("Skipping malformed record: " + line);
          }
        }
        // Update position for next record
        position = raf.getFilePointer();
      }
    } catch (IOException e) {
      System.out.println("Error rebuilding index: " + e.getMessage());
    }
    saveIndex();
  }

  public void close() throws IOException {
    saveIndex();
    if (dataRAF != null) {
      dataRAF.close();
    }
  }

  public int size() {
    return index.size();
  }

  public Set<String> getAllIds() {
    return new HashSet<>(index.keySet());
  }
}