package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.CUTTING_THICKNESS_THRESHOLD_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.MAX_SEGMENT_LENGTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.SPLIT_NOTICE_MAX_LENGTH;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.SPLIT_NOTICE_TALL_CABINET;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.layout.CabinetPositionCalculator;
import pl.lucki.furniture_api.kitchen.domain.layout.RunSpan;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;

@Slf4j
@Service
public class CountertopCalculationService {

    private static final int LEGACY_DEFAULT_PLINTH_HEIGHT_MM = 100;
    private final PriceCatalogFacade priceCatalogFacade;
    private final CabinetPositionCalculator cabinetPositionCalculator;
    private final CountertopJoinComponents joinComponents;

    public CountertopCalculationService() {
        this(null, new CabinetPositionCalculator());
    }

    @Autowired
    public CountertopCalculationService(
            @Nullable PriceCatalogFacade priceCatalogFacade,
            CabinetPositionCalculator cabinetPositionCalculator) {
        this.priceCatalogFacade = priceCatalogFacade;
        this.cabinetPositionCalculator = cabinetPositionCalculator;
        this.joinComponents = new CountertopJoinComponents(priceCatalogFacade);
    }

    public CountertopResponse calculateCountertop(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int wallWidthMm) {
        return calculateCountertop(cabinets, request, wallWidthMm, LEGACY_DEFAULT_PLINTH_HEIGHT_MM);
    }

    public CountertopResponse calculateCountertop(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int wallWidthMm,
            int plinthHeightMm) {
        return calculateCountertop(cabinets, request, wallWidthMm, plinthHeightMm, CountertopRunConstraints.NONE);
    }

    public CountertopResponse calculateCountertop(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int wallWidthMm,
            int plinthHeightMm,
            CountertopRunConstraints constraints) {
        return calculateCountertop(cabinets, request, wallWidthMm, plinthHeightMm, constraints, 0);
    }

