package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Kitchen cabinet preparer for BASE_DISHWASHER (built-in dishwasher front module).
 *
 * <p>A dishwasher module has no corpus — no side panels, no wreath boards, no shelves,
 * no HDF back. Only one front board (standard ONE_DOOR formula) is calculated.</p>
 *
 * <ul>
 *   <li>Width: 450 or 600mm only</li>
 *   <li>Height (corpus): 720mm standard (= 820mm total including 100mm plinth)</li>
 *   <li>Depth: 570mm standard</li>
 *   <li>No shelves, no drawers, no HDF back</li>
 *   <li>Covered with countertop, standing on feet</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseDishwasherKitchenCabinetPreparer implements KitchenCabinetPreparer {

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

        cabinetRequest.setFrontType(FrontTypeEnum.ONE_DOOR);

        return cabinetRequest;
    }
}
