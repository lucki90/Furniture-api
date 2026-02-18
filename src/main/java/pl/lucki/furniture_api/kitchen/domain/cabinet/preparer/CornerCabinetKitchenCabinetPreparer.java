package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer for corner kitchen cabinet (szafka narożna).
 *
 * <p>This cabinet type features:</p>
 * <ul>
 *   <li>L-shape design connecting two walls</li>
 *   <li>Two widths: widthA (main wall) and widthB (side wall)</li>
 *   <li>Various internal organization mechanisms (Magic Corner, carousel, Le Mans, shelves)</li>
 *   <li>Base version (with countertop) and upper version (hanging)</li>
 * </ul>
 *
 * <p>Height adjustments:</p>
 * <ul>
 *   <li>Base cabinet: -100mm (plinth) -40mm (countertop) = -140mm total</li>
 *   <li>Upper cabinet: no adjustment (hanging on rail)</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CornerCabinetKitchenCabinetPreparer implements KitchenCabinetPreparer {

    private static final int PLINTH_HEIGHT = 100; // mm
    private static final int COUNTERTOP_HEIGHT = 40; // mm
    private static final int DEFAULT_SHELF_QUANTITY = 2;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        CornerCabinetRequest cornerRequest = cabinetRequest.getCornerRequest();

        if (cornerRequest == null) {
            // Should not happen if validator runs first, but be defensive
            cornerRequest = CornerCabinetRequest.builder()
                .widthA(900)
                .widthB(900)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .shelfQuantity(DEFAULT_SHELF_QUANTITY)
                .upperCabinet(false)
                .build();
            cabinetRequest.setCornerRequest(cornerRequest);
        }

        // Set cabinet type to CORNER (will use CornerCabinetTypeCalcFormula)
        cabinetRequest.setCabinetType(CabinetTypeEnum.CORNER);

        // Set width to widthA for compatibility (the main dimension for calculations)
        cabinetRequest.setWidth(cornerRequest.getWidthA());

        if (cornerRequest.isUpperCabinet()) {
            prepareUpperCabinet(cabinetRequest, cornerRequest);
        } else {
            prepareBaseCabinet(cabinetRequest, cornerRequest);
        }

        // Prepare default mechanism if not set
        if (cornerRequest.getMechanism() == null) {
            cornerRequest.setMechanism(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        // Set default shelf quantity for FIXED_SHELVES
        if (cornerRequest.getMechanism() == CornerMechanismTypeEnum.FIXED_SHELVES
            && cornerRequest.getShelfQuantity() == null) {
            cornerRequest.setShelfQuantity(DEFAULT_SHELF_QUANTITY);
        }

        // Material settings
        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Corner cabinet always has TWO_DOORS front (one for each wall)
        cabinetRequest.setFrontType(FrontTypeEnum.TWO_DOORS);

        // Back is needed
        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);

        // No drawers for corner cabinet
        cabinetRequest.setDrawerRequest(null);

        // No segments for corner cabinet
        cabinetRequest.setSegments(null);

        // Set shelf quantity from corner request
        if (cornerRequest.getMechanism() == CornerMechanismTypeEnum.FIXED_SHELVES) {
            cabinetRequest.setShelfQuantity(cornerRequest.getShelfQuantity() != null
                ? cornerRequest.getShelfQuantity()
                : DEFAULT_SHELF_QUANTITY);
        } else {
            // Mechanisms like Magic Corner, carousel have their own internal structure
            cabinetRequest.setShelfQuantity(0);
        }

        return cabinetRequest;
    }

    private void prepareBaseCabinet(CabinetRequest cabinetRequest, CornerCabinetRequest cornerRequest) {
        // Base cabinet settings
        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setStandingOnFeet(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);

        // Fixed depth for base corner cabinet
        cabinetRequest.setDepth(560);

        // Adjust height: subtract plinth (100mm) and countertop (40mm)
        int originalHeight = cabinetRequest.getHeight();
        cabinetRequest.setHeight(originalHeight - PLINTH_HEIGHT - COUNTERTOP_HEIGHT);
    }

    private void prepareUpperCabinet(CabinetRequest cabinetRequest, CornerCabinetRequest cornerRequest) {
        // Upper cabinet settings
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setStandingOnFeet(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);

        // Ensure mechanism is allowed for upper cabinet
        if (cornerRequest.getMechanism() != null &&
            !cornerRequest.getMechanism().isAllowedForUpperCabinet()) {
            cornerRequest.setMechanism(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        // Upper cabinet keeps original height (no adjustment needed for hanging)
        // Depth is typically smaller for upper cabinets (300-350mm)
    }
}
