package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Constants for sheet dimensions used in cutting optimization.
 * Standard furniture industry sheet sizes.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SheetConstants {

  /**
   * Maximum sheet length in mm (standard furniture board length).
   */
  public static final int MAX_SHEET_LENGTH = 2800;

  /**
   * Maximum sheet width in mm (standard furniture board width).
   */
  public static final int MAX_SHEET_WIDTH = 2070;

  /**
   * Half sheet length in mm.
   */
  public static final int HALF_SHEET_LENGTH = 1400;

  /**
   * Half sheet width in mm.
   */
  public static final int HALF_SHEET_WIDTH = 1035;

  /**
   * Millimeters in one meter - used for unit conversion.
   */
  public static final int MM_IN_METER = 1000;

  /**
   * Available standard sheet sizes [width, height] in mm.
   * Ordered from largest to smallest for optimization.
   */
  public static final int[][] AVAILABLE_SHEET_SIZES = {
      {MAX_SHEET_WIDTH, MAX_SHEET_LENGTH},
      {HALF_SHEET_WIDTH, MAX_SHEET_LENGTH},
      {MAX_SHEET_WIDTH, HALF_SHEET_LENGTH},
      {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}
  };

  /**
   * Cutting length estimation factor.
   * Approximates shared edges between rectangles on a sheet.
   * Value 0.55 accounts for ~45% shared edges in typical furniture layouts.
   */
  public static final double CUTTING_LENGTH_FACTOR = 0.55;
}
