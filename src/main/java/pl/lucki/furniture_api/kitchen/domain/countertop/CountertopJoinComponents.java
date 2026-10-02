package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.JOIN_BOLTS_PER_JOINT;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;

/**
 * Wycenione komponenty łączeń blatu: śruby blatowe i listwy aluminiowe — prosta przy łączeniu na długości
 * ({@link CountertopCalculationService}) i narożna w narożniku ({@link CornerCountertopCalculationService}). Jedno
 * miejsce reguły ilości i ceny dla obu rodzajów łączeń.
 */
final class CountertopJoinComponents {

    private final PriceCatalogFacade priceCatalogFacade;

    CountertopJoinComponents(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    /**
     * Komponent z ceną z cennika; brak ceny zostawia koszt 0 i nazwę brakującej pozycji w {@code price}.
     */
    record PricedComponent(ComponentDto component, CatalogPriceResult price) {
    }

    PricedComponent joinBolts(int jointsCount) {
        return priced(StandardComponentDto.builder()
                        .category(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name())
                        .model("STANDARD")
                        .translationKey("component.countertop_join_bolt")
                        .quantity(jointsCount * JOIN_BOLTS_PER_JOINT),
                KitchenPriceCatalogKeys.COUNTERTOP_JOIN_BOLT_PER_PIECE);
    }

    PricedComponent straightStrips(int jointsCount, int thicknessMm) {
        return priced(StandardComponentDto.builder()
                        .category(ComponentCategoryEnum.COUNTERTOP_STRIP.name())
                        .model("ALUMINUM_" + thicknessMm)
                        .translationKey("component.countertop_strip")
                        .quantity(jointsCount),
                KitchenPriceCatalogKeys.COUNTERTOP_STRAIGHT_STRIP_PER_PIECE);
    }

    PricedComponent cornerStrip(int thicknessMm) {
        return priced(StandardComponentDto.builder()
                        .category(ComponentCategoryEnum.COUNTERTOP_STRIP.name())
                        .model("ALUMINUM_CORNER_" + thicknessMm)
                        .translationKey("component.countertop_strip")
                        .quantity(1),
                KitchenPriceCatalogKeys.COUNTERTOP_CORNER_STRIP_PER_PIECE);
    }

    CatalogPriceResult resolve(String entryName) {
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }

    private PricedComponent priced(StandardComponentDto.StandardComponentDtoBuilder<?, ?> builder, String entryName) {
        CatalogPriceResult price = resolve(entryName);
        StandardComponentDto component = builder.build();
        if (price.configured()) {
            component.setPriceEntry(PriceEntryDto.builder().name(entryName).price(price.price()).build());
            component.setTotalPrice(price.price()
                    .multiply(BigDecimal.valueOf(component.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP));
        }
        return new PricedComponent(component, price);
    }
}
