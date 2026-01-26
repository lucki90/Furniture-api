package pl.lucki.furniture_api.domain.component.veneer;

public enum VeneerModelEnum {
  BLACK_18,
  RED_18,
  WHITE_18,
  WHITE_16,
  BLACK_16,
  RED_16;

  public static VeneerModelEnum getVeneerModelEnum(final String name) {
    return VeneerModelEnum.valueOf(name.toUpperCase());
  }
}
