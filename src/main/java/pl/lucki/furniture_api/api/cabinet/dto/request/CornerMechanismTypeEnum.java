package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Types of internal organization mechanisms for corner cabinets.
 *
 * <p><b>Type A (L-shaped, depth 510mm, widthA + widthB):</b></p>
 * <ul>
 *   <li>{@link #FIXED_SHELVES} - Traditional fixed shelves - base and upper cabinets</li>
 *   <li>{@link #NONE} - No mechanism (empty cabinet) - base and upper cabinets</li>
 *   <li>{@link #CAROUSEL_270} - 270° rotating carousel (replaces shelf) - base cabinet only</li>
 *   <li>{@link #CAROUSEL_360} - 360° rotating carousel (replaces shelf) - base cabinet only</li>
 * </ul>
 *
 * <p><b>Type B (blind/rectangular, depth 510mm, widthA only):</b></p>
 * <ul>
 *   <li>{@link #BLIND_CORNER} - Blind corner with swing-out active front + blind panel</li>
 *   <li>{@link #MAGIC_CORNER_COMFORT} - Magic Corner Comfort line (internal H ≥ 545, ≤ 90°)</li>
 *   <li>{@link #MAGIC_CORNER_STANDARD} - Magic Corner Standard line (internal H ≥ 535, ≤ 75°)</li>
 *   <li>{@link #LE_MANS_I} - Le Mans I pull-out shelves (kidney shape)</li>
 *   <li>{@link #LE_MANS_II} - Le Mans II pull-out shelves (kidney shape, taller system)</li>
 * </ul>
 *
 * <p>Iter.6 (2026-05-29): rozdzielono dawne {@code MAGIC_CORNER} → COMFORT/STANDARD oraz {@code LE_MANS} → I/II,
 * zgodnie z taksonomią producenta (_cabinets_doc/07-corner-systems-manufacturer-reference.md §10.3). Hard-migrate:
 * brak deprecated aliasów, lokalna baza resetowana (changeset 18).</p>
 */
public enum CornerMechanismTypeEnum {

    /**
     * Karuzela obrotowa 270° (zamiast półki). Tylko dla szafki dolnej. Type A (L-shape).
     */
    CAROUSEL_270,

    /**
     * Karuzela obrotowa 360° (pełna rotacja, zamiast półki). Tylko dla szafki dolnej. Type A (L-shape).
     */
    CAROUSEL_360,

    /**
     * Magic Corner — linia Comfort (wyższy system, kosze 10/8kg, kąt otwarcia ≤ 90°, wnętrze min. 545mm). Type B. Tylko
     * dla szafki dolnej.
     */
    MAGIC_CORNER_COMFORT,

    /**
     * Magic Corner — linia Standard (kosze 7/9kg, kąt otwarcia ≤ 75°, wnętrze min. 535mm, dostępna linia 900/400). Type
     * B. Tylko dla szafki dolnej.
     */
    MAGIC_CORNER_STANDARD,

    /**
     * Fasolka (Le Mans I) — wysuwane półki w kształcie nerki. Type B. Tylko dla szafki dolnej.
     */
    LE_MANS_I,

    /**
     * Fasolka (Le Mans II) — wysuwane półki w kształcie nerki, wyższy system. Type B. Tylko dla szafki dolnej.
     */
    LE_MANS_II,

    /**
     * Półki stałe - tradycyjne półki wewnątrz szafki. Dla szafki dolnej i górnej. Type A (L-shape).
     */
    FIXED_SHELVES,

    /**
     * Brak mechanizmu - pusta szafka. Dla szafki dolnej i górnej. Type A (L-shape).
     */
    NONE,

    /**
     * Ślepa szafka narożna (blind corner) — prostokątna szafka z frontem uchylnym + frontem ślepym. Głębokość 510mm.
     * Tylko dla szafki dolnej. Type B.
     */
    BLIND_CORNER;

    /**
     * Checks if this mechanism is allowed for upper (hanging) corner cabinets. Allowed: FIXED_SHELVES, NONE (Type A
     * L-shaped), and BLIND_CORNER (Type B ślepy narożnik wiszący — identyczna konstrukcja jak dolny, tylko bez nóżek i
     * z opcjami szafki wiszącej / przedłużanego frontu). Magic Corner i Le Mans pozostają wyłącznie dolne (wewnętrzne
     * mechanizmy wysuwne nie mają wariantu wiszącego).
     *
     * @return true if mechanism can be used in upper cabinet
     */
    public boolean isAllowedForUpperCabinet() {
        return this == FIXED_SHELVES || this == NONE || this == BLIND_CORNER;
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
     * Checks if this mechanism is a Magic Corner variant (either Comfort or Standard line).
     *
     * @return true for MAGIC_CORNER_COMFORT or MAGIC_CORNER_STANDARD
     */
    public boolean isMagicCorner() {
        return this == MAGIC_CORNER_COMFORT || this == MAGIC_CORNER_STANDARD;
    }

    /**
     * Checks if this mechanism is a Le Mans variant (I or II).
     *
     * @return true for LE_MANS_I or LE_MANS_II
     */
    public boolean isLeMans() {
        return this == LE_MANS_I || this == LE_MANS_II;
    }

    /**
     * Checks if this mechanism results in a rectangular (Type B) cabinet rather than L-shaped. Type B cabinets:
     * BLIND_CORNER, MAGIC_CORNER_*, LE_MANS_* — all have fixed depth 510mm.
     *
     * @return true if mechanism is for rectangular (blind) corner cabinet
     */
    public boolean isBlindType() {
        return this == BLIND_CORNER || isMagicCorner() || isLeMans();
    }

    /**
     * Checks if this mechanism results in an L-shaped cabinet (Type A). Type A cabinets: FIXED_SHELVES, NONE,
     * CAROUSEL_270, CAROUSEL_360.
     *
     * @return true if mechanism is for L-shaped corner cabinet
     */
    public boolean isLShapedType() {
        return !isBlindType();
    }
}
