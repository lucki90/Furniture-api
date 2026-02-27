package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer dla szafki wiszącej otwartej — bez drzwi (UPPER_OPEN_SHELF).
 * Szafka wisząca: brak cokołu, brak blatu, montowana na szynie, bez frontu.
 */
@Service
@RequiredArgsConstructor
public class UpperOpenShelfKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setFrontType(FrontTypeEnum.OPEN);

        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setStandingOnFeet(false);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Szafka wisząca otwarta — brak frontu (OPEN).
        // Użytkownik podaje wysokość korpusu bezpośrednio.

        return cabinetRequest;
    }
}
