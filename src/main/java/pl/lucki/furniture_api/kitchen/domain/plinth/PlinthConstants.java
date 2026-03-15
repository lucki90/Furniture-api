package pl.lucki.furniture_api.kitchen.domain.plinth;

/**
 * Stałe dla kalkulacji cokołów.
 */
public final class PlinthConstants {

    private PlinthConstants() {
        // Utility class
    }

    /**
     * Maksymalna długość pojedynczego segmentu cokołu w mm. Standardowy profil ma długość 2800mm.
     */
    public static final int MAX_SEGMENT_LENGTH_MM = 2800;

    /**
     * Minimalna długość segmentu cokołu w mm.
     */
    public static final int MIN_SEGMENT_LENGTH_MM = 100;

    /**
     * Standardowa grubość cokołu PVC w mm.
     */
    public static final int STANDARD_PVC_THICKNESS_MM = 16;

    /**
     * Standardowa grubość cokołu MDF w mm.
     */
    public static final int STANDARD_MDF_THICKNESS_MM = 18;

    /**
     * Domyślne cofnięcie cokołu od frontu szafki w mm.
     */
    public static final int DEFAULT_SETBACK_MM = 40;

    /**
     * Różnica między wysokością nóżek a wysokością cokołu w mm. Cokół jest o 3mm niższy od nóżek (luz na montaż).
     */
    public static final int FEET_TO_PLINTH_GAP_MM = 3;

    /**
     * Liczba uchwytów mocujących cokół na jedną szafkę.
     */
    public static final int CLIPS_PER_CABINET = 2;

    /**
     * Liczba nóżek na jedną szafkę.
     */
    public static final int FEET_PER_CABINET = 4;

    /**
     * Liczba nóżek na szafkę narożną (L-kształt).
     * 4 nóżki na obwodzie + 2 przy wewnętrznym narożniku = 6 łącznie.
     */
    public static final int FEET_PER_CORNER_CABINET = 6;

    /**
     * Klucz tłumaczenia dla komunikatu o podziale cokołu.
     */
    public static final String SPLIT_NOTICE_MAX_LENGTH = "plinth.notice.split_max_length";
    public static final String SPLIT_NOTICE_TALL_CABINET = "plinth.notice.split_tall_cabinet";
}
