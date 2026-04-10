package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Type of section in a built-in refrigerator cabinet (BASE_FRIDGE).
 *
 * <ul>
 *   <li>{@link #ONE_DOOR}  — single-door refrigerator (no separate freezer compartment),
 *       results in a single front panel covering the full internal height.</li>
 *   <li>{@link #TWO_DOORS} — refrigerator with a separate freezer compartment,
 *       results in two front panels: upper (fridge) and lower (freezer).
 *       Lower front height is specified by {@code lowerFrontHeightMm} in the request.</li>
 * </ul>
 */
public enum FridgeSectionTypeEnum {

    /**
     * Single-door refrigerator — one front covering the full height.
     */
    ONE_DOOR,

    /**
     * Refrigerator with freezer compartment — two fronts (upper=fridge, lower=freezer). Lower front height is
     * user-defined based on the fridge manufacturer's specification.
     */
    TWO_DOORS
}
