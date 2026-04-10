package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Front type for UPPER_DRAINER (dish drainer cabinet). OPEN is most common for ventilation; door variants available for
 * premium kitchens.
 */
public enum DrainerFrontTypeEnum {
    /**
     * No front — fully open. Best ventilation for faster drying. Most common.
     */
    OPEN,
    /**
     * Single hinged door covering the full front.
     */
    ONE_DOOR,
    /**
     * Two hinged doors side by side. Used for wider cabinets (600–900mm).
     */
    TWO_DOORS
}
