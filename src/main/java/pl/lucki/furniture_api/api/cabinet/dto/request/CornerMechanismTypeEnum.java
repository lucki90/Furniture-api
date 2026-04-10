package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Types of internal organization mechanisms for corner cabinets.
 *
 * <p>Available mechanisms:</p>
 * <ul>
 *   <li>{@link #MAGIC_CORNER} - Pull-out shelves (Blum/Hettich style) - base cabinet only</li>
 *   <li>{@link #CAROUSEL_270} - 270° rotating carousel - base cabinet only</li>
 *   <li>{@link #CAROUSEL_360} - 360° rotating carousel - base cabinet only</li>
 *   <li>{@link #LE_MANS} - Le Mans style pull-out shelves (kidney shape) - base cabinet only</li>
 *   <li>{@link #FIXED_SHELVES} - Traditional fixed shelves - base and upper cabinets</li>
 *   <li>{@link #NONE} - No mechanism (empty cabinet) - base and upper cabinets</li>
 * </ul>
 */
public enum CornerMechanismTypeEnum {

    /**
     * Magic Corner - wysuwane półki typu Blum/Hettich. Tylko dla szafki dolnej.
     */
    MAGIC_CORNER,

    /**
     * Karuzela obrotowa 270°. Tylko dla szafki dolnej.
     */
    CAROUSEL_270,

    /**
     * Karuzela obrotowa 360° (pełna rotacja). Tylko dla szafki dolnej.
     */
    CAROUSEL_360,

    /**
     * Fasolka (Le Mans) - wysuwane półki w kształcie nerki. Tylko dla szafki dolnej.
     */
    LE_MANS,

    /**
     * Półki stałe - tradycyjne półki wewnątrz szafki. Dla szafki dolnej i górnej.
     */
    FIXED_SHELVES,

    /**
     * Brak mechanizmu - pusta szafka. Dla szafki dolnej i górnej.
     */
    NONE,

    /**
     * Ślepa szafka narożna (blind corner) — prostokątna szafka z frontem uchylnym + frontem ślepym. Głębokość 510mm.
     * Tylko dla szafki dolnej.
     */
    BLIND_CORNER;

    /**
     * Checks if this mechanism is allowed for upper (hanging) corner cabinets. Only FIXED_SHELVES and NONE are allowed
     * for upper cabinets.
     *
     * @return true if mechanism can be used in upper cabinet
     */
    public boolean isAllowedForUpperCabinet() {
        return this == FIXED_SHELVES || this == NONE;
    }

    /**
     * Checks if this mechanism requires shelves configuration.
     *
     * @return true if shelf quantity should be specified
     */
    public boolean requiresShelfConfiguration() {
        return this == FIXED_SHELVES || this == BLIND_CORNER;
    }

    /**
     * Checks if this mechanism results in a rectangular (Type B) cabinet rather than L-shaped. Type B cabinets:
     * BLIND_CORNER, MAGIC_CORNER, LE_MANS — all have fixed depth 510mm.
     *
     * @return true if mechanism is for rectangular (blind) corner cabinet
     */
    public boolean isBlindType() {
        return this == BLIND_CORNER || this == MAGIC_CORNER || this == LE_MANS;
    }

    /**
     * Checks if this mechanism results in an L-shaped cabinet (Type A). Type A cabinets: FIXED_SHELVES, NONE,
     * CAROUSEL_270, CAROUSEL_360 — L-shape with depth 560mm.
     *
     * @return true if mechanism is for L-shaped corner cabinet
     */
    public boolean isLShapedType() {
        return !isBlindType();
    }
}
