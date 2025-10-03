package utils;

import java.util.regex.Pattern;

public class Validator {
  private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+98|0)9\\d{9}$");

  public static void requireNonBlank(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " cannot be empty.");
    }
  }

  public static void requireValidPhone(String phone) {
    requireNonBlank(phone, "Phone");
    if (!PHONE_PATTERN.matcher(phone).matches()) {
      throw new IllegalArgumentException("Phone number must match +989xxxxxxxxx or 09xxxxxxxxx format.");
    }
  }
}
