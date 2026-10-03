package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer for tall kitchen cabinet (słupek) with multiple segments.
 *
 * <p>This cabinet type features:</p>
 * <ul>
 *   <li>Full height cabinet (1800-2600mm)</li>
 *   <li>Multiple segments: drawers, doors, open shelves, appliance slots (OVEN/MICROWAVE/DISHWASHER)</li>
 *   <li>No counter top (unlike base cabinets)</li>
 *   <li>Standing on feet with plinth (nóżki liczone przez PlinthCalculationService)</li>
 * </ul>
 *
 * <p>Each segment can have:</p>
 * <ul>
 *   <li>DRAWER - configurable drawer system</li>
 *   <li>DOOR - with optional shelves inside; the top segment may be a lift-up flap (UPWARDS)</li>
 *   <li>OPEN_SHELF - open shelves without front</li>
 *   <li>OVEN / MICROWAVE - appliance slot (no shelves, no front, no back panel)</li>
 *   <li>DISHWASHER - built-in dishwasher slot with a front mounted on the appliance door (no hinges, no back panel)</li>
 * </ul>
 *
 * <p>Kontrakt segmentów (światło, wnęki AGD, plecy, klapa): {@code docs/ai/CABINETS.md}, sekcja „Słupek”.</p>
 */
@Service
@RequiredArgsConstructor
public class TallCabinetKitchenCabinetPreparer implements KitchenCabinetPreparer {

    /** Grubość płyty korpusu słupka — wspólna dla kalkulacji i walidacji świateł segmentów. */
    public static final int BOX_BOARD_THICKNESS_MM = 18;

    private static final int DEFAULT_DRAWER_QUANTITY = 3;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        // Standard tall cabinet settings
        cabinetRequest.setCabinetType(CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(false); // Tall cabinet has no counter top
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);

        // TODO(BE-20): klapa opadająca (DOWNWARDS) w segmencie słupka — Etap 4b planu _docs/plan-slupek.md,
        //   czeka na decyzję o okuciach (zawiasy klapowe, podpórki) i ich cenach.

        // Standard cabinet features
        cabinetRequest.setNeedBacks(true);
        // Nóżki liczone przez PlinthCalculationService (FEET_100) — false żeby uniknąć duplikatu
        // KITCHEN_STANDARD z ComponentService.calculateFeet(). Analogicznie jak BASE_OVEN.
        cabinetRequest.setStandingOnFeet(false);

        // No global shelves - shelves are per segment
        cabinetRequest.setShelfQuantity(0);

        // No global drawer request - drawers are per segment
        cabinetRequest.setDrawerRequest(null);

        // For segmented cabinet, frontType will be determined per segment
        // Set to null or OPEN as default (segments will have their own frontType)
        cabinetRequest.setFrontType(null);

        // Prepare segments
        prepareSegments(cabinetRequest);

        // Material settings
        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(BOX_BOARD_THICKNESS_MM);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Uzytkownik podaje wysokosc korpusu bezposrednio — nie odejmujemy cokolu.

        return cabinetRequest;
    }

    private void prepareSegments(CabinetRequest cabinetRequest) {
        List<SegmentRequest> segments = cabinetRequest.getSegments();

        if (segments == null || segments.isEmpty()) {
            return;
        }

        for (int i = 0; i < segments.size(); i++) {
            SegmentRequest segment = segments.get(i);
            segment.setOrderIndex(i);
            prepareSegment(segment);
        }
    }

    private void prepareSegment(SegmentRequest segment) {
        SegmentTypeEnum segmentType = segment.getSegmentType();
        if (segmentType == null) {
            return;
        }

        // Set default frontType based on segment type
        if (segment.getFrontType() == null) {
            segment.setFrontType(getDefaultFrontType(segmentType));
        }

        // Prepare drawer request for DRAWER segments
        if (segmentType == SegmentTypeEnum.DRAWER) {
            prepareDrawerSegment(segment);
        }

        // Set default shelf quantity for DOOR and OPEN_SHELF segments
        if ((segmentType == SegmentTypeEnum.DOOR || segmentType == SegmentTypeEnum.OPEN_SHELF)
                && segment.getShelfQuantity() == null) {
            segment.setShelfQuantity(0);
        }

        // OVEN, MICROWAVE and DISHWASHER segments: no shelves — the slot is occupied by the appliance
        if (segmentType == SegmentTypeEnum.OVEN || segmentType == SegmentTypeEnum.MICROWAVE
                || segmentType == SegmentTypeEnum.DISHWASHER) {
            segment.setShelfQuantity(0);
        }
    }

    private void prepareDrawerSegment(SegmentRequest segment) {
        DrawerRequest existingDrawerRequest = segment.getDrawerRequest();

        int drawerQuantity = (existingDrawerRequest != null && existingDrawerRequest.getDrawerQuantity() > 0)
                ? existingDrawerRequest.getDrawerQuantity()
                : DEFAULT_DRAWER_QUANTITY;

        DrawerModelEnum drawerModel = (existingDrawerRequest != null && existingDrawerRequest.getDrawerModel() != null)
                ? existingDrawerRequest.getDrawerModel()
                : DrawerModelEnum.ANTARO_TANDEMBOX;

        boolean drawerBaseHdf = existingDrawerRequest != null && existingDrawerRequest.isDrawerBaseHdf();

        segment.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(drawerQuantity)
                .drawerModel(drawerModel)
                .drawerBaseHdf(drawerBaseHdf)
                .drawerFrontDetails(null) // equal height drawers
                .build());
    }

    private FrontTypeEnum getDefaultFrontType(SegmentTypeEnum segmentType) {
        return switch (segmentType) {
            case DRAWER -> FrontTypeEnum.DRAWER;
            case DOOR -> FrontTypeEnum.ONE_DOOR;
            case OPEN_SHELF, OVEN, MICROWAVE -> FrontTypeEnum.OPEN;
            // Front zmywarki mocowany do drzwi sprzętu — jedna płyta frontu, bez zawiasów
            case DISHWASHER -> FrontTypeEnum.ONE_DOOR;
            // FRIDGE_BUILT_IN to wewnętrzny artefakt BASE_FRIDGE — w słupku jest odrzucany przez walidator
            // (TallCabinetKitchenCabinetValidator); gałąź istnieje tylko dla wyczerpującego switcha.
            case FRIDGE_BUILT_IN -> FrontTypeEnum.FRIDGE_TWO_DOORS;
        };
    }
}
