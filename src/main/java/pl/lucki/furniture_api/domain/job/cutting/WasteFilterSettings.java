package pl.lucki.furniture_api.domain.job.cutting;

/**
 * User-configurable settings controlling which material types generate sheet waste entries in BOM.
 *
 * <p>Default: chipboard waste calculated, HDF and MDF skipped (their sheet sizes are
 * standardised and waste is typically negligible or absorbed by the supplier).</p>
 */
public record WasteFilterSettings(
        boolean chipboardEnabled,
        boolean hdfEnabled,
        boolean mdfEnabled
) {

    /**
     * All materials generate waste — used for standalone cabinet calculations.
     */
    public static final WasteFilterSettings ALL_ENABLED = new WasteFilterSettings(true, true, true);

    /**
     * Application default: chipboard only.
     */
    public static final WasteFilterSettings DEFAULT = new WasteFilterSettings(true, false, false);

    /**
     * Returns true if waste should be calculated for the given raw material code. Material codes are compared
     * case-insensitively.
     *
     * @param material raw material string from {@link BoardGroupingKey} (e.g. "CHIPBOARD", "HDF", "MDF_LAMINATED")
     */
    public boolean shouldCalculateWasteFor(String material) {
        if (material == null) {
            return chipboardEnabled;
        }
        return switch (material.toUpperCase()) {
            case "HDF" -> hdfEnabled;
            case "MDF_LAMINATED", "MDF" -> mdfEnabled;
            default -> chipboardEnabled; // CHIPBOARD and any future chipboard variants
        };
    }
}
