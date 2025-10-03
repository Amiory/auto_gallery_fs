package utils;

import java.util.Scanner;

public class InputUtils {
  private static final Scanner scanner = new Scanner(System.in);

  // Safely reads a line from the console.
  // Returns null if input is closed or interrupted (Ctrl+C).
  public static String safeReadLine(String prompt) {
    System.out.print(prompt);
    try {
      if (scanner.hasNextLine()) {
        return scanner.nextLine();
      } else {
        return null;
      }
    } catch (Exception e) {
      return null;
    }
  }

  // Reads a line and returns default value if null or blank.
  public static String safeReadLine(String prompt, String defaultValue) {
    String line = safeReadLine(prompt);
    if (line == null || line.isBlank())
      return defaultValue;
    return line;
  }
}
