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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Serwis kalkulacji cokołów kuchennych. Oblicza segmenty cokołu, nóżki i koszty.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlinthCalculationService {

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
            return PlinthResponse.builder()
                    .enabled(false)
                    .build();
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

        // Oblicz ilości (bez zmywarek — mają własne nóżki i nie potrzebują uchwytów)
        List<ProjectCabinetRequest> cabinetsForFeet = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER_FREESTANDING)
                .toList();
        // Szafka narożna wymaga 6 nóżek (L-kształt), pozostałe — 4
        int totalFeetCount = cabinetsForFeet.stream()
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.CORNER_CABINET
                        ? PlinthConstants.FEET_PER_CORNER_CABINET
                        : FEET_PER_CABINET)
                .sum();
        int totalMountingClipCount = (int) cabinetsForFeet.size() * CLIPS_PER_CABINET;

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
     * Znajduje szafki wymagające cokołu (dolne i słupki).
     * Korzysta z typu szafki (requiresPlinth()) zamiast positionY.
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
     * Oblicza całkowitą długość cokołu na podstawie szafek.
     */
    private int calculateTotalPlinthLength(List<ProjectCabinetRequest> cabinets) {
        if (cabinets.isEmpty()) {
            return 0;
        }

        // Od początku pierwszej szafki do końca ostatniej
        int startX = cabinets.stream()
                .mapToInt(ProjectCabinetRequest::getPositionX)
                .min()
                .orElse(0);

        int endX = cabinets.stream()
                .mapToInt(c -> c.getPositionX() + c.getWidth())
                .max()
                .orElse(0);

        return endX - startX;
    }

    /**
     * Dzieli cokół na segmenty uwzględniając: - Maksymalną długość segmentu (2800mm) - Preferowane łączenie w miejscu
     * styku szafek - Słupki (cokół biegnie również pod słupkami)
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

        int startX = cabinetsWithPlinth.get(0).getPositionX();
        int endX = cabinetsWithPlinth.get(cabinetsWithPlinth.size() - 1).getPositionX()
                + cabinetsWithPlinth.get(cabinetsWithPlinth.size() - 1).getWidth();
        int totalLength = endX - startX;

        // Jeśli całkowita długość <= max, jeden segment
        if (totalLength <= MAX_SEGMENT_LENGTH_MM) {
            PlinthSegmentResponse segment = createSegment(
                    0, startX, totalLength, plinthHeightMm, config,
                    cabinetsWithPlinth.get(0).getCabinetId(),
                    cabinetsWithPlinth.get(cabinetsWithPlinth.size() - 1).getCabinetId(),
                    cabinetsWithPlinth.size() * CLIPS_PER_CABINET,
                    false, null);
            segments.add(segment);
            return segments;
        }

        // Dzielenie z preferencją w miejscach styku szafek
        List<Integer> splitPoints = findOptimalSplitPoints(cabinetsWithPlinth, totalLength);

        int segmentIndex = 0;
        int currentStartX = startX;

        for (int i = 0; i <= splitPoints.size(); i++) {
            int segmentEndX = (i < splitPoints.size()) ? splitPoints.get(i) : endX;
            int segmentLength = segmentEndX - currentStartX;

            // Znajdź szafki należące do tego segmentu
            final int finalCurrentStartX = currentStartX;
            final int finalSegmentEndX = segmentEndX;
            List<ProjectCabinetRequest> segmentCabinets = cabinetsWithPlinth.stream()
                    .filter(c -> c.getPositionX() >= finalCurrentStartX &&
                            c.getPositionX() + c.getWidth() <= finalSegmentEndX)
                    .toList();

            String startCabinetId = segmentCabinets.isEmpty() ? null : segmentCabinets.get(0).getCabinetId();
            String endCabinetId = segmentCabinets.isEmpty() ? null :
                    segmentCabinets.get(segmentCabinets.size() - 1).getCabinetId();
            int clipCount = segmentCabinets.size() * CLIPS_PER_CABINET;

            boolean requiresJoint = segmentIndex > 0;
            boolean hasNotice = i < splitPoints.size();
            String noticeKey = hasNotice ? SPLIT_NOTICE_MAX_LENGTH : null;

            PlinthSegmentResponse segment = createSegment(
                    segmentIndex, currentStartX, segmentLength, plinthHeightMm, config,
                    startCabinetId, endCabinetId, clipCount, requiresJoint, noticeKey);

            segments.add(segment);
            currentStartX = segmentEndX;
            segmentIndex++;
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

        // Wolnostojące urządzenia mają własne nóżki i nie potrzebują uchwytów mocujących cokół
        List<ProjectCabinetRequest> cabinetsForComponents = cabinetsWithPlinth.stream()
                .filter(c -> c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER
                        && c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_DISHWASHER_FREESTANDING
                        && c.getKitchenCabinetType() != KitchenCabinetTypeEnum.BASE_OVEN_FREESTANDING)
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
            segment.setCuttingCost(cuttingPrice.multiply(BigDecimal.valueOf(2)));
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
        return switch (materialType) {
            case PVC -> BigDecimal.valueOf(15.0);
            case MDF_LAMINATED -> BigDecimal.valueOf(20.0);
            case ALUMINUM -> BigDecimal.valueOf(35.0);
            case CHIPBOARD -> BigDecimal.valueOf(10.0);
        };
    }
}
