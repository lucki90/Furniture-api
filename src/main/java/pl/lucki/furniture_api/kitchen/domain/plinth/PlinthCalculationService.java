package pl.lucki.furniture_api.kitchen.domain.plinth;

import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.CLIPS_PER_CABINET;
import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.FEET_PER_CABINET;
import static pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants.MAX_SEGMENT_LENGTH_MM;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@Slf4j
@Service
public class PlinthCalculationService {

    private static final int DEFAULT_ISLAND_DEPTH_MM = 900;
    private static final int DEFAULT_PLINTH_HEIGHT_MM = 100;

    private PriceCatalogFacade priceCatalogFacade;

    public PlinthCalculationService() {
        this(null);
    }

    @Autowired
    public PlinthCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    public PlinthResponse calculatePlinth(
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request) {
        return calculatePlinth(cabinets, request, RunTrim.NONE);
    }

    /**
     * Cokół ściany z końcami przebiegu wymuszonymi przez narożniki ({@link RunTrim}). Przycięcie zmienia tylko
     * geometrię skrajnych odcinków; przynależność szafek do odcinków (klipsy, szafki skrajne) zostaje bez zmian.
     */
    public PlinthResponse calculatePlinth(
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request,
            RunTrim trim) {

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

        int plinthHeightMm = resolvePlinthHeightMm(config);
        FeetType feetType = resolveFeetType(config, plinthHeightMm);
        int feetHeightMm = plinthHeightMm;
        List<PlinthRun> runs = plinthRuns(cabinetsWithPlinth, trim);
        int totalLengthMm = config.getManualLengthMm() != null
                ? config.getManualLengthMm()
                : runs.stream().mapToInt(PlinthRun::lengthMm).sum();

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(config.getMaterialType()));
        CatalogPriceResult cuttingPrice = requiresCutting(config.getMaterialType())
                ? resolveNamedPrice(KitchenPriceCatalogKeys.plinthCuttingPerCut(config.getMaterialType()))
                : CatalogPriceResult.notApplicable();

        List<PlinthSegmentResponse> segments = calculateSegments(
                runs, cabinetsWithPlinth, config, plinthHeightMm, materialPrice, cuttingPrice);

        boolean wasSplit = segments.size() > 1;
        String splitReason = determineSplitReason(segments);
        List<ComponentDto> components = calculateComponents(cabinetsWithPlinth, segments, config, feetType);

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

    public PlinthResponse calculatePlinth(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request) {

        if (wall != null && wall.getWallType() == WallTypeEnum.ISLAND) {
            return calculateIslandPlinth(wall, cabinets, request);
        }
        return calculatePlinth(cabinets, request);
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

        int plinthHeightMm = resolvePlinthHeightMm(config);
        FeetType feetType = resolveFeetType(config, plinthHeightMm);
        int feetHeightMm = plinthHeightMm;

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
                .plinthHeightMm(plinthHeightMm)
                .totalFeetCount(feetCount)
                .components(List.of(feet))
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
    }

    private PlinthResponse calculateIslandPlinth(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request) {

        PlinthRequest config = request != null ? request : PlinthRequest.builder().build();
        if (!config.isEnabled()) {
            return calculateFeetOnlyResponse(cabinets, config);
        }

        List<ProjectCabinetRequest> cabinetsWithPlinth = findCabinetsRequiringPlinth(cabinets);
        if (cabinetsWithPlinth.isEmpty()) {
            log.debug("No cabinets requiring island plinth found, plinth disabled");
            return PlinthResponse.builder()
                    .enabled(false)
                    .pricingComplete(true)
                    .missingPriceEntries(List.of())
                    .build();
        }

        int plinthHeightMm = resolvePlinthHeightMm(config);
        FeetType feetType = resolveFeetType(config, plinthHeightMm);
        int feetHeightMm = plinthHeightMm;

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(config.getMaterialType()));
        CatalogPriceResult cuttingPrice = requiresCutting(config.getMaterialType())
                ? resolveNamedPrice(KitchenPriceCatalogKeys.plinthCuttingPerCut(config.getMaterialType()))
                : CatalogPriceResult.notApplicable();

        IslandAdjacentSideEnum adjacentToWall = wall.getAdjacentToWall() != null
                ? wall.getAdjacentToWall()
                : IslandAdjacentSideEnum.NONE;
        int islandWidthMm = wall.getWidthMm();
        int islandDepthMm = wall.getIslandDepthMm() != null
                ? wall.getIslandDepthMm()
                : DEFAULT_ISLAND_DEPTH_MM;

