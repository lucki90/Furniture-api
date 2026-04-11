package pl.lucki.furniture_api.kitchen.domain.pricing;

import java.math.BigDecimal;

/**
 * Result of a kitchen pricing catalog lookup.
 */
public record CatalogPriceResult(BigDecimal price, boolean configured, String missingEntry) {

    public static CatalogPriceResult configured(BigDecimal price) {
        return new CatalogPriceResult(price, true, null);
    }

    public static CatalogPriceResult missing(String missingEntry) {
        return new CatalogPriceResult(BigDecimal.ZERO, false, missingEntry);
    }

    public static CatalogPriceResult notApplicable() {
        return new CatalogPriceResult(BigDecimal.ZERO, true, null);
    }
}
