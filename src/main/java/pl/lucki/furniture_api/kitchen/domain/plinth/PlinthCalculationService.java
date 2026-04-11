package pl.lucki.furniture_api.kitchen.domain.plinth;

import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.CLIPS_PER_CABINET;
import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.FEET_PER_CABINET;
import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.MAX_SEGMENT_LENGTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.SPLIT_NOTICE_MAX_LENGTH;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;

@Slf4j
@Service
public class PlinthCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    public PlinthResponse calculatePlinth(
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request) {

        PlinthRequest config = request != null ? request : PlinthRequest.builder().build();

        if (!config.isEnabled()) {
            return calculateFeetOnlyResponse(cabinets, config);
        }

        List<ProjectCabinetRequest> cabinetsWithPlinth = findCabinetsRequiringPlinth(cabinets);
        if (cabinetsWithPlinth.isEmpty()) {
            log.debug("No cabinets requiring plinth found, plinth disabled");
            return PlinthResponse.builder()
                    .enabled(false)
                    .pricingComplete(true)
                    .missingPriceEntries(List.of())
                    .build();
        }

        List<ProjectCabinetRequest> tallCabinets = findTallCabinets(cabinets);
        FeetType feetType = config.getFeetType();
        int plinthHeightMm = feetType.getPlinthHeightMm();
        int feetHeightMm = feetType.getFeetHeightMm();
        int totalLengthMm = config.getManualLengthMm() != null
                ? config.getManualLengthMm()
                : calculateTotalPlinthLength(cabinetsWithPlinth);

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(config.getMaterialType()));
        CatalogPriceResult cuttingPrice = requiresCutting(config.getMaterialType())
                ? resolveNamedPrice(KitchenPriceCatalogKeys.plinthCuttingPerCut(config.getMaterialType()))
                : CatalogPriceResult.notApplicable();

        List<PlinthSegmentResponse> segments = calculateSegments(
                cabinetsWithPlinth, tallCabinets, config, plinthHeightMm, materialPrice, cuttingPrice);

        boolean wasSplit = segments.size() > 1;
        String splitReason = determineSplitReason(segments, tallCabinets);
        List<ComponentDto> components = calculateComponents(cabinetsWithPlinth, segments, config);

        List<ProjectCabinetRequest> cabinetsForFeet = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();
        int totalFeetCount = cabinetsForFeet.stream()
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();
        int totalMountingClipCount = cabinetsForFeet.size() * CLIPS_PER_CABINET;

        BigDecimal totalMaterialCost = segments.stream()
                .map(PlinthSegmentResponse::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCuttingCost = segments.stream()
                .map(PlinthSegmentResponse::getCuttingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalComponentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(materialPrice, cuttingPrice);
        BigDecimal totalCost = totalMaterialCost
                .add(totalCuttingCost)
                .add(totalComponentsCost);

        return PlinthResponse.builder()
                .enabled(true)
                .feetType(feetType)
                .feetHeightMm(feetHeightMm)
                .plinthHeightMm(plinthHeightMm)
                .totalLengthMm(totalLengthMm)
                .materialType(config.getMaterialType())
                .colorCode(config.getColorCode())
                .setbackMm(config.getSetbackMm())
                .segments(segments)
                .segmentCount(segments.size())
                .wasSplit(wasSplit)
                .splitReason(splitReason)
                .components(components)
                .totalFeetCount(totalFeetCount)
                .totalMountingClipCount(totalMountingClipCount)
                .totalMaterialCost(totalMaterialCost)
                .totalCuttingCost(totalCuttingCost)
                .totalComponentsCost(totalComponentsCost)
                .totalCost(totalCost)
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    private PlinthResponse calculateFeetOnlyResponse(List<ProjectCabinetRequest> cabinets, PlinthRequest config) {
        List<ProjectCabinetRequest> cabinetsNeedingFeet = findCabinetsRequiringPlinth(cabinets).stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();

        if (cabinetsNeedingFeet.isEmpty()) {
            return PlinthResponse.builder()
                    .enabled(false)
                    .pricingComplete(true)
                    .missingPriceEntries(List.of())
                    .build();
        }

        FeetType feetType = config.getFeetType() != null ? config.getFeetType() : FeetType.FEET_100;
        int feetHeightMm = feetType.getFeetHeightMm();

        int feetCount = cabinetsNeedingFeet.stream()
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();

        ComponentDto feet = StandardComponentDto.builder()
                .category(ComponentCategoryEnum.FEET.name())
                .model(feetType.name())
                .translationKey("component.feet")
                .quantity(feetCount)
                .build();

        return PlinthResponse.builder()
                .enabled(false)
                .feetType(feetType)
                .feetHeightMm(feetHeightMm)
                .totalFeetCount(feetCount)
                .components(List.of(feet))
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
    }

    private List<ProjectCabinetRequest> findCabinetsRequiringPlinth(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().requiresPlinth())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    private List<ProjectCabinetRequest> findTallCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.TALL_CABINET)
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    private int calculateTotalPlinthLength(List<ProjectCabinetRequest> cabinets) {
        List<int[]> ranges = findContiguousPlinthRanges(cabinets);
        return ranges.stream().mapToInt(r -> r[1] - r[0]).sum();
    }

    private List<int[]> findContiguousPlinthRanges(List<ProjectCabinetRequest> sortedCabinets) {
        List<int[]> ranges = new ArrayList<>();
        if (sortedCabinets.isEmpty()) {
            return ranges;
        }

        int rangeStart = sortedCabinets.get(0).getPositionX();
        int currentEnd = sortedCabinets.get(0).getPositionX() + sortedCabinets.get(0).getWidth();

        for (int i = 1; i < sortedCabinets.size(); i++) {
            ProjectCabinetRequest cab = sortedCabinets.get(i);
            if (cab.getPositionX() > currentEnd) {
                ranges.add(new int[]{rangeStart, currentEnd});
                rangeStart = cab.getPositionX();
            }
            currentEnd = Math.max(currentEnd, cab.getPositionX() + cab.getWidth());
        }
        ranges.add(new int[]{rangeStart, currentEnd});
        return ranges;
    }

    private List<PlinthSegmentResponse> calculateSegments(
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            List<ProjectCabinetRequest> tallCabinets,
            PlinthRequest config,
            int plinthHeightMm,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {

        List<PlinthSegmentResponse> segments = new ArrayList<>();
        if (cabinetsWithPlinth.isEmpty()) {
            return segments;
        }

        List<int[]> ranges = findContiguousPlinthRanges(cabinetsWithPlinth);

        int segmentIndex = 0;
        for (int[] range : ranges) {
            int rangeStart = range[0];
            int rangeEnd = range[1];
            int rangeLength = rangeEnd - rangeStart;

            final int fRangeStart = rangeStart;
            final int fRangeEnd = rangeEnd;
            List<ProjectCabinetRequest> rangeCabinets = cabinetsWithPlinth.stream()
                    .filter(c -> c.getPositionX() >= fRangeStart
                            && c.getPositionX() + c.getWidth() <= fRangeEnd)
                    .toList();

            if (rangeLength <= MAX_SEGMENT_LENGTH_MM) {
                PlinthSegmentResponse segment = createSegment(
                        segmentIndex++, rangeStart, rangeLength, plinthHeightMm, config,
                        rangeCabinets.isEmpty() ? null : rangeCabinets.get(0).getCabinetId(),
                        rangeCabinets.isEmpty() ? null
                                : rangeCabinets.get(rangeCabinets.size() - 1).getCabinetId(),
                        rangeCabinets.size() * CLIPS_PER_CABINET,
                        false, null, materialPrice, cuttingPrice);
                segments.add(segment);
            } else {
                List<Integer> splitPoints = findOptimalSplitPoints(rangeCabinets, rangeLength);
                int currentStartX = rangeStart;

                for (int i = 0; i <= splitPoints.size(); i++) {
                    int segEndX = (i < splitPoints.size()) ? splitPoints.get(i) : rangeEnd;
                    int segLength = segEndX - currentStartX;
                    final int fStart = currentStartX;
                    final int fEnd = segEndX;
                    List<ProjectCabinetRequest> segCabinets = rangeCabinets.stream()
                            .filter(c -> c.getPositionX() >= fStart
                                    && c.getPositionX() + c.getWidth() <= fEnd)
                            .toList();
                    boolean requiresJoint = i > 0;
                    String noticeKey = i < splitPoints.size() ? SPLIT_NOTICE_MAX_LENGTH : null;

                    PlinthSegmentResponse seg = createSegment(
                            segmentIndex++, currentStartX, segLength, plinthHeightMm, config,
                            segCabinets.isEmpty() ? null : segCabinets.get(0).getCabinetId(),
                            segCabinets.isEmpty() ? null
                                    : segCabinets.get(segCabinets.size() - 1).getCabinetId(),
                            segCabinets.size() * CLIPS_PER_CABINET,
                            requiresJoint, noticeKey, materialPrice, cuttingPrice);
                    segments.add(seg);
                    currentStartX = segEndX;
                }
            }
        }

        return segments;
    }

    private List<Integer> findOptimalSplitPoints(List<ProjectCabinetRequest> cabinets, int totalLength) {
        List<Integer> splitPoints = new ArrayList<>();

        if (totalLength <= MAX_SEGMENT_LENGTH_MM) {
            return splitPoints;
        }

        List<Integer> cabinetEndPoints = cabinets.stream()
                .map(c -> c.getPositionX() + c.getWidth())
                .sorted()
                .toList();

        int startX = cabinets.get(0).getPositionX();
        int currentX = startX;
        int remaining = totalLength;

        while (remaining > MAX_SEGMENT_LENGTH_MM) {
            int targetSplitX = currentX + MAX_SEGMENT_LENGTH_MM;

            int bestSplitX = targetSplitX;
            boolean foundCabinetEnd = false;
            for (int endPoint : cabinetEndPoints) {
                if (endPoint > currentX && endPoint <= targetSplitX) {
                    bestSplitX = endPoint;
                    foundCabinetEnd = true;
                }
            }

            if (!foundCabinetEnd) {
                for (int endPoint : cabinetEndPoints) {
                    if (endPoint > targetSplitX) {
                        bestSplitX = endPoint;
                        break;
                    }
                }
            }

            splitPoints.add(bestSplitX);
            remaining -= (bestSplitX - currentX);
            currentX = bestSplitX;
        }

        return splitPoints;
    }

    private PlinthSegmentResponse createSegment(
            int index, int positionX, int lengthMm, int heightMm,
            PlinthRequest config, String startCabinetId, String endCabinetId,
            int clipCount, boolean requiresJoint, String noticeKey,
            CatalogPriceResult materialPrice, CatalogPriceResult cuttingPrice) {

        PlinthSegmentResponse segment = PlinthSegmentResponse.builder()
                .segmentIndex(index)
                .lengthMm(lengthMm)
                .heightMm(heightMm)
                .materialType(config.getMaterialType())
                .colorCode(config.getColorCode())
                .positionX(positionX)
                .setbackMm(config.getSetbackMm())
                .requiresJoint(requiresJoint)
                .startCabinetId(startCabinetId)
                .endCabinetId(endCabinetId)
                .mountingClipCount(clipCount)
                .build();

        calculateSegmentCosts(segment, config, materialPrice, cuttingPrice);
        return segment;
    }

    private String determineSplitReason(List<PlinthSegmentResponse> segments,
            List<ProjectCabinetRequest> tallCabinets) {
        if (segments.size() <= 1) {
            return null;
        }

        long lengthSplits = segments.stream()
                .filter(PlinthSegmentResponse::isRequiresJoint)
                .count();

        return lengthSplits > 0 ? "plinth.split.max_length" : null;
    }

    private List<ComponentDto> calculateComponents(
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            List<PlinthSegmentResponse> segments,
            PlinthRequest config) {

        List<ComponentDto> components = new ArrayList<>();

        List<ProjectCabinetRequest> cabinetsForComponents = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();

        int feetCount = cabinetsForComponents.stream()
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();
        if (feetCount > 0) {
            StandardComponentDto feet = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.FEET.name())
                    .model(config.getFeetType().name())
                    .translationKey("component.feet")
                    .quantity(feetCount)
                    .build();
            components.add(feet);
        }

        int clipCount = cabinetsForComponents.size() * CLIPS_PER_CABINET;
        if (clipCount > 0) {
            StandardComponentDto clips = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.PLINTH_CLIP.name())
                    .model("STANDARD")
                    .translationKey("component.plinth_clip")
                    .quantity(clipCount)
                    .build();
            components.add(clips);
        }

        int jointsCount = Math.max(0, segments.size() - 1);
        if (jointsCount > 0) {
            StandardComponentDto connectors = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.PLINTH_CONNECTOR.name())
                    .model(config.getMaterialType().name())
                    .translationKey("component.plinth_connector")
                    .quantity(jointsCount)
                    .build();
            components.add(connectors);
        }

        return components;
    }

    private void calculateSegmentCosts(
            PlinthSegmentResponse segment,
            PlinthRequest config,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {
        double lengthMeters = segment.getLengthMm() / 1000.0;
        segment.setMaterialCost(BigDecimal.valueOf(lengthMeters)
                .multiply(materialPrice.price())
                .setScale(2, RoundingMode.HALF_UP));
        segment.setMaterialPriceConfigured(materialPrice.configured());

        if (requiresCutting(config.getMaterialType())) {
            segment.setCuttingCost(cuttingPrice.price().multiply(BigDecimal.valueOf(2)).setScale(2, RoundingMode.HALF_UP));
        } else {
            segment.setCuttingCost(BigDecimal.ZERO);
        }
        segment.setCuttingPriceConfigured(cuttingPrice.configured());
        segment.setTotalCost(segment.getMaterialCost().add(segment.getCuttingCost()));
    }

    private boolean requiresCutting(PlinthMaterialType materialType) {
        return materialType == PlinthMaterialType.CHIPBOARD
                || materialType == PlinthMaterialType.MDF_LAMINATED;
    }

    private CatalogPriceResult resolveNamedPrice(String entryName) {
        if (priceCatalogFacade == null) {
            return CatalogPriceResult.missing(entryName);
        }

        PriceEntryDto price = priceCatalogFacade.getPriceByName(entryName).orElse(null);
        if (price == null || !price.hasPrice()) {
            return CatalogPriceResult.missing(entryName);
        }

        return CatalogPriceResult.configured(price.getPrice());
    }

    private List<String> missingEntries(CatalogPriceResult... results) {
        return java.util.Arrays.stream(results)
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }
}
