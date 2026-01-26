package pl.lucki.furniture_api.domain.jobs.cutting;

public enum CuttingTypeEnum {
  NORMAL_LESS_THAN_20,
  NORMAL_MORE_THAN_20;

  public static CuttingTypeEnum getByBoardThickness(final int thickness) {
    return thickness <= 20 ? NORMAL_LESS_THAN_20 : NORMAL_MORE_THAN_20;
  }
}
