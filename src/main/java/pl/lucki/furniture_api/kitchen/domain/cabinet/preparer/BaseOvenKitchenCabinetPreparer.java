package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

/**
 * Kitchen cabinet preparer for BASE_OVEN (built-in oven in base cabinet).
 *
 * <p>Corpus structure (top → bottom):</p>
 * <pre>
 *   BLAT + DWIE GÓRNE LISTWY
 *   [BLENDA opcjonalna — ovenApronHeightMm]
 *   OTWÓR NA PIEKARNIK — 600mm (standard) / 455mm (compact)
 *   SEPARATOR (przegroda pozioma)
 *   SEKCJA DOLNA: szuflada niska / drzwi / brak
 *   WIENIEC DOLNY
 *   NÓŻKI
 * </pre>
 *
 * <p>Front mapping:</p>
 * <ul>
 *   <li>{@link OvenLowerSectionTypeEnum#LOW_DRAWER}  → frontType=OPEN (OvenTrayCalculator handles boards, no hinges)</li>
 *   <li>{@link OvenLowerSectionTypeEnum#HINGED_DOOR} → frontType=ONE_DOOR (standard hinges)</li>
 *   <li>{@link OvenLowerSectionTypeEnum#NONE}        → frontType=OPEN</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BaseOvenKitchenCabinetPreparer implements KitchenCabinetPreparer {

    public static final int BOX_BOARD_THICKNESS_MM = 18;

    @Override
    public CabinetRequest prepare(CabinetRequest cabinetRequest) {
        OvenLowerSectionTypeEnum lowerSection = cabinetRequest.getOvenLowerSectionType();

        cabinetRequest.setCabinetType(CabinetTypeEnum.BASE_OVEN);

        cabinetRequest.setCoveredWithCounterTop(true); // szafka pod blatem — dwie górne listwy
        cabinetRequest.setHanging(false);
        cabinetRequest.setHangingOnRail(false);
        cabinetRequest.setBackInGroove(false);
        cabinetRequest.setFrontExtended(false);
        cabinetRequest.setNeedBacks(true);  // HDF tył — tylko za sekcją dolną (formuła ogranicza wysokość)
        // Nóżki wyliczane przez PlinthCalculationService (FEET_100) — false żeby uniknąć duplikatu KITCHEN_STANDARD
        cabinetRequest.setStandingOnFeet(false);
        cabinetRequest.setShelfQuantity(0); // brak półek — otwór wypełnia piekarnik

        cabinetRequest.getMaterialRequest().setBoxMaterial(MaterialCode.BOARD_CHIPBOARD);
        cabinetRequest.getMaterialRequest().setBoxBoardThickness(BOX_BOARD_THICKNESS_MM);
        cabinetRequest.getMaterialRequest().setFrontBoardThickness(18);

        // Front mapping
        FrontTypeEnum frontType = resolveFrontType(lowerSection);
        cabinetRequest.setFrontType(frontType);

        // Drawer request — zachowaj drawerModel dla LOW_DRAWER (używany do kalkulacji prowadnicy)
        // Dla HINGED_DOOR i NONE: reset do null (brak szuflady)
        DrawerRequest existingDrawer = cabinetRequest.getDrawerRequest();
        if (lowerSection == OvenLowerSectionTypeEnum.LOW_DRAWER
                && existingDrawer != null && existingDrawer.getDrawerModel() != null) {
            cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(0)
                    .drawerModel(existingDrawer.getDrawerModel())  // zachowaj model prowadnicy
                    .drawerBaseHdf(false)
                    .build());
        } else {
            cabinetRequest.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(0)
                    .drawerModel(null)
                    .drawerBaseHdf(false)
                    .build());
        }

        return cabinetRequest;
    }

    private FrontTypeEnum resolveFrontType(OvenLowerSectionTypeEnum lowerSection) {
        if (lowerSection == null) {
            return FrontTypeEnum.OPEN;
        }
        return switch (lowerSection) {
            case HINGED_DOOR -> FrontTypeEnum.ONE_DOOR;
            case LOW_DRAWER, NONE -> FrontTypeEnum.OPEN;
        };
    }
}
