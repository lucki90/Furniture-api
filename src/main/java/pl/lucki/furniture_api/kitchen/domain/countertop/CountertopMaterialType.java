package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Typ materiału blatu kuchennego.
 * Różne materiały mają różne właściwości cięcia i łączenia.
 */
public enum CountertopMaterialType {
    /**
     * Blat laminowany (płyta wiórowa z laminatem) - standardowy, najczęściej używany.
     * Cięcie proste, łączenie na listewkę łączeniową lub łyżwę.
     */
    LAMINATE,

    /**
     * Blat z litego drewna (dębowy, bukowy itp.).
     * Wymaga obróbki olejowej, możliwość frezowania krawędzi.
     */
    SOLID_WOOD,

    /**
     * Blat kamienny (granit, marmur) - najdroższy w obróbce.
     * Wymaga specjalistycznego cięcia, najwyższe koszty.
     */
    STONE,

    /**
     * Blat z konglomeratu kwarcowego (Silestone, Caesarstone).
     * Podobny do kamienia, ale lżejszy i tańszy w obróbce.
     */
    QUARTZ_COMPOSITE,

    /**
     * Blat z płyty kompaktowej (Corian, Staron).
     * Możliwość bezszwowego łączenia, zaokrąglone krawędzie.
     */
    COMPACT
}
