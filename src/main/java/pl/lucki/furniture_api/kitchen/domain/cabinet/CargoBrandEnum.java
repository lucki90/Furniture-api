package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Supported cargo mechanism brands.
 */
public enum CargoBrandEnum {
    BLUM,
    GTV;

    public static CargoBrandEnum defaultBrand() {
        return BLUM;
    }
}
