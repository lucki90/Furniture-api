package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Typ łączenia blatów w narożniku lub przy dłuższych odcinkach.
 */
public enum CountertopJointType {
    /**
     * Łączenie na listewkę łączeniową aluminiową.
     * Standardowe, widoczna listewka. Najprostsze i najtańsze.
     */
    ALUMINUM_STRIP,

    /**
     * Łączenie na łyżwę (skos 45° lub trapez).
     * Wymaga precyzyjnego cięcia, klejone na styk. Estetyczne, prawie niewidoczne.
     */
    MITER_JOINT,

    /**
     * Łączenie bezszwowe (tylko dla compact/corian).
     * Specjalistyczne klejenie, szlifowanie - efekt jednorodnej powierzchni.
     */
    SEAMLESS,

    /**
     * Brak łączenia - pojedynczy odcinek blatu.
     */
    NONE
}
