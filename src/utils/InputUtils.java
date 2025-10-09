package utils;

import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

public class InputUtils {
  private static final Scanner scanner = new Scanner(System.in);
  private static final AtomicBoolean interrupted = new AtomicBoolean(false);

  // Static initializer to set up the shutdown hook
  static {
    setupShutdownHook();
  }

  private static void setupShutdownHook() {
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      interrupted.set(true);
      System.out.println("\nInput interrupted, Exiting...");
    }));
  }

  // Safely reads a line from the console.
  // Returns null if input is closed, interrupted (Ctrl+C), or EOF.
  public static String safeReadLine(String prompt) {
    if (interrupted.get()) {
      return null;
    }

    System.out.print(prompt);
    try {
      // Use a timed read to be able to check for interruption
      while (!scanner.hasNextLine() && !interrupted.get()) {
        Thread.sleep(100); // Small delay to avoid busy waiting
      }

      if (interrupted.get()) {
        return null;
      }

      return scanner.nextLine();
    } catch (Exception e) {
      if (interrupted.get()) {
        System.out.println("\nInput interrupted, Exiting...");
      }
      return null;
    }
  }

  // Reads a line and returns default value if null or blank.
  public static String safeReadLine(String prompt, String defaultValue) {
    String line = safeReadLine(prompt);
    if (line == null || line.isBlank()) {
      return defaultValue;
    }
    return line;
  }

  // Manually trigger interruption (useful for testing)
  public static void setInterrupted(boolean value) {
    interrupted.set(value);
  }

  // Check if input was interrupted
  public static boolean isInterrupted() {
    return interrupted.get();
  }
}