package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.FillerPanelRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Service calculating filler panels with material, cutting and edging costs.
 */
@Slf4j
@Service
public class FillerPanelCalculationService {

    public static final int MIN_WIDTH_MM = 20;
    public static final int MAX_WIDTH_MM = 300;

    private PriceCatalogFacade priceCatalogFacade;

    public FillerPanelCalculationService() {
        this(null);
    }

    @Autowired
    public FillerPanelCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    public FillerPanelResponse calculateFillerPanel(FillerPanelRequest request) {
        validateRequest(request);

        List<ComponentDto> components = calculateComponents(request);
        CatalogPriceResult materialPrice = resolveBoardPricePerM2(request);
        CatalogPriceResult cuttingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.FILLER_CUTTING_PER_METER);
        CatalogPriceResult veneerPrice = resolveNamedPrice(KitchenPriceCatalogKeys.FILLER_VENEER_PER_METER);

        BigDecimal materialCost = calculateMaterialCost(request, materialPrice.price());
        BigDecimal cuttingCost = calculateCuttingCost(request, cuttingPrice.price());
        BigDecimal veneerCost = calculateVeneerCost(request, veneerPrice.price());
        BigDecimal componentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(materialPrice, cuttingPrice, veneerPrice);
        BigDecimal totalCost = materialCost
                .add(cuttingCost)
                .add(veneerCost)
                .add(componentsCost);

        return FillerPanelResponse.builder()
                .fillerType(request.getFillerType())
                .widthMm(request.getWidthMm())
                .heightMm(request.getHeightMm())
                .thicknessMm(request.getThicknessMm())
                .positionX(request.getPositionX())
                .positionY(request.getPositionY())
                .materialCode(request.getMaterialCode())
                .colorCode(request.getColorCode())
                .adjacentCabinetId(request.getAdjacentCabinetId())
                .leftSide(request.isLeftSide())
                .components(components)
                .materialCost(materialCost)
                .cuttingCost(cuttingCost)
                .veneerCost(veneerCost)
                .componentsCost(componentsCost)
                .totalCost(totalCost)
                .materialPriceConfigured(materialPrice.configured())
                .cuttingPriceConfigured(cuttingPrice.configured())
                .veneerPriceConfigured(veneerPrice.configured())
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    public List<FillerPanelResponse> calculateFillerPanels(List<FillerPanelRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }

        return requests.stream()
                .map(this::calculateFillerPanel)
                .toList();
    }

    private void validateRequest(FillerPanelRequest request) {
        if (request.getWidthMm() < MIN_WIDTH_MM) {
            throw new KitchenServiceValidationException(
                    "ex.validation.kitchen.filler.width.too.small",
                    String.format("Filler panel width cannot be less than %dmm", MIN_WIDTH_MM),
                    Map.of(
                            "actualWidth", String.valueOf(request.getWidthMm()),
                            "minimumWidth", String.valueOf(MIN_WIDTH_MM)));
        }
        if (request.getWidthMm() > MAX_WIDTH_MM) {
            throw new KitchenServiceValidationException(
                    "ex.validation.kitchen.filler.width.too.large",
                    String.format("Filler panel width cannot exceed %dmm", MAX_WIDTH_MM),
                    Map.of(
                            "actualWidth", String.valueOf(request.getWidthMm()),
                            "maximumWidth", String.valueOf(MAX_WIDTH_MM)));
        }
    }

    private List<ComponentDto> calculateComponents(FillerPanelRequest request) {
        List<ComponentDto> components = new ArrayList<>();

        if (request.getVeneerShortEdges() > 0) {
            components.add(StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.VENEER.name())
                    .model("SHORT_EDGE")
                    .translationKey("component.veneer")
                    .quantity(request.getVeneerShortEdges() * (request.getWidthMm() / 1000.0))
                    .build());
        }

        if (request.getVeneerLongEdges() > 0) {
            components.add(StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.VENEER.name())
                    .model("LONG_EDGE")
                    .translationKey("component.veneer")
                    .quantity(request.getVeneerLongEdges() * (request.getHeightMm() / 1000.0))
                    .build());
        }

        return components;
    }

    private BigDecimal calculateVeneerCost(FillerPanelRequest request, BigDecimal pricePerMeter) {
        double shortEdgesMeters = request.getVeneerShortEdges() * (request.getWidthMm() / 1000.0);
        double longEdgesMeters = request.getVeneerLongEdges() * (request.getHeightMm() / 1000.0);
        double totalMeters = shortEdgesMeters + longEdgesMeters;

        return BigDecimal.valueOf(totalMeters)
                .multiply(pricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateMaterialCost(FillerPanelRequest request, BigDecimal pricePerM2) {
        BigDecimal areaM2 = BigDecimal.valueOf(request.getWidthMm())
                .multiply(BigDecimal.valueOf(request.getHeightMm()))
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);

        return areaM2.multiply(pricePerM2).setScale(2, RoundingMode.HALF_UP);
    }

    private CatalogPriceResult resolveBoardPricePerM2(FillerPanelRequest request) {
        if (request.getMaterialCode() == null || request.getColorCode() == null) {
            return CatalogPriceResult.missing(KitchenPriceCatalogKeys.fillerBoardDescriptor(
                    request.getMaterialCode(), request.getThicknessMm(), request.getColorCode()));
        }
        if (priceCatalogFacade == null) {
            return CatalogPriceResult.missing(KitchenPriceCatalogKeys.fillerBoardDescriptor(
                    request.getMaterialCode(), request.getThicknessMm(), request.getColorCode()));
        }

        PriceEntryDto price = priceCatalogFacade.getPrice(KitchenPriceCatalogKeys.fillerBoard(
                request.getMaterialCode(),
                request.getThicknessMm(),
                request.getColorCode())).orElse(null);

        if (price == null || !price.hasPrice()) {
            return CatalogPriceResult.missing(KitchenPriceCatalogKeys.fillerBoardDescriptor(
                    request.getMaterialCode(), request.getThicknessMm(), request.getColorCode()));
        }

        return CatalogPriceResult.configured(price.getPrice());
    }

    private BigDecimal calculateCuttingCost(FillerPanelRequest request, BigDecimal pricePerMeter) {
        int perimeterMm = 2 * (request.getWidthMm() + request.getHeightMm());
        double perimeterMeters = perimeterMm / 1000.0;

        return BigDecimal.valueOf(perimeterMeters)
                .multiply(pricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private CatalogPriceResult resolveNamedPrice(String entryName) {
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }

    private List<String> missingEntries(CatalogPriceResult... results) {
        return java.util.Arrays.stream(results)
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }
}
