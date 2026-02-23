package pl.lucki.furniture_api.domain.cabinet;

/**
 * Stałe domenowe definiujące dopuszczalne zakresy wymiarów i ilości dla szafek.
 * Używane w adnotacjach walidacji (@Min/@Max) w DTO oraz w walidatorach domenowych.
 */
public final class CabinetConstraints {

    // ============ WYMIARY SZAFKI ============
    public static final int HEIGHT_MIN = 100;
    public static final int HEIGHT_MAX = 2600;
    public static final int WIDTH_MIN = 100;
    public static final int WIDTH_MAX = 2400;
    public static final int DEPTH_MIN = 100;
    public static final int DEPTH_MAX = 800;

    // ============ PÓŁKI I SZUFLADY ============
    public static final int SHELF_QUANTITY_MIN = 0;
    public static final int SHELF_QUANTITY_MAX = 20;
    public static final int DRAWER_QUANTITY_MIN = 1;
    public static final int DRAWER_QUANTITY_MAX = 10;

    // ============ GRUBOŚĆ PŁYTY ============
    public static final int BOARD_THICKNESS_MIN = 8;
    public static final int BOARD_THICKNESS_MAX = 36;

    // ============ SEGMENTY (słupki) ============
    public static final int SEGMENT_HEIGHT_MIN = 100;
    public static final int SEGMENT_HEIGHT_MAX = 2400;
    public static final int SEGMENT_ORDER_MIN = 0;
    public static final int SEGMENT_ORDER_MAX = 10;

    // ============ SZAFKA NAROŻNA ============
    public static final int CORNER_WIDTH_MIN = 600;
    public static final int CORNER_WIDTH_MAX = 1000;
    public static final int CORNER_SHELF_QUANTITY_MAX = 4;

    private CabinetConstraints() {}
}
