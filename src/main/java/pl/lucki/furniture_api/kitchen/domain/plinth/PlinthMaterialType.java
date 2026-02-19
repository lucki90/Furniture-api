package pl.lucki.furniture_api.kitchen.domain.plinth;

/**
 * Typ materiału cokołu kuchennego.
 */
public enum PlinthMaterialType {
    /**
     * Cokół PVC - standardowy, odporny na wilgoć.
     * Dostępny w różnych kolorach, łatwy w montażu.
     */
    PVC,

    /**
     * Cokół MDF laminowany.
     * Estetyczny, ale mniej odporny na wilgoć.
     */
    MDF_LAMINATED,

    /**
     * Cokół aluminiowy.
     * Nowoczesny wygląd, bardzo trwały.
     */
    ALUMINUM,

    /**
     * Cokół z płyty wiórowej (taki sam materiał jak korpus).
     * Najtańszy, ale wymaga oklejenia.
     */
    CHIPBOARD
}
