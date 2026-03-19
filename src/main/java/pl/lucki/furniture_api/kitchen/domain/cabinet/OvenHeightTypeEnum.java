package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Type of built-in oven based on its slot height.
 *
 * <ul>
 *   <li>{@link #STANDARD} – standard built-in oven: slot height 595mm (most common).</li>
 *   <li>{@link #COMPACT}  – compact / small oven: slot height 455mm.</li>
 * </ul>
 *
 * <p>The oven slot height determines {@link OvenCabinetCalcFormula#backHeightHDF()} (HDF strip only
 * behind the lower section) and the divider position in the corpus.</p>
 */
public enum OvenHeightTypeEnum {

    /**
     * Standard built-in oven, slot height = 595mm.
     */
    STANDARD,

    /**
     * Compact built-in oven, slot height = 455mm.
     */
    COMPACT
}
