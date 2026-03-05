package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@Service
public class BaseTwoDoorsKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(
                cabinetRequest.isBottomWreathOnFloor() ? CabinetTypeEnum.BOTTOM_ON_FLOOR : CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setFrontType(FrontTypeEnum.TWO_DOORS);

        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setStandingOnFeet(true);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Uzytkownik podaje wysokosc korpusu bezposrednio — nie odejmujemy cokolu ani blatu.

        return cabinetRequest;
    }

}
