package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;

@Slf4j
@Service
public class UpperFillerCalculationService {

    public static final int MAX_SEGMENT_LENGTH_MM = 2800;
    private PriceCatalogFacade priceCatalogFacade;

    public UpperFillerCalculationService() {
        this(null);
    }

    @Autowired
    public UpperFillerCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    public UpperFillerResponse calculateUpperFiller(
            List<ProjectCabinetRequest> cabinets,
            int upperFillerHeightMm) {

        if (upperFillerHeightMm <= 0) {
            log.debug("Upper filler disabled (height = {})", upperFillerHeightMm);
            return disabledResponse();
        }

        List<ProjectCabinetRequest> topCabinets = cabinets.stream()
                .filter(KitchenCabinetZoneResolver::isUpper)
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

        CatalogPriceResult materialPrice = resolveNamedPrice(KitchenPriceCatalogKeys.UPPER_FILLER_BOARD_PER_M2);
        CatalogPriceResult cuttingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.UPPER_FILLER_CUTTING_PER_METER);

        List<UpperFillerSegmentDto> segments = splitIntoSegments(
                startX, totalLength, upperFillerHeightMm, materialPrice, cuttingPrice);

        BigDecimal totalCost = segments.stream()
                .map(UpperFillerSegmentDto::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(materialPrice, cuttingPrice);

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
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    private List<UpperFillerSegmentDto> splitIntoSegments(
            int startX,
            int totalLength,
            int heightMm,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {

        List<UpperFillerSegmentDto> result = new ArrayList<>();
        int currentX = startX;
        int remaining = totalLength;
        int index = 0;

        while (remaining > 0) {
            int segLen = Math.min(remaining, MAX_SEGMENT_LENGTH_MM);
            BigDecimal mat = calculateMaterialCost(segLen, heightMm, materialPrice.price());
            BigDecimal cut = calculateCuttingCost(segLen, heightMm, cuttingPrice.price());

            result.add(UpperFillerSegmentDto.builder()
                    .segmentIndex(index)
                    .positionX(currentX)
                    .lengthMm(segLen)
                    .heightMm(heightMm)
                    .requiresJoint(index > 0)
                    .materialCost(mat)
                    .cuttingCost(cut)
                    .totalCost(mat.add(cut))
                    .materialPriceConfigured(materialPrice.configured())
                    .cuttingPriceConfigured(cuttingPrice.configured())
                    .build());

            currentX += segLen;
            remaining -= segLen;
            index++;
        }

        return result;
    }

    private BigDecimal calculateMaterialCost(int lengthMm, int heightMm, BigDecimal pricePerM2) {
        BigDecimal areaM2 = BigDecimal.valueOf((long) lengthMm * heightMm)
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);
        return areaM2.multiply(pricePerM2).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCuttingCost(int lengthMm, int heightMm, BigDecimal pricePerMeter) {
        int perimeterMm = 2 * (lengthMm + heightMm);
        BigDecimal perimeterM = BigDecimal.valueOf(perimeterMm)
                .divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        return perimeterM.multiply(pricePerMeter).setScale(2, RoundingMode.HALF_UP);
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
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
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