        List<PlinthSegmentResponse> segments = new ArrayList<>();
        int segmentIndex = 0;
        int visibleSides = 0;

        segmentIndex = addIslandSideSegments(
                segments, segmentIndex, islandWidthMm, plinthHeightMm, config, materialPrice, cuttingPrice);
        visibleSides++;

        if (adjacentToWall != IslandAdjacentSideEnum.BACK) {
            segmentIndex = addIslandSideSegments(
                    segments, segmentIndex, islandWidthMm, plinthHeightMm, config, materialPrice, cuttingPrice);
            visibleSides++;
        }

        if (adjacentToWall != IslandAdjacentSideEnum.LEFT && !Boolean.TRUE.equals(wall.getLeftSidePanelEnabled())) {
            segmentIndex = addIslandSideSegments(
                    segments, segmentIndex, islandDepthMm, plinthHeightMm, config, materialPrice, cuttingPrice);
            visibleSides++;
        }

        if (adjacentToWall != IslandAdjacentSideEnum.RIGHT && !Boolean.TRUE.equals(wall.getRightSidePanelEnabled())) {
            addIslandSideSegments(
                    segments, segmentIndex, islandDepthMm, plinthHeightMm, config, materialPrice, cuttingPrice);
            visibleSides++;
        }

        List<ComponentDto> components = calculateIslandComponents(cabinetsWithPlinth, segments, visibleSides, config,
                feetType);
        int totalFeetCount = countFeet(cabinetsWithPlinth);
        int totalMountingClipCount = countMountingClips(cabinetsWithPlinth);
        int totalLengthMm = segments.stream().mapToInt(PlinthSegmentResponse::getLengthMm).sum();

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
                .wasSplit(segments.size() > visibleSides)
                .splitReason(segments.size() > visibleSides ? "plinth.split.max_length" : null)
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

    private int resolvePlinthHeightMm(PlinthRequest config) {
        if (config.getHeightMm() != null) {
            return config.getHeightMm();
        }
        if (config.getFeetType() != null) {
            return config.getFeetType().getNominalHeightMm();
        }
        return DEFAULT_PLINTH_HEIGHT_MM;
    }

    private FeetType resolveFeetType(PlinthRequest config, int plinthHeightMm) {
        if (config.getHeightMm() != null) {
            return FeetType.pickForHeight(plinthHeightMm);
        }
        if (config.getFeetType() != null) {
            return config.getFeetType();
        }
        return FeetType.pickForHeight(plinthHeightMm);
    }

