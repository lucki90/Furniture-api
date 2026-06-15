package pl.lucki.furniture_api.domain.board.drawer;

/**
 * Typy wysokości prowadnic systemu Blum Antaro / Tandembox.
 *
 * <p>Każdy typ odpowiada konkretnej wysokości boku szuflady (a tym samym tylnej ścianki). Blum dostarcza pełen
 * zakres długości prowadnic (NL: 270, 300, 350, 400, 450, 500, 550, 600 mm) dla każdego typu wysokości. Kalkulator
 * dobiera typ wysokości na podstawie wysokości frontu szuflady — patrz {@link #forAdjustedFrontHeight(int)}.</p>
 *
 * <p>Mapowanie zgodne z dotychczasową tabelą BACK_HEIGHT_BY_ADJUSTED_FRONT w
 * {@code AntaroBlumDrawerCalc}.</p>
 *
 * <ul>
 *   <li>{@link #N} — back 69 mm (najniższa szuflada, szuflada szybowa / niska)</li>
 *   <li>{@link #M} — back 84 mm (typowa pod-piekarnikowa)</li>
 *   <li>{@link #K} — back 116 mm</li>
 *   <li>{@link #C} — back 167 mm</li>
 *   <li>{@link #D} — back 199 mm (najwyższa)</li>
 * </ul>
 */
public enum AntaroHeightTypeEnum {

    /**
     * Niska szuflada. Tylna ścianka 69 mm, używana dla adjustedFront ≤ 84mm.
     */
    N(69, 84),
    /**
     * Średnio-niska. Tylna ścianka 84 mm, używana dla adjustedFront ≤ 116mm.
     */
    M(84, 116),
    /**
     * Średnia. Tylna ścianka 116 mm, używana dla adjustedFront ≤ 135mm.
     */
    K(116, 135),
    /**
     * Wyższa. Tylna ścianka 167 mm, używana dla adjustedFront ≤ 167mm.
     */
    C(167, 167),
    /**
     * Najwyższa. Tylna ścianka 199 mm, używana dla adjustedFront > 167mm.
     */
    D(199, Integer.MAX_VALUE);

    private final int backHeightMm;
    private final int maxAdjustedFrontHeightMm;

    AntaroHeightTypeEnum(int backHeightMm, int maxAdjustedFrontHeightMm) {
        this.backHeightMm = backHeightMm;
        this.maxAdjustedFrontHeightMm = maxAdjustedFrontHeightMm;
    }

    /**
     * Zwraca typ wysokości prowadnicy odpowiedni dla podanej "skorygowanej" wysokości frontu (= frontHeight −
     * BACK_HEIGHT_OFFSET; offset wynosi 10 mm w systemie Antaro).
     *
     * <p>Logika: znajduje pierwszy typ, którego {@code maxAdjustedFrontHeightMm} jest ≥ {@code adjustedFrontHeight}.
     * Wartości większe od progu {@link #C} (167) wpadają do {@link #D}.</p>
     *
     * @param adjustedFrontHeightMm skorygowana wysokość frontu szuflady (mm)
     * @return typ wysokości prowadnicy
     */
    public static AntaroHeightTypeEnum forAdjustedFrontHeight(int adjustedFrontHeightMm) {
        for (AntaroHeightTypeEnum t : values()) {
            if (adjustedFrontHeightMm <= t.maxAdjustedFrontHeightMm) {
                return t;
            }
        }
        return D;
    }

    public int getBackHeightMm() {
        return backHeightMm;
    }

    public int getMaxAdjustedFrontHeightMm() {
        return maxAdjustedFrontHeightMm;
    }
}
