package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer dla szafki wiszącej z dwojgiem drzwi (UPPER_TWO_DOOR).
 * Szafka wisząca: brak cokołu, brak blatu, montowana na szynie.
 */
@Service
@RequiredArgsConstructor
public class UpperTwoDoorsKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);
        cabinetRequest.setBackInGroove(false);
        // isFrontExtended: wartość pochodzi z requesta (nie nadpisujemy — false domyślnie)
        // Lift-up (UPWARDS) niedostępne dla szafki z dwojgiem drzwi — zawsze TWO_DOORS
        cabinetRequest.setFrontType(FrontTypeEnum.TWO_DOORS);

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

        // Szafka wisząca — użytkownik podaje wysokość korpusu bezpośrednio.
        // Brak cokołu, brak blatu. Pozycja Y obliczana z ustawień projektu (PositioningMode).

        return cabinetRequest;
    }
}
