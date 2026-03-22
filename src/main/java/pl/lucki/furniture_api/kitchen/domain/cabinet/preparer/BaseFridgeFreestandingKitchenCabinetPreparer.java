package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Kitchen cabinet preparer for BASE_FRIDGE_FREESTANDING (freestanding refrigerator — visualization only).
 *
 * <p>No corpus boards are calculated — the freestanding fridge is a real appliance.
 * Only SVG visualization is rendered (silver rectangle with optional door division line).</p>
 *
 * <p>Uses {@link CabinetTypeEnum#DISHWASHER} formula (zero sides/wreaths/fronts),
 * identical pattern to {@link BaseOvenFreestandingKitchenCabinetPreparer}.</p>
 */
@Service
@RequiredArgsConstructor
public class BaseFridgeFreestandingKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        // Reuse DISHWASHER formula (includeSides=false, includeWreaths=false) → 0 boards
        cabinetRequest.setCabinetType(CabinetTypeEnum.DISHWASHER);

        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setNeedBacks(false);
        cabinetRequest.setStandingOnFeet(false); // freestanding appliance — no plinth calculation
        cabinetRequest.setShelfQuantity(0);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        cabinetRequest.setFrontType(FrontTypeEnum.OPEN); // no front boards

        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        return cabinetRequest;
    }
}