    /**
     * Blat ściany z ograniczeniami przebiegu z narożników ({@link CountertopRunConstraints}). Wirtualne podparcia
     * wyznaczają przebieg jak szafki z blatem; koniec wymuszony przez narożnik leży na złączu albo przy ścianie, więc
     * nie ma oklejania krawędzi bocznej. Przebieg, który po przycięciu znika, leży pod blatem sąsiedniej ściany — ściana
     * nie ma wtedy własnego blatu.
     *
     * @param cutAllowanceMm zapas na docięcie każdego końca formatki — wydłuża formatkę w rozkroju i wycenie
     *                       ({@code cutLengthMm}), nie zmienia przebiegu ani długości segmentu
     */
    public CountertopResponse calculateCountertop(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int wallWidthMm,
            int plinthHeightMm,
            CountertopRunConstraints constraints,
            int cutAllowanceMm) {

        CountertopRequest config = request != null ? request : CountertopRequest.builder().build();

        if (!config.isEnabled()) {
            return disabledCountertopResponse();
        }

        List<ProjectCabinetRequest> baseCabinets = findBaseCabinets(cabinets);
        List<RunSpan> supports = constraints.supports();
        if (baseCabinets.isEmpty() && supports.isEmpty()) {
            log.debug("No base cabinets found, countertop disabled");
            return disabledCountertopResponse();
        }

        RunTrim trim = constraints.trim();
        int computedStartX = calculateCountertopStartX(baseCabinets, supports, config);
        int computedEndX = calculateCountertopEndX(baseCabinets, supports, config, wallWidthMm);
        int countertopStartX = clamp(trim.startOr(computedStartX), wallWidthMm);
        int countertopEndX = clamp(trim.endOr(computedEndX), wallWidthMm);
        if (countertopEndX <= countertopStartX) {
            log.debug("Countertop run lies under the neighbouring wall countertop, no countertop on this wall");
            return disabledCountertopResponse();
        }

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.countertopMaterialPerM2(config.getMaterialType()));
        CatalogPriceResult cuttingPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(config.getMaterialType()));
        CatalogPriceResult edgingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.COUNTERTOP_EDGING_PER_METER);

        List<ProjectCabinetRequest> tallCabinets = findTallCabinets(cabinets);
        int totalLengthMm = config.getManualLengthMm() != null
                ? config.getManualLengthMm()
                : countertopEndX - countertopStartX;
        int depthMm = calculateDepthMm(baseCabinets, config);
        int maxBaseCorpusHeightMm = cabinetPositionCalculator.findMaxBaseCorpusHeight(cabinets);
        int computedCountertopHeightMm = plinthHeightMm + maxBaseCorpusHeightMm + config.getThicknessMm();

        List<CountertopSegmentResponse> segments = calculateSegments(
                new CountertopSegmentsRequest(
                        countertopStartX,
                        totalLengthMm,
                        depthMm,
                        config,
                        trim.startMm() != null,
                        trim.endMm() != null,
                        cutAllowanceMm,
                        tallCabinets,
                        materialPrice,
                        cuttingPrice,
                        edgingPrice));

        boolean wasSplit = segments.size() > 1;
        String splitReason = determineSplitReason(segments, tallCabinets);
        CountertopComponents countertopComponents = calculateComponents(segments, config);
        List<ComponentDto> components = countertopComponents.components();

        BigDecimal totalMaterialCost = segments.stream()
                .map(CountertopSegmentResponse::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCuttingCost = segments.stream()
                .map(CountertopSegmentResponse::getCuttingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalEdgingCost = segments.stream()
                .map(CountertopSegmentResponse::getEdgingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalComponentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(
                materialPrice, cuttingPrice, edgingPrice, countertopComponents.prices());
        BigDecimal totalCost = totalMaterialCost
                .add(totalCuttingCost)
                .add(totalEdgingCost)
                .add(totalComponentsCost);

        return CountertopResponse.builder()
                .enabled(true)
                .totalLengthMm(totalLengthMm)
                .depthMm(depthMm)
                .frontOverhangMm(config.getFrontOverhangMm())
                .backOverhangMm(config.getBackOverhangMm())
                .leftOverhangMm(config.getLeftOverhangMm())
                .rightOverhangMm(config.getRightOverhangMm())
                .thicknessMm(config.getThicknessMm())
                .maxBaseCorpusHeightMm(maxBaseCorpusHeightMm)
                .computedCountertopHeightMm(computedCountertopHeightMm)
                .materialType(config.getMaterialType())
                .colorCode(config.getColorCode())
                .segments(segments)
                .segmentCount(segments.size())
                .wasSplit(wasSplit)
                .splitReason(splitReason)
                .components(components)
                .totalMaterialCost(totalMaterialCost)
                .totalCuttingCost(totalCuttingCost)
                .totalEdgingCost(totalEdgingCost)
                .totalComponentsCost(totalComponentsCost)
                .totalCost(totalCost)
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    private List<ProjectCabinetRequest> findBaseCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(KitchenCabinetZoneResolver::requiresCountertop)
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    private List<ProjectCabinetRequest> findTallCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().interruptsCountertop())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    private int calculateCountertopStartX(
            List<ProjectCabinetRequest> baseCabinets,
            List<RunSpan> supports,
            CountertopRequest config) {
        int firstSupportX = IntStream.concat(
                        baseCabinets.stream().mapToInt(ProjectCabinetRequest::getPositionX),
                        supports.stream().mapToInt(RunSpan::startMm))
                .min()
                .orElse(0);
        return Math.max(0, firstSupportX - config.getLeftOverhangMm());
    }

    private int calculateCountertopEndX(
            List<ProjectCabinetRequest> baseCabinets,
            List<RunSpan> supports,
            CountertopRequest config,
            int wallWidthMm) {
        int lastSupportEndX = IntStream.concat(
                        baseCabinets.stream().mapToInt(cabinet -> cabinet.getPositionX() + cabinet.getWidth()),
                        supports.stream().mapToInt(RunSpan::endMm))
                .max()
                .orElse(0);
        return Math.min(wallWidthMm, lastSupportEndX + config.getRightOverhangMm());
    }

    private int calculateDepthMm(List<ProjectCabinetRequest> baseCabinets, CountertopRequest config) {
        return CountertopDepthResolver.depthMm(baseCabinets, config);
    }

    private static int clamp(int valueMm, int wallWidthMm) {
        return Math.max(0, Math.min(wallWidthMm, valueMm));
    }

    private List<CountertopSegmentResponse> calculateSegments(CountertopSegmentsRequest request) {

        List<CountertopSegmentResponse> segments = new ArrayList<>();
        List<int[]> ranges = splitByTallCabinets(
                request.startX(),
                request.startX() + request.totalLength(),
                request.tallCabinets());

        int segmentIndex = 0;
        for (int[] range : ranges) {
            int rangeStart = range[0];
            int rangeLength = range[1] - range[0];

            List<CountertopSegmentResponse> rangeSegments = splitByMaxLength(
                    segmentIndex,
                    rangeStart,
                    rangeLength,
                    request.depthMm(),
                    request.config(),
                    ranges.size() > 1,
                    request.cutAllowanceMm());

            segments.addAll(rangeSegments);
            segmentIndex += rangeSegments.size();
        }

        setJointTypes(segments, request.config());
        setEdgeTypes(segments, request);

        for (CountertopSegmentResponse segment : segments) {
            calculateSegmentCosts(
                    segment,
                    request.config(),
                    request.materialPrice(),
                    request.cuttingPrice(),
                    request.edgingPrice());
        }

        return segments;
    }

    private List<int[]> splitByTallCabinets(int startX, int endX, List<ProjectCabinetRequest> tallCabinets) {
        List<int[]> ranges = new ArrayList<>();

        int currentStart = startX;
        for (ProjectCabinetRequest tall : tallCabinets) {
            int tallStart = tall.getPositionX();
            int tallEnd = tallStart + tall.getWidth();

            if (tallStart > currentStart && tallStart < endX) {
                ranges.add(new int[]{currentStart, tallStart});
                currentStart = tallEnd;
            }
        }

        if (currentStart < endX) {
            ranges.add(new int[]{currentStart, endX});
        }

        return ranges;
    }

    /**
     * Segmenty przebiegu nie dłuższe niż płyta blatowa; formatka z zapasem na docięcie też musi się zmieścić na płycie.
     */
    private List<CountertopSegmentResponse> splitByMaxLength(
            int startIndex,
            int startX,
            int length,
            int depthMm,
            CountertopRequest config,
            boolean splitByTallCabinet,
            int cutAllowanceMm) {

        List<CountertopSegmentResponse> segments = new ArrayList<>();
        int currentX = startX;
        int remaining = length;
        int index = startIndex;
        int maxSegmentLengthMm = MAX_SEGMENT_LENGTH_MM - 2 * cutAllowanceMm;

        while (remaining > 0) {
            int segmentLength = Math.min(remaining, maxSegmentLengthMm);
            boolean hasNotice = remaining > maxSegmentLengthMm;
            String noticeKey = determineNoticeKey(hasNotice, splitByTallCabinet, index, startIndex);

            CountertopSegmentResponse segment = CountertopSegmentResponse.builder()
                    .segmentIndex(index)
                    .lengthMm(segmentLength)
                    .cutLengthMm(segmentLength + 2 * cutAllowanceMm)
                    .depthMm(depthMm)
                    .thicknessMm(config.getThicknessMm())
                    .materialType(config.getMaterialType())
                    .colorCode(config.getColorCode())
                    .positionX(currentX)
                    .positionY(0)
                    .hasUserNotice(hasNotice || (splitByTallCabinet && index == startIndex))
                    .userNoticeKey(noticeKey)
                    .build();

            segments.add(segment);

            currentX += segmentLength;
            remaining -= segmentLength;
            index++;
        }

        return segments;
    }

    private String determineNoticeKey(boolean hasNotice, boolean splitByTallCabinet, int index, int startIndex) {
        if (hasNotice) {
            return SPLIT_NOTICE_MAX_LENGTH;
        }
        if (splitByTallCabinet && index == startIndex) {
            return SPLIT_NOTICE_TALL_CABINET;
        }
        return null;
    }

    private void setJointTypes(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        for (int i = 0; i < segments.size(); i++) {
            CountertopSegmentResponse segment = segments.get(i);

            CountertopJointType leftJoint = determineLeftJointType(i, config);
            CountertopJointType rightJoint = determineRightJointType(i, segments.size(), config);

            segment.setLeftJointType(leftJoint);
            segment.setRightJointType(rightJoint);
        }
    }

    private CountertopJointType determineLeftJointType(int segmentIndex, CountertopRequest config) {
        if (segmentIndex == 0) {
            return CountertopJointType.NONE;
        }
        return config.getJointType() != CountertopJointType.NONE
                ? config.getJointType()
                : CountertopJointType.ALUMINUM_STRIP;
    }

    private CountertopJointType determineRightJointType(int segmentIndex, int totalSegments, CountertopRequest config) {
        if (segmentIndex == totalSegments - 1) {
            return CountertopJointType.NONE;
        }
        return config.getJointType() != CountertopJointType.NONE
                ? config.getJointType()
                : CountertopJointType.ALUMINUM_STRIP;
    }

    /**
     * Krawędzie segmentów: boczne tylko na końcach przebiegu, a na końcu przy złączu narożnym albo przy ścianie — bez
     * oklejania.
     */
    private void setEdgeTypes(List<CountertopSegmentResponse> segments, CountertopSegmentsRequest request) {
        CountertopRequest config = request.config();
        for (int i = 0; i < segments.size(); i++) {
            CountertopSegmentResponse segment = segments.get(i);
            boolean leftEnd = i == 0 && !request.startAtJoint();
            boolean rightEnd = i == segments.size() - 1 && !request.endAtJoint();

            segment.setFrontEdgeType(config.getFrontEdgeType());
            segment.setBackEdgeType(config.getBackEdgeType());
            segment.setLeftEdgeType(leftEnd ? config.getLeftEdgeType() : CountertopEdgeType.NONE);
            segment.setRightEdgeType(rightEnd ? config.getRightEdgeType() : CountertopEdgeType.NONE);
        }
    }

    private String determineSplitReason(List<CountertopSegmentResponse> segments,
            List<ProjectCabinetRequest> tallCabinets) {
        if (segments.size() <= 1) {
            return null;
        }

        boolean splitByLength = segments.stream()
                .anyMatch(s -> SPLIT_NOTICE_MAX_LENGTH.equals(s.getUserNoticeKey()));
        boolean splitByTall = !tallCabinets.isEmpty();

        if (splitByLength && splitByTall) {
            return "countertop.split.both";
        } else if (splitByLength) {
            return "countertop.split.max_length";
        } else if (splitByTall) {
            return "countertop.split.tall_cabinet";
        }

        return null;
    }

    /**
     * Komponenty blatu i ceny użyte do ich wyceny (do raportu brakujących pozycji cennika).
     */
    private record CountertopComponents(List<ComponentDto> components, List<CatalogPriceResult> prices) {
    }

    /**
     * Wycenione śruby i listwy łączeń na długości oraz oklejanie krawędzi (koszt oklejania jest w segmentach).
     */
    private CountertopComponents calculateComponents(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        List<ComponentDto> components = new ArrayList<>();
        List<CatalogPriceResult> prices = new ArrayList<>();

        int jointsCount = Math.max(0, segments.size() - 1);
        if (jointsCount > 0) {
            addPriced(joinComponents.joinBolts(jointsCount), components, prices);
        }

        if (config.getJointType() == CountertopJointType.ALUMINUM_STRIP && jointsCount > 0) {
            addPriced(joinComponents.straightStrips(jointsCount, config.getThicknessMm()), components, prices);
        }

        double edgingLengthMeters = calculateEdgingLength(segments);
        if (edgingLengthMeters > 0) {
            StandardComponentDto edging = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.COUNTERTOP_EDGE.name())
                    .model(config.getFrontEdgeType().name())
                    .translationKey("component.countertop_edge")
                    .quantity(edgingLengthMeters)
                    .build();
            components.add(edging);
        }

        return new CountertopComponents(components, prices);
    }

    private static void addPriced(
            CountertopJoinComponents.PricedComponent priced,
            List<ComponentDto> components,
            List<CatalogPriceResult> prices) {
        components.add(priced.component());
        prices.add(priced.price());
    }

    private double calculateEdgingLength(List<CountertopSegmentResponse> segments) {
        double totalMm = 0;

        for (CountertopSegmentResponse segment : segments) {
            if (segment.getFrontEdgeType() != null && segment.getFrontEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getLengthMm();
            }
            if (segment.getBackEdgeType() != null && segment.getBackEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getLengthMm();
            }
            if (segment.getLeftEdgeType() != null && segment.getLeftEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getDepthMm();
            }
            if (segment.getRightEdgeType() != null && segment.getRightEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getDepthMm();
            }
        }

        return totalMm / 1000.0;
    }

    private void calculateSegmentCosts(
            CountertopSegmentResponse segment,
            CountertopRequest config,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice,
            CatalogPriceResult edgingPrice) {

        BigDecimal areaM2 = BigDecimal.valueOf(segment.getCutLengthMm())
                .multiply(BigDecimal.valueOf(segment.getDepthMm()))
                .divide(BigDecimal.valueOf(1_000_000), 4, RoundingMode.HALF_UP);

        segment.setMaterialCost(areaM2.multiply(materialPrice.price()).setScale(2, RoundingMode.HALF_UP));
        segment.setMaterialPriceConfigured(materialPrice.configured());

        BigDecimal cuttingCost = calculateCuttingCost(segment, config, cuttingPrice.price());
        segment.setCuttingCost(cuttingCost);
        segment.setCuttingPriceConfigured(cuttingPrice.configured());

        double edgingLength = 0;
        if (segment.getFrontEdgeType() != null && segment.getFrontEdgeType() != CountertopEdgeType.NONE) {
            edgingLength += segment.getLengthMm();
        }
        if (segment.getLeftEdgeType() != null && segment.getLeftEdgeType() != CountertopEdgeType.NONE) {
            edgingLength += segment.getDepthMm();
        }
        if (segment.getRightEdgeType() != null && segment.getRightEdgeType() != CountertopEdgeType.NONE) {
            edgingLength += segment.getDepthMm();
        }

        segment.setEdgingCost(BigDecimal.valueOf(edgingLength / 1000.0)
                .multiply(edgingPrice.price())
                .setScale(2, RoundingMode.HALF_UP));
        segment.setEdgingPriceConfigured(edgingPrice.configured());

        segment.setTotalCost(segment.getMaterialCost()
                .add(segment.getCuttingCost())
                .add(segment.getEdgingCost()));
    }

    private BigDecimal calculateCuttingCost(
            CountertopSegmentResponse segment,
            CountertopRequest config,
            BigDecimal basePricePerMeter) {
        boolean thickCut = config.getThicknessMm() > CUTTING_THICKNESS_THRESHOLD_MM;
        int perimeterMm = 2 * (segment.getCutLengthMm() + segment.getDepthMm());
        double perimeterMeters = perimeterMm / 1000.0;
        BigDecimal cuttingPricePerMeter = thickCut
                ? basePricePerMeter.multiply(BigDecimal.valueOf(1.5))
                : basePricePerMeter;

        return BigDecimal.valueOf(perimeterMeters)
                .multiply(cuttingPricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private CatalogPriceResult resolveNamedPrice(String entryName) {
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }

    private List<String> missingEntries(
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice,
            CatalogPriceResult edgingPrice,
            List<CatalogPriceResult> componentPrices) {
        return Stream.concat(
                        Stream.of(materialPrice, cuttingPrice, edgingPrice),
                        componentPrices.stream())
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * Oblicza blat wyspy kuchennej z 4-stronnym overhangiem. Uwzględnia stronę adjacentToWall (peninsula) — overhang na
     * tym boku = 0, krawędź = NONE (ukryta pod ścianą). Nie obsługuje słupków (TALL_CABINET) na wyspie — wyspa to tylko
     * szafki dolne.
     *
     * @param wall     ściana typu ISLAND z polami islandDepthMm i adjacentToWall
     * @param cabinets szafki na wyspie (FRONT + BACK side); używane tylko do sprawdzenia czy wyspa jest zabudowana
     * @param request  konfiguracja blatu (overhangi, materiał, grubość itd.)
     * @return CountertopResponse z totalLengthMm = island width + L/R overhangs, depthMm = island depth + F/B overhangs
     */
    public CountertopResponse calculateIslandCountertop(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request) {
        return calculateIslandCountertop(wall, cabinets, request, LEGACY_DEFAULT_PLINTH_HEIGHT_MM);
    }

    public CountertopResponse calculateIslandCountertop(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int plinthHeightMm) {
        return calculateIslandCountertop(wall, cabinets, request, plinthHeightMm, 0);
    }

    /**
     * @param cutAllowanceMm zapas na docięcie każdego końca formatki (jak w {@code calculateCountertop})
     */
    public CountertopResponse calculateIslandCountertop(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int plinthHeightMm,
            int cutAllowanceMm) {

        CountertopRequest config = request != null ? request : CountertopRequest.builder().build();

        if (!config.isEnabled()) {
            return disabledCountertopResponse();
        }

        List<ProjectCabinetRequest> baseCabinets = findBaseCabinets(cabinets);
        if (baseCabinets.isEmpty()) {
            log.debug("No base cabinets on island, countertop disabled");
            return disabledCountertopResponse();
        }

        IslandAdjacentSideEnum adjacent = wall.getAdjacentToWall() != null
                ? wall.getAdjacentToWall()
                : IslandAdjacentSideEnum.NONE;

        int leftOverhang = adjacent == IslandAdjacentSideEnum.LEFT ? 0 : config.getLeftOverhangMm();
        int rightOverhang = adjacent == IslandAdjacentSideEnum.RIGHT ? 0 : config.getRightOverhangMm();
        int backOverhang = adjacent == IslandAdjacentSideEnum.BACK ? 0 : config.getBackOverhangMm();
        int frontOverhang = config.getFrontOverhangMm();

        int islandWidth = wall.getWidthMm();
        int islandDepth = wall.getIslandDepthMm() != null
                ? wall.getIslandDepthMm()
                : DEFAULT_COUNTERTOP_DEPTH_MM;
        int totalLength = islandWidth + leftOverhang + rightOverhang;
        int totalDepth = islandDepth + frontOverhang + backOverhang;
        int maxBaseCorpusHeightMm = cabinetPositionCalculator.findMaxBaseCorpusHeight(cabinets);
        int computedCountertopHeightMm = plinthHeightMm + maxBaseCorpusHeightMm + config.getThicknessMm();

        CatalogPriceResult materialPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.countertopMaterialPerM2(config.getMaterialType()));
        CatalogPriceResult cuttingPrice = resolveNamedPrice(
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(config.getMaterialType()));
        CatalogPriceResult edgingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.COUNTERTOP_EDGING_PER_METER);

        // Island: no tall cabinets, so single range split only by max length
        List<CountertopSegmentResponse> segments = splitByMaxLength(
                0, 0, totalLength, totalDepth, config, false, cutAllowanceMm);

        setJointTypes(segments, config);
        setIslandEdgeTypes(segments, config, adjacent);

        for (CountertopSegmentResponse segment : segments) {
            calculateSegmentCosts(segment, config, materialPrice, cuttingPrice, edgingPrice);
        }

        CountertopComponents countertopComponents = calculateComponents(segments, config);
        List<ComponentDto> components = countertopComponents.components();

        BigDecimal totalMaterialCost = segments.stream()
                .map(CountertopSegmentResponse::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCuttingCost = segments.stream()
                .map(CountertopSegmentResponse::getCuttingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalEdgingCost = segments.stream()
                .map(CountertopSegmentResponse::getEdgingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalComponentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(
                materialPrice, cuttingPrice, edgingPrice, countertopComponents.prices());
        BigDecimal totalCost = totalMaterialCost
                .add(totalCuttingCost)
                .add(totalEdgingCost)
                .add(totalComponentsCost);
        BigDecimal islandSurfaceM2 = BigDecimal.valueOf((long) totalLength * totalDepth)
                .divide(BigDecimal.valueOf(1_000_000L), 4, RoundingMode.HALF_UP);

        boolean wasSplit = segments.size() > 1;
        String splitReason = wasSplit ? "countertop.split.max_length" : null;

        return CountertopResponse.builder()
                .enabled(true)
                .totalLengthMm(totalLength)
                .depthMm(totalDepth)
                .frontOverhangMm(frontOverhang)
                .backOverhangMm(backOverhang)
                .leftOverhangMm(leftOverhang)
                .rightOverhangMm(rightOverhang)
                .thicknessMm(config.getThicknessMm())
                .maxBaseCorpusHeightMm(maxBaseCorpusHeightMm)
                .computedCountertopHeightMm(computedCountertopHeightMm)
                .materialType(config.getMaterialType())
                .colorCode(config.getColorCode())
                .islandSurfaceM2(islandSurfaceM2)
                .segments(segments)
                .segmentCount(segments.size())
                .wasSplit(wasSplit)
                .splitReason(splitReason)
                .components(components)
                .totalMaterialCost(totalMaterialCost)
                .totalCuttingCost(totalCuttingCost)
                .totalEdgingCost(totalEdgingCost)
                .totalComponentsCost(totalComponentsCost)
                .totalCost(totalCost)
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    private CountertopResponse disabledCountertopResponse() {
        return CountertopResponse.builder()
                .enabled(false)
                .pricingComplete(true)
                .missingPriceEntries(List.of())
                .build();
    }

    /**
     * Ustawia krawędzie dla segmentów blatu wyspy. - Krawędź front: zawsze widoczna (config.frontEdgeType) - Krawędź
     * back: NONE gdy adjacent=BACK (ukryta pod ścianą), inaczej config.backEdgeType - Krawędź left: NONE na
     * niepierwszym segmencie LUB gdy adjacent=LEFT, inaczej config.leftEdgeType - Krawędź right: NONE na nieostatnim
     * segmencie LUB gdy adjacent=RIGHT, inaczej config.rightEdgeType
     */
    private void setIslandEdgeTypes(
            List<CountertopSegmentResponse> segments,
            CountertopRequest config,
            IslandAdjacentSideEnum adjacent) {

        for (int i = 0; i < segments.size(); i++) {
            CountertopSegmentResponse segment = segments.get(i);

            segment.setFrontEdgeType(config.getFrontEdgeType());
            segment.setBackEdgeType(adjacent == IslandAdjacentSideEnum.BACK
                    ? CountertopEdgeType.NONE
                    : config.getBackEdgeType());
            segment.setLeftEdgeType((i == 0 && adjacent != IslandAdjacentSideEnum.LEFT)
                    ? config.getLeftEdgeType()
                    : CountertopEdgeType.NONE);
            segment.setRightEdgeType((i == segments.size() - 1 && adjacent != IslandAdjacentSideEnum.RIGHT)
                    ? config.getRightEdgeType()
                    : CountertopEdgeType.NONE);
        }
    }

    private record CountertopSegmentsRequest(
            int startX,
            int totalLength,
            int depthMm,
            CountertopRequest config,
            boolean startAtJoint,
            boolean endAtJoint,
            int cutAllowanceMm,
            List<ProjectCabinetRequest> tallCabinets,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice,
            CatalogPriceResult edgingPrice) {

    }
}
