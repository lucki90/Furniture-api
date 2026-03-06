package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;

/**
 * Kitchen cabinet preparer for BASE_SINK (sink base cabinet).
 *
 * <p>Key characteristics of a sink cabinet:</p>
 * <ul>
 *   <li>No shelves — technical space for plumbing</li>
 *   <li>HDF back panel: only 100mm strip at the bottom (via SINK or SINK_ON_FLOOR calc formula)</li>
 *   <li>3 front variants: 1 door, 2 doors, 1 drawer (Antaro/Tandembox recommended)</li>
 *   <li>Optional apron (masking panel at the top, default ON, 150mm)</li>
 *   <li>Covered with countertop, standing on feet</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseSinkKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        // Corpus formula — SINK or SINK_ON_FLOOR (both have 100mm HDF back)
        cabinetRequest.setCabinetType(
                cabinetRequest.isBottomWreathOnFloor()
                        ? CabinetTypeEnum.SINK_ON_FLOOR
                        : CabinetTypeEnum.SINK);

        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setStandingOnFeet(true);

        // No shelves under sink — technical space for plumbing
        cabinetRequest.setShelfQuantity(0);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Drawer request: only for DRAWER front type (e.g. Antaro under the sink)
        SinkFrontTypeEnum sinkFrontType = cabinetRequest.getSinkFrontType();
        if (sinkFrontType == SinkFrontTypeEnum.DRAWER) {
            // Keep drawerRequest from frontend (model and qty already set by base-sink-request-mapper)
            // Fall back to a single drawer if nothing was sent
            if (cabinetRequest.getDrawerRequest() == null
                    || cabinetRequest.getDrawerRequest().getDrawerQuantity() <= 0) {
                cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                        .drawerQuantity(1)
                        .drawerModel(null)
                        .drawerBaseHdf(false)
                        .build());
            }
        } else {
            // Non-drawer types: no drawer components
            cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(0)
                    .drawerModel(null)
                    .drawerBaseHdf(false)
                    .build());
        }

        // Determine front strategy based on sinkFrontType and apron setting
        cabinetRequest.setFrontType(determineFrontType(sinkFrontType, cabinetRequest.isSinkApronEnabled()));

        return cabinetRequest;
    }

    private FrontTypeEnum determineFrontType(SinkFrontTypeEnum sinkFrontType, boolean apronEnabled) {
        if (sinkFrontType == null) {
            // Default: two doors without apron
            return apronEnabled ? FrontTypeEnum.SINK_TWO_DOORS : FrontTypeEnum.TWO_DOORS;
        }
        if (apronEnabled) {
            return switch (sinkFrontType) {
                case ONE_DOOR -> FrontTypeEnum.SINK_ONE_DOOR;
                case TWO_DOORS -> FrontTypeEnum.SINK_TWO_DOORS;
                case DRAWER -> FrontTypeEnum.SINK_DRAWER;
            };
        } else {
            return switch (sinkFrontType) {
                case ONE_DOOR -> FrontTypeEnum.ONE_DOOR;
                case TWO_DOORS -> FrontTypeEnum.TWO_DOORS;
                case DRAWER -> FrontTypeEnum.DRAWER;
            };
        }
    }
}
