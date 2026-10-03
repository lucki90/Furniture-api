package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopTypeEnum;

/**
 * Kitchen cabinet preparer for BASE_COOKTOP (cabinet under a cooktop/hob).
 *
 * <p>Key characteristics:</p>
 * <ul>
 *   <li>Standard corpus (sides, wreaths, shelves) — same as BASE_ONE_DOOR / BASE_TWO_DOOR</li>
 *   <li>GAS cooktop: no HDF back panel ({@code CabinetTypeEnum.COOKTOP_GAS}) — ventilation required</li>
 *   <li>INDUCTION cooktop: standard HDF back ({@code CabinetTypeEnum.STANDARD})</li>
 *   <li>Front types: DRAWERS (2–3 drawers), TWO_DOORS, ONE_DOOR</li>
 *   <li>Covered with countertop, standing on feet, with plinth</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseCooktopKitchenCabinetPreparer implements KitchenCabinetPreparer {

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        CooktopTypeEnum cooktopType = cabinetRequest.getCooktopType();
        CooktopFrontTypeEnum frontType = cabinetRequest.getCooktopFrontType();

        // Corpus formula:
        // GAS    → COOKTOP_GAS (backHeightHDF=0, ventilation required by PN-83/B-03430)
        // INDUCTION → COOKTOP_INDUCTION (backHeightHDF reduced by 100mm for heat dissipation)
        cabinetRequest.setCabinetType(corpusType(cooktopType, cabinetRequest.isBottomWreathOnFloor()));

        cabinetRequest.setCoveredWithCounterTop(true);
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        // GAS: no back panel (ventilation opening required) — BackPanelCalculator skips when needBacks=false
        // INDUCTION: shorter HDF back panel (handled by COOKTOP_INDUCTION formula)
        cabinetRequest.setNeedBacks(cooktopType != CooktopTypeEnum.GAS);
        cabinetRequest.setStandingOnFeet(true);

        // Standard shelf count (drawers cabinet has 0 default, doors have 1)
        int shelfQuantity = (frontType == CooktopFrontTypeEnum.DRAWERS) ? 0 : cabinetRequest.getShelfQuantity();
        cabinetRequest.setShelfQuantity(shelfQuantity);

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Drawer request — only for DRAWERS front type
        if (frontType == CooktopFrontTypeEnum.DRAWERS) {
            if (cabinetRequest.getDrawerRequest() == null
                    || cabinetRequest.getDrawerRequest().getDrawerQuantity() <= 0) {
                cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                        .drawerQuantity(3)
                        .drawerModel(null)
                        .drawerBaseHdf(false)
                        .build());
            }
        } else {
            cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(0)
                    .drawerModel(null)
                    .drawerBaseHdf(false)
                    .build());
        }

        // Map cooktop front type to existing FrontTypeEnum
        cabinetRequest.setFrontType(mapFrontType(frontType));

        return cabinetRequest;
    }

    private CabinetTypeEnum corpusType(CooktopTypeEnum cooktopType, boolean floorWreath) {
        if (floorWreath) {
            return cooktopType == CooktopTypeEnum.GAS
                    ? CabinetTypeEnum.COOKTOP_GAS_ON_FLOOR : CabinetTypeEnum.COOKTOP_INDUCTION_ON_FLOOR;
        }
        return cooktopType == CooktopTypeEnum.GAS ? CabinetTypeEnum.COOKTOP_GAS : CabinetTypeEnum.COOKTOP_INDUCTION;
    }

    private FrontTypeEnum mapFrontType(CooktopFrontTypeEnum cooktopFrontType) {
        if (cooktopFrontType == null) {
            return FrontTypeEnum.DRAWER;
        }
        return switch (cooktopFrontType) {
            case DRAWERS -> FrontTypeEnum.DRAWER;
            case TWO_DOORS -> FrontTypeEnum.TWO_DOORS;
            case ONE_DOOR -> FrontTypeEnum.ONE_DOOR;
        };
    }
}
