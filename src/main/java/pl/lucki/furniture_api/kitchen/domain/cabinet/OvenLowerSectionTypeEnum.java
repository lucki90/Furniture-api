package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Type of the lower section in a built-in oven cabinet (BASE_OVEN).
 *
 * <p>The lower section sits below the oven slot and determines which boards and components
 * are added below the separator divider:</p>
 *
 * <ul>
 *   <li>{@link #LOW_DRAWER} – a shallow drawer (szuflada niska, typically ~84mm):
 *       tray bottom + tray back + tray front (no hinges). Calculated by
 *       {@link OvenTrayCalculator}. Front = {@code FrontTypeEnum.OPEN} on main cabinet.</li>
 *   <li>{@link #HINGED_DOOR} – a hinged door below the oven slot:
 *       standard one-door strategy. Front = {@code FrontTypeEnum.ONE_DOOR}.</li>
 *   <li>{@link #NONE} – nothing below the oven slot (no lower section boards or fronts).
 *       Front = {@code FrontTypeEnum.OPEN}.</li>
 * </ul>
 */
public enum OvenLowerSectionTypeEnum {

    /**
     * Szuflada niska (low drawer, ~84mm): dno + tył + front szuflady.
     * Obliczana przez OvenTrayCalculator. Brak zawiasów.
     */
    LOW_DRAWER,

    /**
     * Drzwi zawiasowe pod piekarnikiem: 1 drzwi, standardowe zawiasy.
     */
    HINGED_DOOR,

    /**
     * Brak sekcji dolnej — otwarcie pod piekarnikiem.
     */
    NONE
}
