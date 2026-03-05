package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer for base kitchen cabinet with equal-height drawers.
 *
 * <p>This cabinet type features:</p>
 * <ul>
 *   <li>Multiple drawers of equal height</li>
 *   <li>Standard base cabinet construction (standing on feet, with counter top)</li>
 *   <li>Configurable drawer system (ANTARO or SEVROLL_BALL)</li>
 *   <li>No shelves (drawer cabinet)</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseWithDrawersKitchenCabinetPreparer implements KitchenCabinetPreparer {

    private static final int DEFAULT_DRAWER_QUANTITY = 3;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        // Standard base cabinet settings
        cabinetRequest.setCabinetType(
                cabinetRequest.isBottomWreathOnFloor() ? CabinetTypeEnum.BOTTOM_ON_FLOOR : CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);

        // Set front type to DRAWER
        cabinetRequest.setFrontType(FrontTypeEnum.DRAWER);

        // Configure drawer request
        DrawerRequest existingDrawerRequest = cabinetRequest.getDrawerRequest();
        int drawerQuantity = (existingDrawerRequest != null && existingDrawerRequest.getDrawerQuantity() > 0)
                ? existingDrawerRequest.getDrawerQuantity()
                : DEFAULT_DRAWER_QUANTITY;

        DrawerModelEnum drawerModel = (existingDrawerRequest != null && existingDrawerRequest.getDrawerModel() != null)
                ? existingDrawerRequest.getDrawerModel()
                : DrawerModelEnum.ANTARO_TANDEMBOX;

        boolean drawerBaseHdf = existingDrawerRequest != null && existingDrawerRequest.isDrawerBaseHdf();

        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(drawerQuantity)
                .drawerModel(drawerModel)
                .drawerBaseHdf(drawerBaseHdf)
                .drawerFrontDetails(null) // equal height drawers - no custom details
                .build());

        // No shelves in drawer cabinet
        cabinetRequest.setShelfQuantity(0);

        // Standard cabinet features
        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setStandingOnFeet(true);

        // Material settings
        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Uzytkownik podaje wysokosc korpusu bezposrednio — nie odejmujemy cokolu ani blatu.

        return cabinetRequest;
    }
}
