package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;

/**
 * Serwis kalkulacji blendy górnej (listwa biegnąca nad wszystkimi szafkami wiszącymi).
 *
 * <p>Jeśli łączna długość blendy przekracza {@code MAX_SEGMENT_LENGTH_MM} (2800 mm),
 * blenda jest dzielona na segmenty — analogicznie do cokołu w {@code PlinthCalculationService}.
 *
 * <p>Brak zależności @Autowired — serwis przyjmuje wszystkie parametry jako argumenty,
 * co ułatwia testowanie (można wywołać {@code new UpperFillerCalculationService()} bez Mockito).
 */
@Slf4j
@Service
public class UpperFillerCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    /**
     * Maksymalna długość segmentu blendy górnej (mm) — limit standardowej płyty.
     */
    public static final int MAX_SEGMENT_LENGTH_MM = 2800;

    /**
     * Cena za m² płyty 18 mm (placeholder, docelowo z PriceCatalogFacade).
     */
    private static final BigDecimal PRICE_PER_M2 = BigDecimal.valueOf(80.0);

    /**
     * Cena cięcia za metr krawędzi (placeholder).
     */
    private static final BigDecimal PRICE_PER_M_CUTTING = BigDecimal.valueOf(2.0);

    /**
     * Oblicza blendę górną dla ściany.
     *
     * @param cabinets            wszystkie szafki na ścianie
     * @param upperFillerHeightMm wysokość blendy górnej (mm); 0 = brak blendy
     * @return wynik kalkulacji (disabled gdy brak szafek wiszących lub wysokość = 0)
     */
    public UpperFillerResponse calculateUpperFiller(
            List<ProjectCabinetRequest> cabinets,
            int upperFillerHeightMm) {

        if (upperFillerHeightMm <= 0) {
            log.debug("Upper filler disabled (height = {})", upperFillerHeightMm);
            return disabledResponse();
        }

        // Szafki wiszące (UPPER_*), posortowane wg positionX
        List<ProjectCabinetRequest> topCabinets = cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().isUpperCabinet())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();

        if (topCabinets.isEmpty()) {
            log.debug("Upper filler disabled (no upper cabinets)");
            return disabledResponse();
        }

        int startX = topCabinets.get(0).getPositionX();
        ProjectCabinetRequest lastCab = topCabinets.get(topCabinets.size() - 1);
        int endX = lastCab.getPositionX() + lastCab.getWidth();
        int totalLength = endX - startX;

        List<UpperFillerSegmentDto> segments = splitIntoSegments(startX, totalLength, upperFillerHeightMm);

        BigDecimal totalCost = segments.stream()
                .map(UpperFillerSegmentDto::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.debug("Upper filler: totalLength={}mm, segments={}, wasSplit={}",
                totalLength, segments.size(), segments.size() > 1);

        return UpperFillerResponse.builder()
                .enabled(true)
                .totalLengthMm(totalLength)
                .heightMm(upperFillerHeightMm)
                .segmentCount(segments.size())
                .wasSplit(segments.size() > 1)
                .segments(segments)
                .totalCost(totalCost)
                .build();
    }

    // ── private helpers ───────────────────────────────────────────────────────

    private List<UpperFillerSegmentDto> splitIntoSegments(
            int startX, int totalLength, int heightMm) {

        List<UpperFillerSegmentDto> result = new ArrayList<>();
        int currentX = startX;
        int remaining = totalLength;
        int index = 0;

        while (remaining > 0) {
            int segLen = Math.min(remaining, MAX_SEGMENT_LENGTH_MM);
            BigDecimal mat = calculateMaterialCost(segLen, heightMm);
            BigDecimal cut = calculateCuttingCost(segLen, heightMm);

            result.add(UpperFillerSegmentDto.builder()
                    .segmentIndex(index)
                    .positionX(currentX)
                    .lengthMm(segLen)
                    .heightMm(heightMm)
                    .requiresJoint(index > 0)
                    .materialCost(mat)
                    .cuttingCost(cut)
                    .totalCost(mat.add(cut))
                    .build());

            currentX += segLen;
            remaining -= segLen;
            index++;
        }

        return result;
    }

    /**
     * Koszt materiału = powierzchnia (m²) × cena za m².
     */
    private BigDecimal calculateMaterialCost(int lengthMm, int heightMm) {
        BigDecimal areaM2 = BigDecimal.valueOf((long) lengthMm * heightMm)
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);
        return areaM2.multiply(getCatalogPriceOrDefault(KitchenPriceCatalogKeys.UPPER_FILLER_BOARD_PER_M2, PRICE_PER_M2))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Koszt cięcia = obwód (m) × cena za metr.
     */
    private BigDecimal calculateCuttingCost(int lengthMm, int heightMm) {
        int perimeterMm = 2 * (lengthMm + heightMm);
        BigDecimal perimeterM = BigDecimal.valueOf(perimeterMm)
                .divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        return perimeterM.multiply(getCatalogPriceOrDefault(
                        KitchenPriceCatalogKeys.UPPER_FILLER_CUTTING_PER_METER,
                        PRICE_PER_M_CUTTING))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private UpperFillerResponse disabledResponse() {
        return UpperFillerResponse.builder()
                .enabled(false)
                .totalLengthMm(0)
                .heightMm(0)
                .segmentCount(0)
                .wasSplit(false)
                .segments(List.of())
                .totalCost(BigDecimal.ZERO)
                .build();
    }

    private BigDecimal getCatalogPriceOrDefault(String entryName, BigDecimal fallbackPrice) {
        if (priceCatalogFacade == null) {
            return fallbackPrice;
        }

        PriceEntryDto price = priceCatalogFacade.getPriceByName(entryName).orElse(null);
        if (price == null || !price.hasPrice()) {
            return fallbackPrice;
        }

        return price.getPrice();
    }

}
