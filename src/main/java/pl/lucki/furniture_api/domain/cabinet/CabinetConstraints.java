package pl.lucki.furniture_api.domain.cabinet;

/**
 * Stałe domenowe definiujące dopuszczalne zakresy wymiarów i ilości dla szafek. Używane w adnotacjach walidacji
 * (@Min/@Max) w DTO oraz w walidatorach domenowych.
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
    // Bean validation @Min/@Max na CornerCabinetRequest — soft bound dla obu Type A i Type B.
    // Per-type szczegółowa walidacja w CornerCabinetKitchenCabinetValidator:
    //   Type A base/upper: 600-1200 / 600-900 (różne per upperCabinet)
    //   Type B (BLIND/MAGIC/LE_MANS): 800-1200
    public static final int CORNER_WIDTH_MIN = 600;
    public static final int CORNER_WIDTH_MAX = 1200;
    public static final int CORNER_SHELF_QUANTITY_MAX = 4;

    // ============ SZAFKI WISZĄCE (UPPER) ============
    public static final int UPPER_HEIGHT_MIN = 300;
    public static final int UPPER_HEIGHT_MAX = 900;
    public static final int UPPER_WIDTH_MIN = 200;
    public static final int UPPER_WIDTH_MAX = 900;
    public static final int UPPER_DEPTH_MIN = 250;
    public static final int UPPER_DEPTH_MAX = 400;

    // ============ USTAWIENIA PROJEKTU ============
    public static final int PLINTH_HEIGHT_MIN = 80;
    public static final int PLINTH_HEIGHT_MAX = 200;
    public static final int PLINTH_HEIGHT_DEFAULT = 100;
    public static final int COUNTERTOP_THICKNESS_MIN = 18;
    public static final int COUNTERTOP_THICKNESS_MAX = 80;
    public static final int COUNTERTOP_THICKNESS_DEFAULT = 38;
    public static final int UPPER_FILLER_HEIGHT_MIN = 0;
    public static final int UPPER_FILLER_HEIGHT_MAX = 150;
    public static final int UPPER_FILLER_HEIGHT_DEFAULT = 100;
    public static final int MIN_WORKSPACE_GAP_MM = 450;

    private CabinetConstraints() {
    }
}
