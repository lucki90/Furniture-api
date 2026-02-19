package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Typ wykończenia krawędzi blatu (oklejina).
 * Określa jak wykończyć widoczne krawędzie blatu.
 */
public enum CountertopEdgeType {
    /**
     * Standardowa oklejina ABS/PVC (najtańsza).
     * Grubość typowo 0.5-2mm.
     */
    ABS_EDGE,

    /**
     * Oklejina drewniana (dla blatów drewnianych).
     */
    WOOD_EDGE,

    /**
     * Listewka aluminiowa zakończeniowa.
     * Estetyczna, chroni przed wilgocią.
     */
    ALUMINUM_EDGE,

    /**
     * Krawędź zaokrąglona (postforming).
     * Dla blatów laminowanych z zaokrągloną krawędzią od producenta.
     */
    POSTFORMED,

    /**
     * Krawędź frezowana (dla kamienia, composite).
     * Fazowana lub profilowa.
     */
    PROFILED,

    /**
     * Brak oklejiny (krawędź przy ścianie).
     */
    NONE
}
