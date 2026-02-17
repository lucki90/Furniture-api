package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Typ segmentu w szafce wielosegmentowej (np. słupek).
 * Każdy segment może zawierać szuflady, drzwi lub otwarte półki.
 */
public enum SegmentTypeEnum {

    /**
     * Segment z szufladami.
     * Wymaga konfiguracji DrawerRequest (ilość szuflad, model systemu).
     */
    DRAWER,

    /**
     * Segment z drzwiami (i opcjonalnie półkami wewnątrz).
     * Może mieć ONE_DOOR lub TWO_DOORS jako frontType.
     */
    DOOR,

    /**
     * Segment otwarty bez frontu (tylko półki).
     * FrontType = OPEN.
     */
    OPEN_SHELF
}
