package pl.lucki.furniture_api.domain.board.util;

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
    CORNER_PANEL,         // Ścianka narożna — pionowy panel strukturalny w wewnętrznym rogu szafki L-kształt
    BLIND_PANEL,          // Front ślepy — nieruchomy panel wypełniający boczną część szafki ślepej (Type B)
    BIFOLD_INNER_FRONT,   // Skrzydło wewnętrzne harmonijki (bifold) — łączone z zewnętrznym zawiasem 170°
    OVEN_APRON,           // Blenda piekarnika — dekoracyjna listwa nad otworem piekarnika (opcjonalna)
    OVEN_TRAY_FRONT       // Front szuflady niskiej pod piekarnikiem (materiał frontowy)
    // Dno i tył szuflady niskiej (BASE_DRAWER_NAME, BACK_DRAWER_NAME) — standardowe nazwy systemu szuflad
}
