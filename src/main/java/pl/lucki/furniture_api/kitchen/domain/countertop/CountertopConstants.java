package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Stałe dla kalkulacji blatów kuchennych.
 */
public final class CountertopConstants {

    private CountertopConstants() {
        // Utility class
    }

    /**
     * Maksymalna długość pojedynczego segmentu blatu w mm.
     * Standardowy blat laminowany ma długość 4100mm (z odpadem na cięcie).
     */
    public static final int MAX_SEGMENT_LENGTH_MM = 4100;

    /**
     * Minimalna długość segmentu blatu w mm.
     */
    public static final int MIN_SEGMENT_LENGTH_MM = 100;

    /**
     * Domyślna grubość blatu laminowanego w mm.
     */
    public static final int DEFAULT_LAMINATE_THICKNESS_MM = 38;

    /**
     * Domyślna grubość blatu drewnianego w mm.
     */
    public static final int DEFAULT_WOOD_THICKNESS_MM = 40;

    /**
     * Domyślna grubość blatu kamiennego w mm.
     */
    public static final int DEFAULT_STONE_THICKNESS_MM = 20;

    /**
     * Domyślne wysunięcie blatu przed front szafki w mm.
     */
    public static final int DEFAULT_FRONT_OVERHANG_MM = 30;

    /**
     * Standardowa głębokość szafki dolnej w mm.
     */
    public static final int STANDARD_BASE_CABINET_DEPTH_MM = 560;

    /**
     * Domyślna głębokość blatu w mm (głębokość szafki + wysunięcie).
     */
    public static final int DEFAULT_COUNTERTOP_DEPTH_MM = 600;

    /**
     * Próg grubości dla wyższych kosztów cięcia (> 20mm).
     */
    public static final int CUTTING_THICKNESS_THRESHOLD_MM = 20;

    /**
     * Liczba śrub łączeniowych na jedno złącze blatów.
     */
    public static final int JOIN_BOLTS_PER_JOINT = 2;

    /**
     * Klucz tłumaczenia dla komunikatu o podziale blatu.
     */
    public static final String SPLIT_NOTICE_MAX_LENGTH = "countertop.notice.split_max_length";
    public static final String SPLIT_NOTICE_TALL_CABINET = "countertop.notice.split_tall_cabinet";
}
