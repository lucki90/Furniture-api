package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Controls the maximum sheet size used in cutting optimisation.
 *
 * <ul>
 *   <li>{@link #FULL}    – 2800 × 2070 mm (default, full sheet)</li>
 *   <li>{@link #HALF}    – 2800 × 1035 mm (half-width sheet)</li>
 *   <li>{@link #QUARTER} – 1400 × 1035 mm (quarter sheet)</li>
 * </ul>
 * <p>
 * Choosing a smaller mode reduces the cost per sheet but may increase
 * the total number of sheets used (and therefore the waste area).
 */
public enum WasteSheetSizeMode {
    FULL,
    HALF,
    QUARTER;

    /**
     * Returns the mode for the given string, or {@link #FULL} when unknown/null.
     */
    public static WasteSheetSizeMode fromString(String value) {
        if (value == null) {
            return FULL;
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            return FULL;
        }
    }
}
