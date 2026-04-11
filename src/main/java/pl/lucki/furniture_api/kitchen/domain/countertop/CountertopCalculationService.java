package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.CUTTING_THICKNESS_THRESHOLD_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.JOIN_BOLTS_PER_JOINT;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.MAX_SEGMENT_LENGTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.SPLIT_NOTICE_MAX_LENGTH;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.SPLIT_NOTICE_TALL_CABINET;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.STANDARD_BASE_CABINET_DEPTH_MM;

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
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Serwis kalkulacji blatów kuchennych. Oblicza segmenty blatu, łączenia i koszty.
 */
@Slf4j
@Service
public class CountertopCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    /**
     * Oblicza blat dla ściany na podstawie szafek dolnych.
     *
     * @param cabinets    lista szafek na ścianie
     * @param request     konfiguracja blatu (może być null - użyte domyślne)
     * @param wallWidthMm szerokość ściany
     * @return odpowiedź z kalkulacji blatu
     */
    public CountertopResponse calculateCountertop(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest request,
            int wallWidthMm) {

        // Użyj domyślnych wartości jeśli brak konfiguracji
        CountertopRequest config = request != null ? request : CountertopRequest.builder().build();

        if (!config.isEnabled()) {
            return CountertopResponse.builder()
                    .enabled(false)
                    .build();
        }

        // Znajdź szafki dolne (positionY = 0 lub małe, nie wiszące, nie słupki)
        List<ProjectCabinetRequest> baseCabinets = findBaseCabinets(cabinets);

        if (baseCabinets.isEmpty()) {
            log.debug("No base cabinets found, countertop disabled");
            return CountertopResponse.builder()
                    .enabled(false)
                    .build();
        }

        // Znajdź słupki (TALL_CABINET) - przecinają blat
        List<ProjectCabinetRequest> tallCabinets = findTallCabinets(cabinets);

        // Oblicz zakres blatu (od pierwszej do ostatniej szafki dolnej)
        int countertopStartX = calculateCountertopStartX(baseCabinets, config);
        int countertopEndX = calculateCountertopEndX(baseCabinets, config, wallWidthMm);
        int totalLengthMm = config.getManualLengthMm() != null
                ? config.getManualLengthMm()
                : countertopEndX - countertopStartX;

        // Oblicz głębokość blatu
        int depthMm = calculateDepthMm(baseCabinets, config);

        // Podziel blat na segmenty (uwzględniając słupki i max. długość)
        List<CountertopSegmentResponse> segments = calculateSegments(
                countertopStartX, totalLengthMm, depthMm, config, tallCabinets, baseCabinets);

        // Sprawdź czy blat był podzielony
        boolean wasSplit = segments.size() > 1;
        String splitReason = determineSplitReason(segments, tallCabinets);

        // Oblicz komponenty (śruby łączeniowe, oklejiny, listewki)
        List<ComponentDto> components = calculateComponents(segments, config);

        // Oblicz koszty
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

        BigDecimal totalCost = totalMaterialCost
                .add(totalCuttingCost)
                .add(totalEdgingCost)
                .add(totalComponentsCost);

        return CountertopResponse.builder()
                .enabled(true)
                .totalLengthMm(totalLengthMm)
                .depthMm(depthMm)
                .thicknessMm(config.getThicknessMm())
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
                .build();
    }

    /**
     * Znajduje szafki dolne (wymagające blatu) na podstawie typu. Szafki dolne to BASE_ONE_DOOR, BASE_TWO_DOOR,
     * BASE_WITH_DRAWERS, CORNER_CABINET (dolny).
     */
    private List<ProjectCabinetRequest> findBaseCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().requiresCountertop())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    /**
     * Znajduje szafki przerywające ciągłość blatu. Logika klasyfikacji zdefiniowana w
     * {@link KitchenCabinetTypeEnum#interruptsCountertop()}.
     */
    private List<ProjectCabinetRequest> findTallCabinets(List<ProjectCabinetRequest> cabinets) {
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().interruptsCountertop())
                .sorted(Comparator.comparingInt(ProjectCabinetRequest::getPositionX))
                .toList();
    }

    /**
     * Oblicza początek blatu (X) z uwzględnieniem wysunięcia.
     */
    private int calculateCountertopStartX(List<ProjectCabinetRequest> baseCabinets, CountertopRequest config) {
        int firstCabinetX = baseCabinets.stream()
                .mapToInt(ProjectCabinetRequest::getPositionX)
                .min()
                .orElse(0);
        return Math.max(0, firstCabinetX - config.getLeftOverhangMm());
    }

    /**
     * Oblicza koniec blatu (X) z uwzględnieniem wysunięcia.
     */
    private int calculateCountertopEndX(List<ProjectCabinetRequest> baseCabinets, CountertopRequest config,
            int wallWidthMm) {
        int lastCabinetEndX = baseCabinets.stream()
                .mapToInt(c -> c.getPositionX() + c.getWidth())
                .max()
                .orElse(0);
        return Math.min(wallWidthMm, lastCabinetEndX + config.getRightOverhangMm());
    }

    /**
     * Oblicza głębokość blatu.
     *
     * <p>Gdy nie ustawiono ręcznej głębokości (manualDepthMm == null):
     * głębokość = max(DEFAULT_COUNTERTOP_DEPTH_MM=600mm, maxGłębokośćSzafek). Gwarantuje minimum 600mm (standard
     * kuchenny), ale obsługuje też wyspy/szafki głębsze niż 600mm.
     *
     * <p>Gdy ustawiono ręczną głębokość: zwraca podaną wartość (walidacja po stronie frontendu).
     */
    private int calculateDepthMm(List<ProjectCabinetRequest> baseCabinets, CountertopRequest config) {
        if (config.getManualDepthMm() != null) {
            return config.getManualDepthMm();
        }

        // Znajdź maksymalną głębokość szafek dolnych
        int maxCabinetDepth = baseCabinets.stream()
                .mapToInt(ProjectCabinetRequest::getDepth)
                .max()
                .orElse(STANDARD_BASE_CABINET_DEPTH_MM);

        // Blat ma minimum 600mm (standard kuchenny); dla wysp/głębszych szafek — nie mniej niż szafka
        return Math.max(DEFAULT_COUNTERTOP_DEPTH_MM, maxCabinetDepth);
    }

    /**
     * Dzieli blat na segmenty uwzględniając: - Maksymalną długość segmentu (4100mm) - Słupki (przerywa blat)
     */
    private List<CountertopSegmentResponse> calculateSegments(
            int startX,
            int totalLength,
            int depthMm,
            CountertopRequest config,
            List<ProjectCabinetRequest> tallCabinets,
            List<ProjectCabinetRequest> baseCabinets) {

        List<CountertopSegmentResponse> segments = new ArrayList<>();

        // Najpierw podziel przez słupki
        List<int[]> ranges = splitByTallCabinets(startX, startX + totalLength, tallCabinets);

        int segmentIndex = 0;
        for (int[] range : ranges) {
            int rangeStart = range[0];
            int rangeLength = range[1] - range[0];

            // Następnie podziel przez max. długość
            List<CountertopSegmentResponse> rangeSegments = splitByMaxLength(
                    segmentIndex, rangeStart, rangeLength, depthMm, config, ranges.size() > 1);

            segments.addAll(rangeSegments);
            segmentIndex += rangeSegments.size();
        }

        // Ustaw typy łączeń między segmentami
        setJointTypes(segments, config);

        // Ustaw typy krawędzi
        setEdgeTypes(segments, config);

        segments.forEach(s -> {
            // Builder nie pozwala na modyfikację, więc musimy użyć settera
            // Tworzymy nowy obiekt z odpowiednią pozycją Y
        });

        // Oblicz koszty dla każdego segmentu
        for (CountertopSegmentResponse segment : segments) {
            calculateSegmentCosts(segment, config);
        }

        return segments;
    }

    /**
     * Dzieli zakres przez słupki.
     */
    private List<int[]> splitByTallCabinets(int startX, int endX, List<ProjectCabinetRequest> tallCabinets) {
        List<int[]> ranges = new ArrayList<>();

        int currentStart = startX;
        for (ProjectCabinetRequest tall : tallCabinets) {
            int tallStart = tall.getPositionX();
            int tallEnd = tallStart + tall.getWidth();

            // Sprawdź czy słupek jest w zakresie blatu
            if (tallStart > currentStart && tallStart < endX) {
                // Dodaj zakres przed słupkiem
                ranges.add(new int[]{currentStart, tallStart});
                currentStart = tallEnd;
            }
        }

        // Dodaj ostatni zakres (po ostatnim słupku lub cały jeśli brak słupków)
        if (currentStart < endX) {
            ranges.add(new int[]{currentStart, endX});
        }

        return ranges;
    }

    /**
     * Dzieli zakres przez maksymalną długość segmentu.
     */
    private List<CountertopSegmentResponse> splitByMaxLength(
            int startIndex,
            int startX,
            int length,
            int depthMm,
            CountertopRequest config,
            boolean splitByTallCabinet) {

        List<CountertopSegmentResponse> segments = new ArrayList<>();
        int currentX = startX;
        int remaining = length;
        int index = startIndex;

        while (remaining > 0) {
            int segmentLength = Math.min(remaining, MAX_SEGMENT_LENGTH_MM);
            boolean hasNotice = remaining > MAX_SEGMENT_LENGTH_MM;
            String noticeKey = determineNoticeKey(hasNotice, splitByTallCabinet, index, startIndex);

            CountertopSegmentResponse segment = CountertopSegmentResponse.builder()
                    .segmentIndex(index)
                    .lengthMm(segmentLength)
                    .depthMm(depthMm)
                    .thicknessMm(config.getThicknessMm())
                    .materialType(config.getMaterialType())
                    .colorCode(config.getColorCode())
                    .positionX(currentX)
                    .positionY(0) // Ustawimy później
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

    /**
     * Określa klucz komunikatu dla segmentu.
     */
    private String determineNoticeKey(boolean hasNotice, boolean splitByTallCabinet, int index, int startIndex) {
        if (hasNotice) {
            return SPLIT_NOTICE_MAX_LENGTH;
        }
        if (splitByTallCabinet && index == startIndex) {
            return SPLIT_NOTICE_TALL_CABINET;
        }
        return null;
    }

    /**
     * Ustawia typy łączeń między segmentami.
     */
    private void setJointTypes(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        for (int i = 0; i < segments.size(); i++) {
            CountertopSegmentResponse segment = segments.get(i);

            CountertopJointType leftJoint = determineLeftJointType(i, config);
            CountertopJointType rightJoint = determineRightJointType(i, segments.size(), config);

            segment.setLeftJointType(leftJoint);
            segment.setRightJointType(rightJoint);
        }
    }

    /**
     * Określa typ lewego łączenia dla segmentu.
     */
    private CountertopJointType determineLeftJointType(int segmentIndex, CountertopRequest config) {
        if (segmentIndex == 0) {
            return CountertopJointType.NONE;
        }
        return config.getJointType() != CountertopJointType.NONE
                ? config.getJointType()
                : CountertopJointType.ALUMINUM_STRIP;
    }

    /**
     * Określa typ prawego łączenia dla segmentu.
     */
    private CountertopJointType determineRightJointType(int segmentIndex, int totalSegments, CountertopRequest config) {
        if (segmentIndex == totalSegments - 1) {
            return CountertopJointType.NONE;
        }
        return config.getJointType() != CountertopJointType.NONE
                ? config.getJointType()
                : CountertopJointType.ALUMINUM_STRIP;
    }

    /**
     * Ustawia typy krawędzi dla segmentów.
     */
    private void setEdgeTypes(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        for (int i = 0; i < segments.size(); i++) {
            CountertopSegmentResponse segment = segments.get(i);

            segment.setFrontEdgeType(config.getFrontEdgeType());
            segment.setBackEdgeType(config.getBackEdgeType());

            // Lewa krawędź - tylko dla pierwszego segmentu
            segment.setLeftEdgeType(i == 0 ? config.getLeftEdgeType() : CountertopEdgeType.NONE);

            // Prawa krawędź - tylko dla ostatniego segmentu
            segment.setRightEdgeType(i == segments.size() - 1 ? config.getRightEdgeType() : CountertopEdgeType.NONE);
        }
    }

    /**
     * Oblicza pozycję Y blatu (wysokość od podłogi).
     */
    private int calculateCountertopPositionY(List<ProjectCabinetRequest> baseCabinets, CountertopRequest config) {
        // Wysokość szafki dolnej - grubość blatu = pozycja górnej powierzchni szafki
        return baseCabinets.stream()
                .mapToInt(ProjectCabinetRequest::getHeight)
                .max()
                .orElse(720); // Domyślna wysokość szafki dolnej
    }

    /**
     * Określa powód podziału blatu.
     */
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
            // Może być słupek lub lodówka w zabudowie — oba przerywają blat
            return "countertop.split.tall_cabinet";
        }

        return null;
    }

    /**
     * Oblicza komponenty związane z blatem.
     */
    private List<ComponentDto> calculateComponents(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        List<ComponentDto> components = new ArrayList<>();

        // Śruby łączeniowe - 2 na każde złącze
        int jointsCount = Math.max(0, segments.size() - 1);
        if (jointsCount > 0) {
            StandardComponentDto joinBolts = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.COUNTERTOP_JOIN_BOLT.name())
                    .model("STANDARD")
                    .translationKey("component.countertop_join_bolt")
                    .quantity(jointsCount * JOIN_BOLTS_PER_JOINT)
                    .build();
            components.add(joinBolts);
        }

        // Listewki łączeniowe aluminiowe (jeśli jointType = ALUMINUM_STRIP)
        if (config.getJointType() == CountertopJointType.ALUMINUM_STRIP && jointsCount > 0) {
            StandardComponentDto strips = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.COUNTERTOP_STRIP.name())
                    .model("ALUMINUM_" + config.getThicknessMm())
                    .translationKey("component.countertop_strip")
                    .quantity(jointsCount)
                    .build();
            components.add(strips);
        }

        // Oklejiny krawędzi - oblicz długość w metrach
        double edgingLengthMeters = calculateEdgingLength(segments, config);
        if (edgingLengthMeters > 0) {
            StandardComponentDto edging = StandardComponentDto.builder()
                    .category(ComponentCategoryEnum.COUNTERTOP_EDGE.name())
                    .model(config.getFrontEdgeType().name())
                    .translationKey("component.countertop_edge")
                    .quantity(edgingLengthMeters)
                    .build();
            components.add(edging);
        }

        return components;
    }

    /**
     * Oblicza całkowitą długość oklejiny krawędzi w metrach.
     */
    private double calculateEdgingLength(List<CountertopSegmentResponse> segments, CountertopRequest config) {
        double totalMm = 0;

        for (CountertopSegmentResponse segment : segments) {
            // Przednia krawędź
            if (segment.getFrontEdgeType() != null && segment.getFrontEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getLengthMm();
            }

            // Tylna krawędź
            if (segment.getBackEdgeType() != null && segment.getBackEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getLengthMm();
            }

            // Lewa krawędź - tylko dla pierwszego segmentu
            if (segment.getLeftEdgeType() != null && segment.getLeftEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getDepthMm();
            }

            // Prawa krawędź - tylko dla ostatniego segmentu
            if (segment.getRightEdgeType() != null && segment.getRightEdgeType() != CountertopEdgeType.NONE) {
                totalMm += segment.getDepthMm();
            }
        }

        return totalMm / 1000.0; // Konwersja na metry
    }

    /**
     * Oblicza koszty dla pojedynczego segmentu.
     * TODO: Integracja z systemem cen po dodaniu cen blatów do bazy.
     */
    private void calculateSegmentCosts(CountertopSegmentResponse segment, CountertopRequest config) {
        BigDecimal areaM2 = BigDecimal.valueOf(segment.getLengthMm())
                .multiply(BigDecimal.valueOf(segment.getDepthMm()))
                .divide(BigDecimal.valueOf(1_000_000), 4, RoundingMode.HALF_UP);

        BigDecimal pricePerM2 = getPricePerM2ForMaterial(config.getMaterialType());
        segment.setMaterialCost(areaM2.multiply(pricePerM2).setScale(2, RoundingMode.HALF_UP));

        BigDecimal cuttingCost = calculateCuttingCost(segment, config);
        segment.setCuttingCost(cuttingCost);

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
        BigDecimal edgingPricePerMeter = BigDecimal.valueOf(5.0);
        segment.setEdgingCost(BigDecimal.valueOf(edgingLength / 1000.0)
                .multiply(edgingPricePerMeter)
                .setScale(2, RoundingMode.HALF_UP));

        segment.setTotalCost(segment.getMaterialCost()
                .add(segment.getCuttingCost())
                .add(segment.getEdgingCost()));
    }

    /**
     * Pobiera cenę materiału na m² (placeholder).
     * TODO: Integracja z PriceCatalogFacade.
     */
    private BigDecimal getPricePerM2ForMaterial(CountertopMaterialType materialType) {
        return getCatalogPriceOrDefault(
                KitchenPriceCatalogKeys.countertopMaterialPerM2(materialType),
                switch (materialType) {
                    case LAMINATE -> BigDecimal.valueOf(150.0);
                    case SOLID_WOOD -> BigDecimal.valueOf(400.0);
                    case STONE -> BigDecimal.valueOf(800.0);
                    case QUARTZ_COMPOSITE -> BigDecimal.valueOf(600.0);
                    case COMPACT -> BigDecimal.valueOf(500.0);
                });
    }

    /**
     * Oblicza koszt cięcia segmentu.
     */
    private BigDecimal calculateCuttingCost(CountertopSegmentResponse segment, CountertopRequest config) {
        boolean thickCut = config.getThicknessMm() > CUTTING_THICKNESS_THRESHOLD_MM;

        int perimeterMm = 2 * (segment.getLengthMm() + segment.getDepthMm());
        double perimeterMeters = perimeterMm / 1000.0;

        BigDecimal cuttingPricePerMeter = getCuttingPricePerMeter(config.getMaterialType(), thickCut);

        return BigDecimal.valueOf(perimeterMeters)
                .multiply(cuttingPricePerMeter)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Pobiera cenę cięcia za metr (placeholder).
     * TODO: Integracja z PriceCatalogFacade.
     */
    private BigDecimal getCuttingPricePerMeter(CountertopMaterialType materialType, boolean thickCut) {
        BigDecimal basePrice = getCatalogPriceOrDefault(
                KitchenPriceCatalogKeys.countertopCuttingPerMeter(materialType),
                switch (materialType) {
                    case LAMINATE -> BigDecimal.valueOf(2.0);
                    case SOLID_WOOD -> BigDecimal.valueOf(5.0);
                    case STONE -> BigDecimal.valueOf(20.0);
                    case QUARTZ_COMPOSITE -> BigDecimal.valueOf(15.0);
                    case COMPACT -> BigDecimal.valueOf(10.0);
                });

        // Dla grubych płyt - 50% więcej
        return thickCut ? basePrice.multiply(BigDecimal.valueOf(1.5)) : basePrice;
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
