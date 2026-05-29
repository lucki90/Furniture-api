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
    WREATH_L_SHAPE,       // Iter.4 [A2 C] — Wieniec L-shape z wycięciem CNC (książka str. 173, sekcja 7)
    TOP_WREATH_NAME,
    TOP_WREATH_L_SHAPE,   // Iter.4 [A2 C] — Wieniec górny L-shape z CNC (Type A upper bez blatu)
    FRONT_NAME,
    FRONT_DRAWER_NAME,
    BASE_DRAWER_NAME,
    BACK_DRAWER_NAME,
    FRONT_SUPPORTER_DRAWER_NAME,
    SIDE_DRAWER_NAME,
    SHELF_NAME,
    SHELF_L_SHAPE,        // Iter.4 [A2 C] — Półka L-shape z wycięciem CNC (książka str. 173)
    HDF_NAME,
    SEGMENT_DIVIDER_NAME,  // Przegroda pozioma między segmentami
    SINK_APRON,           // Blenda zlewu — fałszywy front maskujący górę szafki zlewowej
    HOOD_SCREEN,          // Blenda okapu — poziomy panel wewnętrzny maskujący mechanizm okapu
    CARGO_STRIP,          // Listwa cargo — przednia/tylna listwa górna zastępująca wieniec górny
    CORNER_PANEL,         // Ścianka narożna — pionowy panel strukturalny w wewnętrznym rogu szafki L-kształt
    BLIND_PANEL,          // Front ślepy (FS1) — widoczna część panelu ślepego, materiał frontu (książka str. 169: ok. 150mm, widoczne 50mm jako "blenda")
    BLIND_PANEL_HIDDEN,   // Front ślepy ukryty (FS2) — pozostała część panelu, materiał korpusu, schowana za sąsiednią szafką w narożniku (książka str. 169)
    BLIND_FILLER_INNER,   // Blenda narożnikowa wewnętrzna (Type B) — między szafką ślepą a sąsiednią; materiał korpusu; X mm (zależne od typu uchwytu)
    BLIND_FILLER_OUTER,   // Blenda narożnikowa zewnętrzna (Type B) — widoczna od frontu; materiał frontu; (X-2) mm
    CORNER_BACK_PANEL_B,  // Plecy ramienia B w szafce narożnej L-shape — płyta laminowana 18mm (książka str. 173: usztywnienie konstrukcji)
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
                 BLIND_FILLER_OUTER, BLIND_PANEL_HIDDEN,
                 PASSAGE_PLINTH_FACE, PASSAGE_PLINTH_RECESSED -> true;
            // Visible structural panels
            case SIDE_NAME, WREATH_NAME, WREATH_L_SHAPE, TOP_WREATH_NAME, TOP_WREATH_L_SHAPE,
                 SHELF_NAME, SHELF_L_SHAPE -> true;
            // Internal / hidden — may be freely rotated
            case HDF_NAME, BASE_DRAWER_NAME, BACK_DRAWER_NAME,
                 FRONT_SUPPORTER_DRAWER_NAME, SIDE_DRAWER_NAME,
                 SEGMENT_DIVIDER_NAME, CORNER_PANEL, BLIND_FILLER_INNER,
                 CORNER_BACK_PANEL_B -> false;
        };
    }
}
