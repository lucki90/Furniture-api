package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.OVEN_TRAY_FRONT;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

/**
 * Calculator for the shallow lower drawer (szuflada niska) in a BASE_OVEN cabinet.
 *
 * <p>When {@code ovenLowerSectionType == LOW_DRAWER}, adds:</p>
 * <ul>
 *   <li>Internal drawer boards via the configured drawer system ({@link AbstractDrawerCalc#calcBoardsForSingleDrawer}):
 *       <ul>
 *         <li>Antaro/Tandembox: BASE_DRAWER_NAME (dno 16mm), BACK_DRAWER_NAME (tył 16mm)</li>
 *         <li>Sevroll Ball Slide: additionally FRONT_SUPPORTER_DRAWER_NAME and SIDE_DRAWER_NAME (×2, 18mm)</li>
 *       </ul>
 *   </li>
 *   <li><b>OVEN_TRAY_FRONT</b> — front szuflady szybowej (front board, front material),
 *       obliczany przez {@link FrontCalcInterface#addFrontToList} — poprawnie obsługuje lakierowany/okleinowany:
 *       veneerX=veneerY=2 (okleinowany) lub 0 (lakierowany), veneerColor=null gdy lakierowany.</li>
 *   <li>Slide component (prowadnica) matching the selected drawer system and depth.</li>
 * </ul>
 *
 * <p>Board dimensions and thicknesses are determined by the drawer system strategy,
 * ensuring they match the same drawer system used for regular drawers
 * (correct offsets and thicknesses per system: 16mm Antaro, 18mm Sevroll etc.).</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OvenTrayCalculator implements StructurePartCalculator {

    private final DrawerCalcFactory drawerCalcFactory;

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();

        if (req.getOvenLowerSectionType() != OvenLowerSectionTypeEnum.LOW_DRAWER) {
            return;
        }

        // Must be OvenCabinetCalcFormula
        if (!(context.boardCalculator() instanceof OvenCabinetCalcFormula ovenFormula)) {
            return;
        }

        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();

        // Determine front dimensions
        int frontW = formula.singleFrontWidth(req, 2);
        int frontH = ovenFormula.frontHeight(req, 2);

        // Internal boards + slide component via drawer system strategy
        DrawerRequest drawerRequest = req.getDrawerRequest();
        if (drawerRequest != null && drawerRequest.getDrawerModel() != null) {
            try {
                DrawerCalcInterface calc = drawerCalcFactory.createCalculator(drawerRequest.getDrawerModel());
                if (calc instanceof AbstractDrawerCalc drawerCalc) {
                    // Internal boards: correct thicknesses and offsets per system
                    drawerCalc.calcBoardsForSingleDrawer(context, frontH);

                    // Slide component (prowadnica) based on internal depth
                    int internalDepth = formula.internalDepth(req);
                    int slideLength = drawerCalc.drawerSlideLength(internalDepth);
                    drawerCalc.addComponent(context, slideLength);
                    log.debug("OvenTrayCalculator: dodano szufladę niską {} frontH={}mm prowadnica={}mm",
                            drawerRequest.getDrawerModel(), frontH, slideLength);
                } else {
                    log.warn(
                            "OvenTrayCalculator: kalkulator szuflady nie jest AbstractDrawerCalc — pomijam płyty i prowadnicę");
                }
            } catch (Exception e) {
                log.warn("OvenTrayCalculator: błąd kalkulacji szuflady niskiej: {}", e.getMessage());
            }
        } else {
            log.debug("OvenTrayCalculator: brak drawerModel — pomijam płyty i prowadnicę szuflady");
        }

        // OVEN_TRAY_FRONT — front szuflady szybowej.
        // Używamy FrontCalcInterface.addFrontToList() — analogicznie jak DrawerXFrontsStrategy —
        // aby poprawnie obsłużyć: lakierowany (varnished=true → veneer=0, veneerColor=null),
        // okleinowany (veneerX=veneerY=2), grubość i kolor materiału frontowego.
        if (frontH > 0 && frontW > 0) {
            List<BoardDto> tempList = new ArrayList<>();
            FrontCalcInterface frontCalc = ctx -> List.of(); // stub — potrzebujemy tylko addFrontToList()
            frontCalc.addFrontToList(OVEN_TRAY_FRONT, req, tempList, frontH, frontW, null);
            context.addAllBoards(tempList);
        }
    }
}
