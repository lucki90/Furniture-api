package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Enum representing cutting types based on board thickness. Different thicknesses require different cutting tools and
 * pricing.
 *
 * <p>The thickness threshold is configured in the database (sheet_config table,
 * key CUTTING_THICKNESS_THRESHOLD) and should be provided when determining the cutting type.</p>
 */
public enum CuttingTypeEnum {
    /**
     * Cutting for boards with thickness up to threshold (inclusive).
     */
    NORMAL_LESS_THAN_20,

    /**
     * Cutting for boards with thickness greater than threshold.
     */
    NORMAL_MORE_THAN_20;

    /**
     * Returns the appropriate cutting type based on board thickness and configurable threshold.
     *
     * @param thicknessMm the board thickness in millimeters
     * @param thresholdMm the thickness threshold in millimeters (from database config)
     * @return NORMAL_LESS_THAN_20 for boards up to threshold, NORMAL_MORE_THAN_20 for thicker boards
     */
    public static CuttingTypeEnum getByBoardThickness(final int thicknessMm, final int thresholdMm) {
        return thicknessMm <= thresholdMm ? NORMAL_LESS_THAN_20 : NORMAL_MORE_THAN_20;
    }
}
