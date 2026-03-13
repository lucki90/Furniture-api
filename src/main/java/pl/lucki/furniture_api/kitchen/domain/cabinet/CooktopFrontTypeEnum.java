package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Front configuration variants for the cooktop base cabinet (BASE_COOKTOP).
 *
 * <ul>
 *   <li>{@link #DRAWERS}   – 2 or 3 drawers (most ergonomic — pots and pans at hand)</li>
 *   <li>{@link #TWO_DOORS} – two doors (split in the middle)</li>
 *   <li>{@link #ONE_DOOR}  – single door (for narrower cabinets)</li>
 * </ul>
 */
public enum CooktopFrontTypeEnum {
    DRAWERS,
    TWO_DOORS,
    ONE_DOOR
}
