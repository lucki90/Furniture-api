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

/**
 * Serwis kalkulacji cokołów kuchennych. Oblicza segmenty cokołu, nóżki i koszty.
 */
@Slf4j
@Service
public class PlinthCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    /**
     * Oblicza cokół dla ściany na podstawie szafek dolnych i słupków.
     *
     * @param cabinets lista szafek na ścianie
     * @param request  konfiguracja cokołu (może być null - użyte domyślne)
     * @return odpowiedź z kalkulacji cokołu
     */
    public PlinthResponse calculatePlinth(
            List<ProjectCabinetRequest> cabinets,
            PlinthRequest request) {

        // Użyj domyślnych wartości jeśli brak konfiguracji
        PlinthRequest config = request != null ? request : PlinthRequest.builder().build();

        if (!config.isEnabled()) {
            // Cokół wyłączony — ale nóżki są zawsze potrzebne dla szafek które ich wymagają
            // (lodówka w zabudowie, słupki — wymaganie strukturalne niezależne od deski cokołowej).
            return calculateFeetOnlyResponse(cabinets, config);
        }

        // Znajdź szafki dolne i słupki (wymagające cokołu)
        List<ProjectCabinetRequest> cabinetsWithPlinth = findCabinetsRequiringPlinth(cabinets);

        if (cabinetsWithPlinth.isEmpty()) {
            log.debug("No cabinets requiring plinth found, plinth disabled");
            return PlinthResponse.builder()
                    .enabled(false)
                    .build();
        }

        // Znajdź słupki - mogą przerwać cokół
        List<ProjectCabinetRequest> tallCabinets = findTallCabinets(cabinets);

        // Wysokość cokołu zależy od typu nóżek
        FeetType feetType = config.getFeetType();
        int plinthHeightMm = feetType.getPlinthHeightMm();
        int feetHeightMm = feetType.getFeetHeightMm();

        // Oblicz całkowitą długość cokołu
        int totalLengthMm = config.getManualLengthMm() != null
                ? config.getManualLengthMm()
                : calculateTotalPlinthLength(cabinetsWithPlinth);

        // Podziel cokół na segmenty
        List<PlinthSegmentResponse> segments = calculateSegments(
                cabinetsWithPlinth, tallCabinets, config, plinthHeightMm);

        // Sprawdź czy cokół był podzielony
        boolean wasSplit = segments.size() > 1;
        String splitReason = determineSplitReason(segments, tallCabinets);

        // Oblicz komponenty
        List<ComponentDto> components = calculateComponents(cabinetsWithPlinth, segments, config);

        // Oblicz ilości (bez zmywarek — mają własne nóżki i nie potrzebują uchwytów cokołowych)
        List<ProjectCabinetRequest> cabinetsForFeet = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();
        // Szafka narożna wymaga 6 nóżek (L-kształt), pozostałe — 4
        int totalFeetCount = cabinetsForFeet.stream()
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();
        int totalMountingClipCount = cabinetsForFeet.size() * CLIPS_PER_CABINET;

        // Oblicz koszty
        BigDecimal totalMaterialCost = segments.stream()
                .map(PlinthSegmentResponse::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCuttingCost = segments.stream()
                .map(PlinthSegmentResponse::getCuttingCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalComponentsCost = components.stream()
                .map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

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
                .build();
    }

    /**
     * Gdy cokół jest wyłączony, nadal oblicza nóżki dla szafek wymagających nóżek. Zwraca PlinthResponse z
     * enabled=false i feetHeightMm/components (nóżki), ale bez segmentów deski cokołowej ani klipsów montażowych.
     */
    private PlinthResponse calculateFeetOnlyResponse(List<ProjectCabinetRequest> cabinets, PlinthRequest config) {
        List<ProjectCabinetRequest> cabinetsNeedingFeet = findCabinetsRequiringPlinth(cabinets).stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();

        if (cabinetsNeedingFeet.isEmpty()) {
            return PlinthResponse.builder().enabled(false).build();
        }

        // Użyj domyślnego typu nóżek jeśli brak w configu (cokół był wyłączony)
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
                .build();
    }

    /**
     * Znajduje szafki wymagające cokołu (dolne i słupki). Korzysta z typu szafki (requiresPlinth()) zamiast positionY.
     */
    private List<ProjectCabinetRequest> findCabinetsRequiringPlinth(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().requiresPlinth())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    /**
     * Znajduje słupki (TALL_CABINET).
     */
    private List<ProjectCabinetRequest> findTallCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.TALL_CABINET)
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    /**
     * Sprawdza czy szafka jest górna (wisząca) na podstawie typu.
     */
    private boolean isUpperCabinet(KitchenCabinetTypeEnum type) {
        return type.isUpperCabinet();
    }

    /**
     * Oblicza całkowitą długość cokołu jako sumę ciągłych odcinków. Przerwy spowodowane przez wolnostojące AGD
     * (freestanding) są wykluczone.
     */
    private int calculateTotalPlinthLength(List<ProjectCabinetRequest> cabinets) {
        List<int[]> ranges = findContiguousPlinthRanges(cabinets);
        return ranges.stream().mapToInt(r -> r[1] - r[0]).sum();
    }

    /**
     * Grupuje szafki wymagające cokołu w ciągłe odcinki. Luka między szafkami (np. wolnostojące AGD pomiędzy szafkami
     * dolnymi) tworzy osobny odcinek cokołu.
     *
     * @param sortedCabinets posortowane rosnąco wg positionX szafki wymagające cokołu
     * @return lista [startX, endX] dla każdego ciągłego odcinka
     */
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
                // Luka między szafkami — zamknij bieżący zakres i zacznij nowy
                ranges.add(new int[]{rangeStart, currentEnd});
                rangeStart = cab.getPositionX();
            }
            currentEnd = Math.max(currentEnd, cab.getPositionX() + cab.getWidth());
        }
        ranges.add(new int[]{rangeStart, currentEnd});
        return ranges;
    }

    /**
     * Dzieli cokół na segmenty uwzględniając: - Przerwy spowodowane przez wolnostojące AGD (osobne odcinki cokołu) -
     * Maksymalną długość segmentu (2800mm) — preferowane łączenie na styku szafek
     *
     * <p>Słupki (TALL_CABINET) są w {@code cabinetsWithPlinth} — cokół biegnie pod nimi.
     * Wolnostojące AGD (BASE_FRIDGE_FREESTANDING, BASE_OVEN_FREESTANDING itd.) są wykluczone z
     * {@code cabinetsWithPlinth} i tworzą luki między odcinkami cokołu.
     */
    private List<PlinthSegmentResponse> calculateSegments(
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            List<ProjectCabinetRequest> tallCabinets,
            PlinthRequest config,
            int plinthHeightMm) {

        List<PlinthSegmentResponse> segments = new ArrayList<>();
        if (cabinetsWithPlinth.isEmpty()) {
            return segments;
        }

        // Podziel na ciągłe zakresy — luki między szafkami tworzą osobne odcinki cokołu
        List<int[]> ranges = findContiguousPlinthRanges(cabinetsWithPlinth);

        int segmentIndex = 0;
        for (int[] range : ranges) {
            int rangeStart = range[0];
            int rangeEnd = range[1];
            int rangeLength = rangeEnd - rangeStart;

            // Szafki należące do tego zakresu
            final int fRangeStart = rangeStart, fRangeEnd = rangeEnd;
            List<ProjectCabinetRequest> rangeCabinets = cabinetsWithPlinth.stream()
                    .filter(c -> c.getPositionX() >= fRangeStart
                            && c.getPositionX() + c.getWidth() <= fRangeEnd)
                    .toList();

            if (rangeLength <= MAX_SEGMENT_LENGTH_MM) {
                // Cały zakres = jeden segment
                PlinthSegmentResponse segment = createSegment(
                        segmentIndex++, rangeStart, rangeLength, plinthHeightMm, config,
                        rangeCabinets.isEmpty() ? null : rangeCabinets.get(0).getCabinetId(),
                        rangeCabinets.isEmpty() ? null
                                : rangeCabinets.get(rangeCabinets.size() - 1).getCabinetId(),
                        rangeCabinets.size() * CLIPS_PER_CABINET,
                        false, null);
                segments.add(segment);
            } else {
                // Zakres za długi — podziel z preferencją styku szafek
                List<Integer> splitPoints = findOptimalSplitPoints(rangeCabinets, rangeLength);
                int currentStartX = rangeStart;

                for (int i = 0; i <= splitPoints.size(); i++) {
                    int segEndX = (i < splitPoints.size()) ? splitPoints.get(i) : rangeEnd;
                    int segLength = segEndX - currentStartX;
                    final int fStart = currentStartX, fEnd = segEndX;
                    List<ProjectCabinetRequest> segCabinets = rangeCabinets.stream()
                            .filter(c -> c.getPositionX() >= fStart
                                    && c.getPositionX() + c.getWidth() <= fEnd)
                            .toList();
                    // requiresJoint=true tylko dla kolejnych kawałków TEGO SAMEGO odcinka
                    boolean requiresJoint = i > 0;
                    String noticeKey = i < splitPoints.size() ? SPLIT_NOTICE_MAX_LENGTH : null;

                    PlinthSegmentResponse seg = createSegment(
                            segmentIndex++, currentStartX, segLength, plinthHeightMm, config,
                            segCabinets.isEmpty() ? null : segCabinets.get(0).getCabinetId(),
                            segCabinets.isEmpty() ? null
                                    : segCabinets.get(segCabinets.size() - 1).getCabinetId(),
                            segCabinets.size() * CLIPS_PER_CABINET,
                            requiresJoint, noticeKey);
                    segments.add(seg);
                    currentStartX = segEndX;
                }
            }
        }

        return segments;
    }

    /**
     * Znajduje optymalne punkty podziału cokołu (preferując styki szafek).
     */
    private List<Integer> findOptimalSplitPoints(List<ProjectCabinetRequest> cabinets, int totalLength) {
        List<Integer> splitPoints = new ArrayList<>();

        if (totalLength <= MAX_SEGMENT_LENGTH_MM) {
            return splitPoints;
        }

        // Zbierz wszystkie potencjalne punkty podziału (końce szafek)
        List<Integer> cabinetEndPoints = cabinets.stream()
                .map(c -> c.getPositionX() + c.getWidth())
                .sorted()
                .toList();

        int startX = cabinets.get(0).getPositionX();
        int currentX = startX;
        int remaining = totalLength;

        while (remaining > MAX_SEGMENT_LENGTH_MM) {
            int targetSplitX = currentX + MAX_SEGMENT_LENGTH_MM;

            // Znajdź najbliższy punkt podziału (koniec szafki) w przedziale (currentX, targetSplitX]
            int bestSplitX = targetSplitX;
            boolean foundCabinetEnd = false;
            for (int endPoint : cabinetEndPoints) {
                if (endPoint > currentX && endPoint <= targetSplitX) {
                    bestSplitX = endPoint;
                    foundCabinetEnd = true;
                }
            }

            // Jeśli nie znaleziono końca szafki przed/przy targetSplitX — szukaj za nim
            if (!foundCabinetEnd) {
                // Szukaj pierwszego końca szafki po targetSplitX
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

    /**
     * Tworzy pojedynczy segment cokołu.
     */
    private PlinthSegmentResponse createSegment(
            int index, int positionX, int lengthMm, int heightMm,
            PlinthRequest config, String startCabinetId, String endCabinetId,
            int clipCount, boolean requiresJoint, String noticeKey) {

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

        // Oblicz koszty
        calculateSegmentCosts(segment, config);

        return segment;
    }

    /**
     * Określa powód podziału cokołu.
     */
    private String determineSplitReason(List<PlinthSegmentResponse> segments,
            List<ProjectCabinetRequest> tallCabinets) {
        if (segments.size() <= 1) {
            return null;
        }

        // Sprawdź czy podział był spowodowany długością
        long lengthSplits = segments.stream()
                .filter(PlinthSegmentResponse::isRequiresJoint)
                .count();

        return lengthSplits > 0 ? "plinth.split.max_length" : null;
    }

    /**
     * Oblicza komponenty związane z cokołem.
     */
    private List<ComponentDto> calculateComponents(
            List<ProjectCabinetRequest> cabinetsWithPlinth,
            List<PlinthSegmentResponse> segments,
            PlinthRequest config) {

        List<ComponentDto> components = new ArrayList<>();

        // Zmywarka zabudowana i wolnostojące AGD mają własne nóżki i nie potrzebują uchwytów cokołowych
        List<ProjectCabinetRequest> cabinetsForComponents = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && !c.getKitchenCabinetType().isFreestandingAppliance())
                .toList();

        // Nóżki - 4 na każdą szafkę, 6 na szafkę narożną (bez zmywarek)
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

        // Uchwyty mocujące cokół - 2 na każdą szafkę (bez zmywarek)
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

        // Łączniki segmentów - jeśli więcej niż 1 segment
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

    /**
     * Oblicza koszty dla pojedynczego segmentu cokołu.
     */
    private void calculateSegmentCosts(PlinthSegmentResponse segment, PlinthRequest config) {
        // Koszt materiału: długość × cena/mb
        double lengthMeters = segment.getLengthMm() / 1000.0;
        BigDecimal pricePerMeter = getPricePerMeterForMaterial(config.getMaterialType());
        segment.setMaterialCost(BigDecimal.valueOf(lengthMeters)
                .multiply(pricePerMeter)
                .setScale(2, RoundingMode.HALF_UP));

        // Koszt cięcia - tylko dla CHIPBOARD i MDF (PVC i ALUMINUM są gotowe)
        if (config.getMaterialType() == PlinthMaterialType.CHIPBOARD
                || config.getMaterialType() == PlinthMaterialType.MDF_LAMINATED) {
            // 2 cięcia na segment (lewy i prawy koniec)
            BigDecimal cuttingPrice = BigDecimal.valueOf(2.0); // za jedno cięcie
            segment.setCuttingCost(getCatalogPriceOrDefault(
                    KitchenPriceCatalogKeys.plinthCuttingPerCut(config.getMaterialType()),
                    cuttingPrice).multiply(BigDecimal.valueOf(2)));
        } else {
            segment.setCuttingCost(BigDecimal.ZERO);
        }

        // Całkowity koszt
        segment.setTotalCost(segment.getMaterialCost().add(segment.getCuttingCost()));
    }

    /**
     * Pobiera cenę materiału cokołu za metr (placeholder).
     * TODO: Integracja z PriceCatalogFacade.
     */
    private BigDecimal getPricePerMeterForMaterial(PlinthMaterialType materialType) {
        return getCatalogPriceOrDefault(
                KitchenPriceCatalogKeys.plinthMaterialPerMeter(materialType),
                switch (materialType) {
            case PVC -> BigDecimal.valueOf(15.0);
            case MDF_LAMINATED -> BigDecimal.valueOf(20.0);
            case ALUMINUM -> BigDecimal.valueOf(35.0);
            case CHIPBOARD -> BigDecimal.valueOf(10.0);
                });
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
