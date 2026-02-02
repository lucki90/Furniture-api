package pl.lucki.furniture_api.domain.component.veneer;

import java.util.Optional;

public enum VeneerModelEnum {
  BLACK_18,
  RED_18,
  WHITE_18,
  WHITE_16,
  BLACK_16,
  RED_16;

  /**
   * Returns VeneerModelEnum for the given name (case-insensitive).
   *
   * @param name the veneer model name (e.g., "white_18", "BLACK_16")
   * @return the matching VeneerModelEnum
   * @throws IllegalArgumentException if name is null or doesn't match any enum value
   */
  public static VeneerModelEnum getVeneerModelEnum(final String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Veneer model name cannot be null or blank");
    }
    try {
      return VeneerModelEnum.valueOf(name.toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Unknown veneer model: '%s'. Available models: %s"
              .formatted(name, java.util.Arrays.toString(values())), e);
    }
  }

  /**
   * Safely finds VeneerModelEnum for the given name.
   *
   * @param name the veneer model name
   * @return Optional containing the enum value, or empty if not found
   */
  public static Optional<VeneerModelEnum> findByName(final String name) {
    if (name == null || name.isBlank()) {
      return Optional.empty();
    }
    try {
      return Optional.of(VeneerModelEnum.valueOf(name.toUpperCase()));
    } catch (IllegalArgumentException e) {
      return Optional.empty();
    }
  }
}
