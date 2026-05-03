package pl.lucki.furniture_api.domain.board.util;

/**
 * Names identifying the role of each board in the cabinet BOM.
 *
 * <p>Use {@link #isGrainDirectionSensitive()} to determine whether a board's grain direction
 * must be preserved during cutting optimisation (i.e. the board must not be rotated 90°). This applies to all boards
 * that are aesthetically visible from outside or inside the cabinet.</p>
 */
public enum BoardNameEnum {
    SIDE_NAME,
    WREATH_NAME,
    TOP_WREATH_NAME,
    FRONT_NAME,
    FRONT_DRAWER_NAME,
    BASE_DRAWER_NAME,
    BACK_DRAWER_NAME,
    FRONT_SUPPORTER_DRAWER_NAME,
    SIDE_DRAWER_NAME,
    SHELF_NAME,
    HDF_NAME,
    SEGMENT_DIVIDER_NAME,  // Przegroda pozioma między segmentami
    SINK_APRON,           // Blenda zlewu — fałszywy front maskujący górę szafki zlewowej
    HOOD_SCREEN,          // Blenda okapu — poziomy panel wewnętrzny maskujący mechanizm okapu
    CARGO_STRIP,          // Listwa cargo — przednia/tylna listwa górna zastępująca wieniec górny
    CORNER_PANEL,         // Ścianka narożna — pionowy panel strukturalny w wewnętrznym rogu szafki L-kształt
    BLIND_PANEL,          // Front ślepy — nieruchomy panel wypełniający boczną część szafki ślepej (Type B)
    BIFOLD_INNER_FRONT,   // Skrzydło wewnętrzne harmonijki (bifold) — łączone z zewnętrznym zawiasem 170°
    OVEN_APRON,           // Blenda piekarnika — dekoracyjna listwa nad otworem piekarnika (opcjonalna)
    OVEN_TRAY_FRONT,      // Front szuflady niskiej pod piekarnikiem (materiał frontowy)
    PASSAGE_PLINTH_FACE,  // Przednia część zintegrowanego cokołu drzwi przejściowych
    PASSAGE_PLINTH_RECESSED; // Cofnięta część zintegrowanego cokołu drzwi przejściowych
    // Dno i tył szuflady niskiej (BASE_DRAWER_NAME, BACK_DRAWER_NAME) — standardowe nazwy systemu szuflad

    /**
     * Returns {@code true} if the grain direction of this board matters aesthetically and the board must therefore
     * <em>not</em> be rotated 90° during cutting optimisation when grain-continuity mode is active.
     *
     * <p>Grain-sensitive boards are those visible from outside or inside the cabinet:</p>
     * <ul>
     *   <li>Fronts and aprons (all variants)</li>
     *   <li>Side panels (visible from outside)</li>
     *   <li>Wreaths (top surface visible when cabinet is open)</li>
     *   <li>Shelves (surface visible from inside)</li>
     *   <li>Blind and bifold panels (visible decorative elements)</li>
     * </ul>
     *
     * <p>Boards that are NOT grain-sensitive (internal/structural, hidden from view):</p>
     * <ul>
     *   <li>HDF back panel, drawer internals, structural corner panels, segment dividers</li>
     * </ul>
     */
    public boolean isGrainDirectionSensitive() {
        return switch (this) {
            // Visible fronts and decorative aprons
            case FRONT_NAME, FRONT_DRAWER_NAME, SINK_APRON, BIFOLD_INNER_FRONT,
                 OVEN_APRON, OVEN_TRAY_FRONT, HOOD_SCREEN, BLIND_PANEL, CARGO_STRIP,
                 PASSAGE_PLINTH_FACE, PASSAGE_PLINTH_RECESSED -> true;
            // Visible structural panels
            case SIDE_NAME, WREATH_NAME, TOP_WREATH_NAME, SHELF_NAME -> true;
            // Internal / hidden — may be freely rotated
            case HDF_NAME, BASE_DRAWER_NAME, BACK_DRAWER_NAME,
                 FRONT_SUPPORTER_DRAWER_NAME, SIDE_DRAWER_NAME,
                 SEGMENT_DIVIDER_NAME, CORNER_PANEL -> false;
        };
    }
}
