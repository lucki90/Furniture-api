package pl.lucki.furniture_api.domain.jobs.cutting;

/**
 * Enum representing cutting types based on board thickness.
 * Different thicknesses require different cutting tools and pricing.
 */
public enum CuttingTypeEnum {
  /**
   * Cutting for boards with thickness up to 20mm (inclusive).
   */
  NORMAL_LESS_THAN_20,

  /**
   * Cutting for boards with thickness greater than 20mm.
   */
  NORMAL_MORE_THAN_20;

  /**
   * Standard thickness threshold in mm.
   * Boards up to this thickness use standard cutting tools.
   * Thicker boards require heavy-duty cutting equipment.
   */
  private static final int THICKNESS_THRESHOLD_MM = 20;

  /**
   * Returns the appropriate cutting type based on board thickness.
   *
   * @param thicknessMm the board thickness in millimeters
   * @return NORMAL_LESS_THAN_20 for boards up to 20mm, NORMAL_MORE_THAN_20 for thicker boards
   */
  public static CuttingTypeEnum getByBoardThickness(final int thicknessMm) {
    return thicknessMm <= THICKNESS_THRESHOLD_MM ? NORMAL_LESS_THAN_20 : NORMAL_MORE_THAN_20;
  }
}