    private List<ProjectCabinetRequest> findCabinetsRequiringPlinth(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(KitchenCabinetZoneResolver::requiresPlinth)
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    private int addIslandSideSegments(
            List<PlinthSegmentResponse> segments,
            int segmentIndex,
            int lengthMm,
            int plinthHeightMm,
            PlinthRequest config,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {
        int currentX = 0;
        int remaining = lengthMm;
        int nextIndex = segmentIndex;

        while (remaining > 0) {
            int segmentLength = Math.min(remaining, MAX_SEGMENT_LENGTH_MM);
            segments.add(buildSegment(
                    new PlinthSegmentBuildRequest(
                            nextIndex++,
                            currentX,
                            segmentLength,
                            plinthHeightMm,
                            config,
                            null,
                            null,
                            0,
                            currentX > 0,
                            materialPrice,
                            cuttingPrice)));
            currentX += segmentLength;
            remaining -= segmentLength;
        }

        return nextIndex;
    }

    /**
     * Ciągłe zakresy cokołu pod szafkami z przycięciem skrajnych końców przez narożniki. Zakres, który po przycięciu
     * nie ma długości, jest pomijany.
     */
    private List<PlinthRun> plinthRuns(List<ProjectCabinetRequest> cabinets, RunTrim trim) {
        List<PlinthRun> runs = new ArrayList<>(findContiguousPlinthRanges(cabinets).stream()
                .map(range -> new PlinthRun(range[0], range[1], range[0], range[1]))
                .toList());
        if (runs.isEmpty() || trim.isNone()) {
            return runs;
        }
        if (trim.startMm() != null) {
            runs.set(0, runs.get(0).withStartMm(trim.startMm()));
        }
        if (trim.endMm() != null) {
            int last = runs.size() - 1;
            runs.set(last, runs.get(last).withEndMm(trim.endMm()));
        }
        return runs.stream().filter(run -> run.lengthMm() > 0).toList();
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
            List<PlinthRun> runs,
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            PlinthRequest config,
            int plinthHeightMm,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {

        List<PlinthSegmentResponse> segments = new ArrayList<>();
        if (cabinetsWithPlinth.isEmpty()) {
            return segments;
        }

        int segmentIndex = 0;
        for (PlinthRun run : runs) {
            segmentIndex = addSegmentsForRange(
                    segments,
                    segmentIndex,
                    run,
                    cabinetsWithPlinth,
                    config,
                    plinthHeightMm,
                    materialPrice,
                    cuttingPrice);
        }

        return segments;
    }

    private int addSegmentsForRange(
            List<PlinthSegmentResponse> segments,
            int segmentIndex,
            PlinthRun run,
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            PlinthRequest config,
            int plinthHeightMm,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {
        int rangeStart = run.startMm();
        int rangeLength = run.lengthMm();
        List<ProjectCabinetRequest> rangeCabinets = filterCabinetsInRange(
                cabinetsWithPlinth, run.memberStartMm(), run.memberEndMm());

        if (rangeLength <= MAX_SEGMENT_LENGTH_MM) {
            segments.add(buildSegment(
                    new PlinthSegmentBuildRequest(
                            segmentIndex,
                            rangeStart,
                            rangeLength,
                            plinthHeightMm,
                            config,
                            firstCabinetId(rangeCabinets),
                            lastCabinetId(rangeCabinets),
                            rangeCabinets.size() * CLIPS_PER_CABINET,
                            false,
                            materialPrice,
                            cuttingPrice)));
            return segmentIndex + 1;
        }

        return addSplitSegments(
                segments,
                segmentIndex,
                run,
                plinthHeightMm,
                config,
                rangeCabinets,
                materialPrice,
                cuttingPrice);
    }

    @SuppressWarnings("java:S107")
    private int addSplitSegments(
            List<PlinthSegmentResponse> segments,
            int segmentIndex,
            PlinthRun run,
            int plinthHeightMm,
            PlinthRequest config,
            List<ProjectCabinetRequest> rangeCabinets,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {
        List<Integer> splitPoints = findOptimalSplitPoints(rangeCabinets, run.startMm(), run.lengthMm());
        int currentStartX = run.startMm();
        int nextIndex = segmentIndex;

        for (int i = 0; i <= splitPoints.size(); i++) {
            boolean lastSegment = i == splitPoints.size();
            int segEndX = lastSegment ? run.endMm() : splitPoints.get(i);
            // Przycięty koniec przebiegu nie zmienia przynależności skrajnych szafek do odcinka.
            int memberStartX = i == 0 ? Math.min(currentStartX, run.memberStartMm()) : currentStartX;
            int memberEndX = lastSegment ? Math.max(segEndX, run.memberEndMm()) : segEndX;
            List<ProjectCabinetRequest> segCabinets = filterCabinetsInRange(rangeCabinets, memberStartX, memberEndX);
            segments.add(buildSegment(
                    new PlinthSegmentBuildRequest(
                            nextIndex++,
                            currentStartX,
                            segEndX - currentStartX,
                            plinthHeightMm,
                            config,
                            firstCabinetId(segCabinets),
                            lastCabinetId(segCabinets),
                            segCabinets.size() * CLIPS_PER_CABINET,
                            i > 0,
                            materialPrice,
                            cuttingPrice)));
            currentStartX = segEndX;
        }

        return nextIndex;
    }

    private List<ProjectCabinetRequest> filterCabinetsInRange(
            List<ProjectCabinetRequest> cabinets,
            int startInclusive,
            int endInclusive) {
        return cabinets.stream()
                .filter(c -> c.getPositionX() >= startInclusive
                        && c.getPositionX() + c.getWidth() <= endInclusive)
                .toList();
    }

    private String firstCabinetId(List<ProjectCabinetRequest> cabinets) {
        return cabinets.isEmpty() ? null : cabinets.get(0).getCabinetId();
    }

    private String lastCabinetId(List<ProjectCabinetRequest> cabinets) {
        return cabinets.isEmpty() ? null : cabinets.get(cabinets.size() - 1).getCabinetId();
    }

    private List<Integer> findOptimalSplitPoints(List<ProjectCabinetRequest> cabinets, int startX, int totalLength) {
        List<Integer> splitPoints = new ArrayList<>();

        if (totalLength <= MAX_SEGMENT_LENGTH_MM) {
            return splitPoints;
        }

        List<Integer> cabinetEndPoints = cabinets.stream()
                .map(c -> c.getPositionX() + c.getWidth())
                .sorted()
                .toList();

        int currentX = startX;
        int remaining = totalLength;

        while (remaining > MAX_SEGMENT_LENGTH_MM) {
            int targetSplitX = currentX + MAX_SEGMENT_LENGTH_MM;

            int bestSplitX = chooseSplitPoint(cabinetEndPoints, currentX, targetSplitX);

            splitPoints.add(bestSplitX);
            remaining -= (bestSplitX - currentX);
            currentX = bestSplitX;
        }

        return splitPoints;
    }

    private int chooseSplitPoint(List<Integer> cabinetEndPoints, int currentX, int targetSplitX) {
        Integer cabinetEndWithinRange = lastCabinetEndWithin(cabinetEndPoints, currentX, targetSplitX);
        if (cabinetEndWithinRange != null) {
            return cabinetEndWithinRange;
        }
        Integer firstAfterTarget = firstCabinetEndAfter(cabinetEndPoints, targetSplitX);
        return firstAfterTarget != null ? firstAfterTarget : targetSplitX;
    }

    private Integer lastCabinetEndWithin(List<Integer> cabinetEndPoints, int currentX, int targetSplitX) {
        Integer result = null;
        for (int endPoint : cabinetEndPoints) {
            if (endPoint > currentX && endPoint <= targetSplitX) {
                result = endPoint;
            }
        }
        return result;
    }

    private Integer firstCabinetEndAfter(List<Integer> cabinetEndPoints, int targetSplitX) {
        for (int endPoint : cabinetEndPoints) {
            if (endPoint > targetSplitX) {
                return endPoint;
            }
        }
        return null;
    }

    private PlinthSegmentResponse buildSegment(PlinthSegmentBuildRequest input) {

        PlinthSegmentResponse segment = PlinthSegmentResponse.builder()
                .segmentIndex(input.index())
                .lengthMm(input.lengthMm())
                .heightMm(input.heightMm())
                .materialType(input.config().getMaterialType())
                .colorCode(input.config().getColorCode())
                .positionX(input.positionX())
                .setbackMm(input.config().getSetbackMm())
                .requiresJoint(input.requiresJoint())
                .startCabinetId(input.startCabinetId())
                .endCabinetId(input.endCabinetId())
                .mountingClipCount(input.clipCount())
                .build();

        calculateSegmentCosts(segment, input.config(), input.materialPrice(), input.cuttingPrice());
        return segment;
    }

    private String determineSplitReason(List<PlinthSegmentResponse> segments) {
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
            PlinthRequest config,
            FeetType feetType) {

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
                    .model(feetType.name())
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

    private List<ComponentDto> calculateIslandComponents(
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            List<PlinthSegmentResponse> segments,
            int visibleSides,
            PlinthRequest config,
            FeetType feetType) {

        List<ComponentDto> components = new ArrayList<>();

        int feetCount = countFeet(cabinetsWithPlinth);
        if (feetCount > 0) {
            StandardComponentDto feet = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.FEET.name())
                    .model(feetType.name())
                    .translationKey("component.feet")
                    .quantity(feetCount)
                    .build();
            components.add(feet);
        }

        int clipCount = countMountingClips(cabinetsWithPlinth);
        if (clipCount > 0) {
            StandardComponentDto clips = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.PLINTH_CLIP.name())
                    .model("STANDARD")
                    .translationKey("component.plinth_clip")
                    .quantity(clipCount)
                    .build();
            components.add(clips);
        }

        int jointsCount = Math.max(0, segments.size() - visibleSides);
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

    private int countFeet(List<ProjectCabinetRequest> cabinetsWithPlinth) {
        return cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();
    }

    private int countMountingClips(List<ProjectCabinetRequest> cabinetsWithPlinth) {
        return (int) cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .count() * CLIPS_PER_CABINET;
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
            segment.setCuttingCost(
                    cuttingPrice.price().multiply(BigDecimal.valueOf(2)).setScale(2, RoundingMode.HALF_UP));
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
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }

    private List<String> missingEntries(CatalogPriceResult... results) {
        return java.util.Arrays.stream(results)
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * Ciągły przebieg cokołu: geometria (po przycięciu w narożniku) i granice przynależności szafek (bez przycięcia).
     */
    private record PlinthRun(int startMm, int endMm, int memberStartMm, int memberEndMm) {

        int lengthMm() {
            return endMm - startMm;
        }

        PlinthRun withStartMm(int value) {
            return new PlinthRun(value, endMm, memberStartMm, memberEndMm);
        }

        PlinthRun withEndMm(int value) {
            return new PlinthRun(startMm, value, memberStartMm, memberEndMm);
        }
    }

    private record PlinthSegmentBuildRequest(
            int index,
            int positionX,
            int lengthMm,
            int heightMm,
            PlinthRequest config,
            String startCabinetId,
            String endCabinetId,
            int clipCount,
            boolean requiresJoint,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {

    }
}
