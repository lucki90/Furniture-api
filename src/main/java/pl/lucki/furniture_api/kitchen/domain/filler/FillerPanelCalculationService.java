package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.kitchen.api.dto.request.FillerPanelRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Serwis kalkulacji blend (paneli wypełniających). Oblicza materiał, cięcie i oklejiny dla blend.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FillerPanelCalculationService {

    /**
     * Minimalna szerokość blendy w mm.
     */
    public static final int MIN_WIDTH_MM = 20;

    /**
     * Maksymalna szerokość blendy w mm.
     */
    public static final int MAX_WIDTH_MM = 300;

    /**
     * Oblicza pojedynczą blendę.
     *
     * @param request konfiguracja blendy
     * @return odpowiedź z kalkulacji blendy
     */
    public FillerPanelResponse calculateFillerPanel(FillerPanelRequest request) {
        validateRequest(request);

        // Oblicz komponenty (oklejiny, łączniki)
        List<ComponentDto> components = calculateComponents(request);

        // Oblicz koszty
        BigDecimal materialCost = calculateMaterialCost(request);
        BigDecimal cuttingCost = calculateCuttingCost(request);
        BigDecimal veneerCost = calculateVeneerCost(request);
        BigDecimal componentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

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
                .build();
    }

    /**
     * Oblicza listę blend.
     *
     * @param requests lista konfiguracji blend
     * @return lista odpowiedzi z kalkulacji
     */
    public List<FillerPanelResponse> calculateFillerPanels(List<FillerPanelRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }

        return requests.stream()
                .map(this::calculateFillerPanel)
                .toList();
    }

    /**
     * Waliduje request blendy.
     */
    private void validateRequest(FillerPanelRequest request) {
        if (request.getWidthMm() < MIN_WIDTH_MM) {
            throw new KitchenServiceValidationException(
                    "ex.validation.kitchen.filler.width.too.small",
                    String.format("Filler panel width cannot be less than %dmm", MIN_WIDTH_MM),
                    Map.of("actualWidth", String.valueOf(request.getWidthMm()),
                            "minimumWidth", String.valueOf(MIN_WIDTH_MM)));
        }
        if (request.getWidthMm() > MAX_WIDTH_MM) {
            throw new KitchenServiceValidationException(
                    "ex.validation.kitchen.filler.width.too.large",
                    String.format("Filler panel width cannot exceed %dmm", MAX_WIDTH_MM),
                    Map.of("actualWidth", String.valueOf(request.getWidthMm()),
                            "maximumWidth", String.valueOf(MAX_WIDTH_MM)));
        }
    }

    /**
     * Oblicza komponenty blendy (oklejiny, przyszłe łączniki).
     */
    private List<ComponentDto> calculateComponents(FillerPanelRequest request) {
        List<ComponentDto> components = new ArrayList<>();

        // Oklejiny - oblicz długość
        double veneerLength = calculateVeneerLength(request);
        if (veneerLength > 0) {
            StandardComponentDto veneer = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.VENEER.name())
                    .model(request.getThicknessMm() + "mm")
                    .translationKey("component.veneer")
                    .quantity(veneerLength / 1000.0) // w metrach
                    .build();
            components.add(veneer);
        }

        // Przygotowane na przyszłość: łączniki blend
        // if (requiresConnector(request)) {
        //     StandardComponentDto connector = StandardComponentDto.builder()
        //             .category(ComponentCategoryEnum.FILLER_CONNECTOR.name())
        //             .model("STANDARD")
        //             .translationKey("component.filler_connector")
        //             .quantity(1)
        //             .build();
        //     components.add(connector);
        // }

        return components;
    }

    /**
     * Oblicza całkowitą długość oklejiny w mm.
     */
    private double calculateVeneerLength(FillerPanelRequest request) {
        double total = 0;

        // Krótsze krawędzie (szerokość)
        total += request.getVeneerShortEdges() * request.getWidthMm();

        // Dłuższe krawędzie (wysokość)
        total += request.getVeneerLongEdges() * request.getHeightMm();

        return total;
    }

    /**
     * Oblicza koszt materiału (płyty).
     */
    private BigDecimal calculateMaterialCost(FillerPanelRequest request) {
        // Powierzchnia w m²
        BigDecimal areaM2 = BigDecimal.valueOf(request.getWidthMm())
                .multiply(BigDecimal.valueOf(request.getHeightMm()))
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);

        // Cena za m² - placeholder, TODO: integracja z PriceCatalogFacade
        BigDecimal pricePerM2 = BigDecimal.valueOf(80.0); // Płyta wiórowa 18mm

        return areaM2.multiply(pricePerM2).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Oblicza koszt cięcia.
     */
    private BigDecimal calculateCuttingCost(FillerPanelRequest request) {
        // Obwód w metrach
        int perimeterMm = 2 * (request.getWidthMm() + request.getHeightMm());
        double perimeterMeters = perimeterMm / 1000.0;

        // Cena za metr cięcia - placeholder
        BigDecimal pricePerMeter = BigDecimal.valueOf(2.0);

        return BigDecimal.valueOf(perimeterMeters)
                .multiply(pricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Oblicza koszt oklejiny.
     */
    private BigDecimal calculateVeneerCost(FillerPanelRequest request) {
        double veneerLengthMm = calculateVeneerLength(request);
        if (veneerLengthMm == 0) {
            return BigDecimal.ZERO;
        }

        double veneerLengthMeters = veneerLengthMm / 1000.0;

        // Cena za metr oklejiny - placeholder
        BigDecimal pricePerMeter = BigDecimal.valueOf(3.0);

        return BigDecimal.valueOf(veneerLengthMeters)
                .multiply(pricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
