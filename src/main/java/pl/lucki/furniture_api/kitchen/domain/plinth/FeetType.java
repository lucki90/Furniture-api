package pl.lucki.furniture_api.kitchen.domain.plinth;

/**
 * Typ nóżek szafki kuchennej.
 * Wysokość nóżek wpływa na wysokość cokołu (cokół = nóżki - 3mm).
 */
public enum FeetType {
    /**
     * Nóżki standardowe 100mm.
     * Cokół będzie miał 97mm wysokości.
     */
    FEET_100(100, 97),

    /**
     * Nóżki wyższe 150mm.
     * Cokół będzie miał 147mm wysokości.
     * Ułatwia sprzątanie pod szafkami.
     */
    FEET_150(150, 147);

    private final int feetHeightMm;
    private final int plinthHeightMm;

    FeetType(int feetHeightMm, int plinthHeightMm) {
        this.feetHeightMm = feetHeightMm;
        this.plinthHeightMm = plinthHeightMm;
    }

    public int getFeetHeightMm() {
        return feetHeightMm;
    }

    public int getPlinthHeightMm() {
        return plinthHeightMm;
    }
}
