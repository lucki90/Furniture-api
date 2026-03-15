package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.HoodFrontTypeEnum;

/**
 * Kitchen cabinet preparer for UPPER_HOOD (cabinet housing a built-in cooktop hood/extractor fan).
 *
 * <p>Key characteristics:</p>
 * <ul>
 *   <li>Hanging cabinet (TOP zone) — mounted on wall rail, no plinth, no countertop</li>
 *   <li>Standard corpus: sides, top/bottom wreaths, HDF back</li>
 *   <li>No shelves by default — hood mechanism occupies interior</li>
 *   <li>Optional internal hood screen (blenda wewnętrzna) masking hood controls</li>
 *   <li>Front: FLAP (lift-up → UPWARDS — siłowniki GTV + zawiasy poziome), TWO_DOORS, or OPEN</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class UpperHoodKitchenCabinetPreparer implements KitchenCabinetPreparer {

    private static final int DEFAULT_HOOD_SCREEN_HEIGHT_MM = 100;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        cabinetRequest.setCabinetType(CabinetTypeEnum.STANDARD);
        cabinetRequest.setCoveredWithCounterTop(false);
        cabinetRequest.setHanging(true);
        cabinetRequest.setHangingOnRail(true);
        cabinetRequest.setBackInGroove(false);
        // isFrontExtended: wartość pochodzi z requesta (nie nadpisujemy — false domyślnie)
        // Lift-up dla okapu jest obsługiwany przez hoodFrontType=FLAP → FrontTypeEnum.UPWARDS
        cabinetRequest.setNeedBacks(true);
        cabinetRequest.setStandingOnFeet(false);
        cabinetRequest.setShelfQuantity(0);  // Hood occupies the interior — no adjustable shelves

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(18);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Map hood front type to existing FrontTypeEnum
        cabinetRequest.setFrontType(mapFrontType(cabinetRequest.getHoodFrontType()));

        // No drawers in hood cabinet
        cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                .drawerQuantity(0)
                .drawerModel(null)
                .drawerBaseHdf(false)
                .build());

        // Hood screen defaults — use value from request if set, otherwise apply default
        if (cabinetRequest.isHoodScreenEnabled() && cabinetRequest.getHoodScreenHeightMm() <= 0) {
            cabinetRequest.setHoodScreenHeightMm(DEFAULT_HOOD_SCREEN_HEIGHT_MM);
        }

        return cabinetRequest;
    }

    /**
     * Maps hood-specific front type to standard {@link FrontTypeEnum}.
     *
     * <p>FLAP maps to {@link FrontTypeEnum#UPWARDS} — this reuses the existing lift-up infrastructure:
     * <ul>
     *   <li>{@code UpwardsFrontStrategy} — same board dimensions as ONE_DOOR</li>
     *   <li>{@code ComponentService.calculateHinges(upwards=true)} — Blum hinges with swapped axes
     *       (horizontal hinge axis for lift-up)</li>
     *   <li>{@code ComponentService.calculateGasLift()} — automatically adds GTV gas lift struts</li>
     *   <li>Front milling uses height dimension (sideX) instead of width — correct for klapa</li>
     * </ul>
     */
    private FrontTypeEnum mapFrontType(HoodFrontTypeEnum hoodFrontType) {
        if (hoodFrontType == null) {
            return FrontTypeEnum.UPWARDS;
        }
        return switch (hoodFrontType) {
            case FLAP -> FrontTypeEnum.UPWARDS;   // lift-up klapa → siłowniki GTV + zawiasy poziome
            case TWO_DOORS -> FrontTypeEnum.TWO_DOORS;
            case OPEN -> FrontTypeEnum.OPEN;
        };
    }
}
