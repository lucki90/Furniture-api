package pl.lucki.furniture_api.kitchen.domain.pricing;

import lombok.experimental.UtilityClass;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Utility for resolving named kitchen prices from the price catalog.
 *
 * <p>Centralises the repetitive pattern of null-checking PriceCatalogFacade
 * and mapping a price entry name to a {@link CatalogPriceResult}.
 * Previously duplicated in CountertopCalculationService, PlinthCalculationService,
 * EnclosureCalculationService, FillerPanelCalculationService and UpperFillerCalculationService.
 */
@UtilityClass
public class KitchenPriceResolver {

    /**
     * Resolves a named price from the catalog facade.
     *
     * @param entryName  catalog key, e.g. {@code "COUNTERTOP.LAMINATE.MATERIAL"}
     * @param facade     may be {@code null} when price catalog is not available
     * @return {@link CatalogPriceResult#configured(java.math.BigDecimal)} when found,
     *         {@link CatalogPriceResult#missing(String)} otherwise
     */
    public static CatalogPriceResult resolveNamedPrice(String entryName, PriceCatalogFacade facade) {
        if (facade == null) {
            return CatalogPriceResult.missing(entryName);
        }
        PriceEntryDto price = facade.getPriceByName(entryName).orElse(null);
        if (price == null || !price.hasPrice()) {
            return CatalogPriceResult.missing(entryName);
        }
        return CatalogPriceResult.configured(price.getPrice());
    }
}
