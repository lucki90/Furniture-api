package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Front type options for UPPER_HOOD (hood/extractor fan cabinet).
 *
 * <p>Hood cabinets have different ergonomic requirements than standard upper cabinets.
 * The most common front type is a lift-up flap (klapa z podnośnikiem), which allows access to the hood controls and
 * filters from below.</p>
 */
public enum HoodFrontTypeEnum {

    /**
     * Lift-up flap with gas strut mechanism (klapa z podnośnikiem). Board dimensions are identical to ONE_DOOR — the
     * lift mechanism is hardware (not a board). This is the most common front type for slim hood cabinets (height
     * 300–500mm).
     */
    FLAP,

    /**
     * Two side-opening doors (drzwi). Suitable for taller hood cabinets (height 550–720mm) where the cabinet has
     * storage space above the hood mechanism.
     */
    TWO_DOORS,

    /**
     * No front panel (open). The hood is fully visible from the front. Used for exposed chimney-style hoods integrated
     * into open shelving.
     */
    OPEN
}
