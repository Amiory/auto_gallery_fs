package utils;

import java.util.List;
import java.util.function.Function;

public class SelectUtils {

  public static <T> T selectFromList(List<T> items, String label, Function<T, String> labelExtractor) {
    if (items.isEmpty()) {
      throw new IllegalArgumentException("No " + label + "s available.");
    }

    System.out.println("\nSelect a " + label + ":");
    for (int i = 0; i < items.size(); i++) {
      System.out.println((i + 1) + ". " + labelExtractor.apply(items.get(i)));
    }

    int choice;
    while (true) {
      String input = InputUtils.safeReadLine("Enter number: ");
      try {
        choice = Integer.parseInt(input);
        if (choice >= 1 && choice <= items.size())
          break;
        else
          System.out.println("Invalid number. Try again.");
      } catch (NumberFormatException e) {
        System.out.println("Please enter a valid number.");
      }
    }

    return items.get(choice - 1);
  }

  public static <T> T selectOptionalFromList(List<T> items, String label, Function<T, String> labelExtractor) {
    if (items.isEmpty()) {
      System.out.println("No " + label + "s available. Skipping selection.");
      return null;
    }

    System.out.println("\nSelect a " + label + " (or 0 to skip):");
    for (int i = 0; i < items.size(); i++) {
      System.out.println((i + 1) + ". " + labelExtractor.apply(items.get(i)));
    }

    int choice;
    while (true) {
      String input = InputUtils.safeReadLine("Enter number: ");
      if (input.isBlank() || input.equals("0"))
        return null;
      try {
        choice = Integer.parseInt(input);
        if (choice >= 1 && choice <= items.size())
          break;
        else
          System.out.println("Invalid number. Try again.");
      } catch (NumberFormatException e) {
        System.out.println("Please enter a valid number.");
      }
    }

    return items.get(choice - 1);
  }

  /**
   * Validates that a list is not empty and throws an exception if it is
   * Useful for enforcing that related records must exist
   */
  public static <T> void validateRequiredList(List<T> items, String entityName) {
    if (items.isEmpty()) {
      throw new IllegalStateException("Cannot proceed: No " + entityName + "s exist in the system. " +
          "Please create at least one " + entityName + " first.");
    }
  }

  /**
   * Validates that a specific item exists in the system
   */
  public static <T> T validateExists(T item, String entityName, String identifier) {
    if (item == null) {
      throw new IllegalStateException(
          "Cannot proceed: " + entityName + " with ID '" + identifier + "' does not exist.");
    }
    return item;
  }

  /**
   * Selects from a list with validation that the list is not empty
   */
  public static <T> T selectRequiredFromList(List<T> items, String label, Function<T, String> labelExtractor) {
    validateRequiredList(items, label);
    return selectFromList(items, label, labelExtractor);
  }
}