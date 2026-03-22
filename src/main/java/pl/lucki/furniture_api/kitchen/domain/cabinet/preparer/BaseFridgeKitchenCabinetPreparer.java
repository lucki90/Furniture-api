package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;

/**
 * Kitchen cabinet preparer for BASE_FRIDGE (built-in refrigerator enclosure cabinet).
 *
 * <p>Corpus structure without upper sections (top → bottom):</p>
 * <pre>
 *   WIENIEC GÓRNY
 *   [FRONT GÓRNY — lodówka]
 *   [FRONT DOLNY — zamrażarka] (only when TWO_DOORS)
 *   WIENIEC DOLNY
 *   NÓŻKI
 * </pre>
 *
 * <p>Corpus structure with upper sections (top → bottom):</p>
 * <pre>
 *   WIENIEC GÓRNY
 *   [SEKCJA GÓRNA 1 — door/open, user configured]
 *   [SEKCJA GÓRNA N — ...]
 *   PRZEGRODA (segment divider)
 *   [FRONT GÓRNY — lodówka]
 *   [FRONT DOLNY — zamrażarka] (only when TWO_DOORS)
 *   WIENIEC DOLNY
 *   NÓŻKI
 * </pre>
 *
 * <p>Key properties:</p>
 * <ul>
 *   <li>BRAK PLECÓW (no HDF back) in basic variant (shelfQuantity=0)</li>
 *   <li>HDF back present when shelfQuantity &gt; 0 (variant with shelf)</li>
 *   <li>{@code standingOnFeet=false} — like TALL_CABINET to avoid double-counting feet
 *       (PlinthCalculationService adds FEET_100 separately)</li>
 *   <li>No countertop (full-height cabinet)</li>
 * </ul>
 *
 * <p>Front type mapping (when no upper sections):</p>
 * <ul>
 *   <li>{@link FridgeSectionTypeEnum#ONE_DOOR}  → {@link FrontTypeEnum#ONE_DOOR}</li>
 *   <li>{@link FridgeSectionTypeEnum#TWO_DOORS} → {@link FrontTypeEnum#FRIDGE_TWO_DOORS}</li>
 * </ul>
 *
 * <p>When upper sections are present (segments list non-empty), a FRIDGE_BUILT_IN segment is appended
 * at the end (bottommost). The upper sections are the preceding segments (orderIndex 0..N-1).
 * The FRIDGE_BUILT_IN segment height = cabinetHeight - sum(upperSectionHeights).
 * {@link pl.lucki.furniture_api.domain.board.front.strategy.SegmentedFrontCalcStrategy} handles
 * FRIDGE_BUILT_IN by delegating to the appropriate fridge front strategy with segment height.</p>
 */
@Service
@RequiredArgsConstructor
public class BaseFridgeKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.FRIDGE);

        cabinetRequest.setCoveredWithCounterTop(false); // full-height cabinet — no countertop
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setFrontExtended(false);

        // HDF back present only when shelf is requested (wariant z półką)
        boolean hasShelf = cabinetRequest.getShelfQuantity() > 0;
        cabinetRequest.setNeedBacks(hasShelf);
        cabinetRequest.setBackInGroove(hasShelf); // HDF in groove when present

        // Like TALL_CABINET: avoid double-counting feet (PlinthCalc adds FEET_100)
        cabinetRequest.setStandingOnFeet(false);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // No drawers
        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        List<SegmentRequest> incomingSegments = cabinetRequest.getSegments();
        // Filtruj FRIDGE_BUILT_IN — defensywnie, na wypadek gdyby frontend przesłał go podwójnie.
        // Preparer sam dodaje FRIDGE_BUILT_IN jako ostatni segment.
        List<SegmentRequest> upperSections = (incomingSegments == null) ? null :
                incomingSegments.stream()
                        .filter(s -> s.getSegmentType() != SegmentTypeEnum.FRIDGE_BUILT_IN)
                        .collect(Collectors.toList());
        if (upperSections != null && !upperSections.isEmpty()) {
            // Szafka z sekcjami nad lodówką — segmenty są sekcjami górnymi.
            // Dołącz FRIDGE_BUILT_IN na końcu (najniższy segment).
            prepareWithUpperSections(cabinetRequest, upperSections);
        } else {
            // Klasyczna szafka na lodówkę bez sekcji górnych
            FrontTypeEnum frontType = resolveFrontType(cabinetRequest.getFridgeSectionType());
            cabinetRequest.setFrontType(frontType);
        }

        return cabinetRequest;
    }

    /**
     * Prepares a BASE_FRIDGE with optional upper sections above the fridge.
     * Sets orderIndex on upper segments and appends a FRIDGE_BUILT_IN segment at the bottom.
     * The fridge section height = total cabinet height - sum of upper section heights.
     */
    private void prepareWithUpperSections(CabinetRequest cabinetRequest, List<SegmentRequest> upperSections) {
        // Przypisz orderIndex dla sekcji górnych (0-based, od góry)
        for (int i = 0; i < upperSections.size(); i++) {
            SegmentRequest seg = upperSections.get(i);
            seg.setOrderIndex(i);
            // Ustaw domyślny frontType jeśli brak
            if (seg.getFrontType() == null) {
                seg.setFrontType(FrontTypeEnum.ONE_DOOR);
            }
        }

        // Oblicz wysokość sekcji lodówki = całkowita - suma sekcji górnych
        int upperSectionsHeight = upperSections.stream()
                .mapToInt(SegmentRequest::getHeight)
                .sum();
        int fridgeSectionHeight = cabinetRequest.getHeight() - upperSectionsHeight;

        if (fridgeSectionHeight <= 0) {
            // Fallback — nie rzucaj wyjątku tutaj; walidator (BaseFridgeKitchenCabinetValidator)
            // powinien już to odrzucić. Użyj minimalnej wartości by uniknąć NPE w strategii frontów.
            fridgeSectionHeight = 1;
        }

        // Utwórz segment FRIDGE_BUILT_IN (najniższy)
        FrontTypeEnum fridgeFrontType = resolveFrontType(cabinetRequest.getFridgeSectionType());
        SegmentRequest fridgeSegment = SegmentRequest.builder()
                .segmentType(SegmentTypeEnum.FRIDGE_BUILT_IN)
                .height(fridgeSectionHeight)
                .orderIndex(upperSections.size()) // ostatni segment
                .frontType(fridgeFrontType)
                .shelfQuantity(0)
                .drawerRequest(null)
                .build();

        // Zbuduj pełną listę segmentów: górne + lodówka na dole
        List<SegmentRequest> allSegments = new ArrayList<>(upperSections);
        allSegments.add(fridgeSegment);
        cabinetRequest.setSegments(allSegments);

        // Segmenty obsługują fronty — globalne frontType = null
        cabinetRequest.setFrontType(null);
    }

    private FrontTypeEnum resolveFrontType(FridgeSectionTypeEnum sectionType) {
        if (sectionType == null) {
            return FrontTypeEnum.FRIDGE_TWO_DOORS; // default: two-door fridge
        }
        return switch (sectionType) {
            case ONE_DOOR -> FrontTypeEnum.ONE_DOOR;
            case TWO_DOORS -> FrontTypeEnum.FRIDGE_TWO_DOORS;
        };
    }
}
