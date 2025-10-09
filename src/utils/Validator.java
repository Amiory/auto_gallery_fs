package utils;

import java.util.regex.Pattern;
import java.util.Date;
import java.util.Calendar;

public class Validator {
  private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+98|0)9\\d{9}$");

  // String validations
  public static void requireNonBlank(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " cannot be empty.");
    }
  }

  // Numeric validations
  public static void requirePositive(int value, String fieldName) {
    if (value <= 0) {
      throw new IllegalArgumentException(fieldName + " must be positive.");
    }
  }

  public static void requirePositive(double value, String fieldName) {
    if (value <= 0) {
      throw new IllegalArgumentException(fieldName + " must be positive.");
    }
  }

  public static void requireValidYear(int year, String fieldName) {
    int currentYear = Calendar.getInstance().get(Calendar.YEAR);
    if (year < 1900 || year > currentYear + 1) {
      throw new IllegalArgumentException(fieldName + " must be between 1900 and " + (currentYear + 1));
    }
  }

  // Date validations
  public static void requireValidDate(Date date, String fieldName) {
    if (date == null) {
      throw new IllegalArgumentException(fieldName + " cannot be null.");
    }
  }

  // Phone validation
  public static void requireValidPhone(String phone, String fieldName) {
    requireNonBlank(phone, fieldName);
    if (!PHONE_PATTERN.matcher(phone).matches()) {
      throw new IllegalArgumentException(fieldName + " must match +989xxxxxxxxx or 09xxxxxxxxx format.");
    }
  }
}