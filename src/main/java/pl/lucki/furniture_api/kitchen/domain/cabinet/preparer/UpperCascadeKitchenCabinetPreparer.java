package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Preparer dla szafki wiszącej kaskadowej (UPPER_CASCADE).
 * Szafka składa się z dwóch segmentów o różnych głębokościach (dolny głębszy, górny płytszy).
 * Do kalkulacji materiałów używana jest głębokość dolnego (głębszego) segmentu — podana w polu depth.
 * Sumaryczna wysokość obu segmentów jest podana w polu height.
 */
@Service
@RequiredArgsConstructor
public class UpperCascadeKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);
        cabinetRequest.setBackInGroove(false);
        // isFrontExtended: wartość pochodzi z requesta (nie nadpisujemy — false domyślnie)
        cabinetRequest.setFrontType(cabinetRequest.isLiftUp() ? FrontTypeEnum.UPWARDS : FrontTypeEnum.ONE_DOOR);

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

        // Szafka wisząca kaskadowa — pozycja Y obliczana z ustawień projektu (PositioningMode).

        return cabinetRequest;
    }
}
