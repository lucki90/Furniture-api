package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Typ segmentu w szafce wielosegmentowej (np. słupek). Każdy segment może zawierać szuflady, drzwi lub otwarte półki.
 */
public enum SegmentTypeEnum {

    /**
     * Segment z szufladami. Wymaga konfiguracji DrawerRequest (ilość szuflad, model systemu).
     */
    DRAWER,

    /**
     * Segment z drzwiami (i opcjonalnie półkami wewnątrz). Może mieć ONE_DOOR lub TWO_DOORS jako frontType.
     */
    DOOR,

    /**
     * Segment otwarty bez frontu (tylko półki). FrontType = OPEN.
     */
    OPEN_SHELF,

    /**
     * Segment na wbudowany piekarnik (szafka słupkowa TALL_OVEN). Brak frontu (FrontType = OPEN) — otwór wypełnia
     * sprzęt. Górna i dolna przegroda (SEGMENT_DIVIDER_NAME) służą jako listwy montażowe. Brak półek (shelfQuantity =
     * 0).
     */
    OVEN,

    /**
     * Segment na wbudowaną mikrofalówkę (szafka słupkowa TALL_OVEN). Brak frontu (FrontType = OPEN) — otwór wypełnia
     * sprzęt. Brak półek (shelfQuantity = 0).
     */
    MICROWAVE,

    /**
     * Wnęka na zmywarkę do zabudowy w słupku (zmywarka podniesiona). Front segmentu mocowany do drzwi zmywarki — bez
     * zawiasów; brak półek i pleców za wnęką (przyłącza). Szerokość sprzętu: {@code SegmentRequest.dishwasherType}.
     */
    DISHWASHER,
    /**
     * Segment sekcji lodówki w zabudowie (BASE_FRIDGE z sekcjami nad lodówką). Zawiera front lodówki (ONE_DOOR lub
     * FRIDGE_TWO_DOORS) na podstawie frontType. Generowany automatycznie przez BaseFridgeKitchenCabinetPreparer — NIE
     * pojawia się w formularzu UI. Wysokość segmentu = całkowita wysokość szafki − suma wysokości sekcji górnych.
     */
    FRIDGE_BUILT_IN
}
