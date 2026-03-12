package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Kitchen cabinet preparer for BASE_DISHWASHER_FREESTANDING (freestanding dishwasher, visualization only).
 *
 * <p>No boards are calculated — this is a purely visual placeholder in the SVG layout.
 * Uses DISHWASHER formula (no sides, no wreaths) + OPEN front (no front boards).</p>
 *
 * <ul>
 *   <li>Width: freely entered by user (e.g. 450, 600mm)</li>
 *   <li>Height (corpus): user-entered (default 720mm = 820mm total with 100mm plinth)</li>
 *   <li>Depth: user-entered (default 570mm)</li>
 *   <li>0 boards total — visualization only</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseDishwasherFreestandingKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.DISHWASHER);

        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setNeedBacks(false);
        cabinetRequest.setStandingOnFeet(false);

        cabinetRequest.setShelfQuantity(0);
        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // OPEN = no front boards — freestanding dishwasher is visualization only
        cabinetRequest.setFrontType(FrontTypeEnum.OPEN);

        return cabinetRequest;
    }
}
