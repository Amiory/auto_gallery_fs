package utils;

import java.util.regex.Pattern;

public class Validator {
  private static final Pattern PHONE_PATTERN = Pattern.compile("^(?:\\+98|0)9\\d{9}$");

  public static void requireNonBlank(String value, String fieldName) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(fieldName + " cannot be empty.");
    }
  }

  public static void requireValidPhone(String phone, String fieldName) {
    requireNonBlank(phone, fieldName);
    if (!PHONE_PATTERN.matcher(phone).matches()) {
      throw new IllegalArgumentException(fieldName + " must match +989xxxxxxxxx or 09xxxxxxxxx format.");
    }
  }

  public static <T> void validateAndSetIfNotNull(
      T value,
      String fieldName,
      ValidatorFunction<T> validator,
      java.util.function.Consumer<T> setter) {
    if (value != null) {
      validator.validate(value, fieldName);
      setter.accept(value);
    }
  }

  @FunctionalInterface
  public interface ValidatorFunction<T> {
    void validate(T value, String fieldName);
  }
}
