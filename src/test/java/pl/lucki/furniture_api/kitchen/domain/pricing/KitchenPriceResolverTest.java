package pl.lucki.furniture_api.kitchen.domain.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver.resolveNamedPrice;

@ExtendWith(MockitoExtension.class)
class KitchenPriceResolverTest {

    private static final String ENTRY_NAME = "COUNTERTOP.LAMINATE.MATERIAL";

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private PriceEntryDto priceEntryDto;

    @Test
    void whenFacadeIsNull_returnsMissing() {
        CatalogPriceResult result = resolveNamedPrice(ENTRY_NAME, null);

        assertThat(result.configured()).isFalse();
        assertThat(result.missingEntry()).isEqualTo(ENTRY_NAME);
        assertThat(result.price()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void whenPriceNotFoundInCatalog_returnsMissing() {
        when(priceCatalogFacade.getPriceByName(ENTRY_NAME)).thenReturn(Optional.empty());

        CatalogPriceResult result = resolveNamedPrice(ENTRY_NAME, priceCatalogFacade);

        assertThat(result.configured()).isFalse();
        assertThat(result.missingEntry()).isEqualTo(ENTRY_NAME);
    }

    @Test
    void whenPriceHasNoValue_returnsMissing() {
        when(priceCatalogFacade.getPriceByName(ENTRY_NAME)).thenReturn(Optional.of(priceEntryDto));
        when(priceEntryDto.hasPrice()).thenReturn(false);

        CatalogPriceResult result = resolveNamedPrice(ENTRY_NAME, priceCatalogFacade);

        assertThat(result.configured()).isFalse();
        assertThat(result.missingEntry()).isEqualTo(ENTRY_NAME);
    }

    @Test
    void whenPriceFound_returnsConfiguredWithPrice() {
        BigDecimal expectedPrice = BigDecimal.valueOf(15.50);
        when(priceCatalogFacade.getPriceByName(ENTRY_NAME)).thenReturn(Optional.of(priceEntryDto));
        when(priceEntryDto.hasPrice()).thenReturn(true);
        when(priceEntryDto.getPrice()).thenReturn(expectedPrice);

        CatalogPriceResult result = resolveNamedPrice(ENTRY_NAME, priceCatalogFacade);

        assertThat(result.configured()).isTrue();
        assertThat(result.price()).isEqualByComparingTo(expectedPrice);
        assertThat(result.missingEntry()).isNull();
    }
}
