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
     * Magic Corner - wysuwane półki typu Blum/Hettich.
     * Tylko dla szafki dolnej.
     */
    MAGIC_CORNER,

    /**
     * Karuzela obrotowa 270°.
     * Tylko dla szafki dolnej.
     */
    CAROUSEL_270,

    /**
     * Karuzela obrotowa 360° (pełna rotacja).
     * Tylko dla szafki dolnej.
     */
    CAROUSEL_360,

    /**
     * Fasolka (Le Mans) - wysuwane półki w kształcie nerki.
     * Tylko dla szafki dolnej.
     */
    LE_MANS,

    /**
     * Półki stałe - tradycyjne półki wewnątrz szafki.
     * Dla szafki dolnej i górnej.
     */
    FIXED_SHELVES,

    /**
     * Brak mechanizmu - pusta szafka.
     * Dla szafki dolnej i górnej.
     */
    NONE;

    /**
     * Checks if this mechanism is allowed for upper (hanging) corner cabinets.
     * Only FIXED_SHELVES and NONE are allowed for upper cabinets.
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
        return this == FIXED_SHELVES;
    }
}
