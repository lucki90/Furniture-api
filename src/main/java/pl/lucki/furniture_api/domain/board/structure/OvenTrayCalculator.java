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
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;

/**
 * Calculator for the shallow lower drawer in a BASE_OVEN cabinet.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OvenTrayCalculator implements StructurePartCalculator {

    private final DrawerCalcFactory drawerCalcFactory;

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();

        if (request.getOvenLowerSectionType() != OvenLowerSectionTypeEnum.LOW_DRAWER) {
            return;
        }

        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();
        if (request.getCabinetType() != pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum.BASE_OVEN
                && !(formula instanceof OvenCabinetCalcFormula)) {
            return;
        }

        int frontWidth = formula.singleFrontWidth(request, 2);
        int frontHeight = formula.frontHeight(request, 2);

        DrawerRequest drawerRequest = request.getDrawerRequest();
        if (drawerRequest == null || drawerRequest.getDrawerModel() == null) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "DrawerRequest with drawerModel is required for BASE_OVEN LOW_DRAWER calculation");
        }

        DrawerCalcInterface drawerCalcInterface = drawerCalcFactory.createCalculator(drawerRequest.getDrawerModel());
        if (!(drawerCalcInterface instanceof AbstractDrawerCalc drawerCalc)) {
            throw new BoardServiceException(
                    "ex.calculation.drawer.unsupported",
                    "Drawer calculator must extend AbstractDrawerCalc for BASE_OVEN LOW_DRAWER: "
                            + drawerRequest.getDrawerModel());
        }

        drawerCalc.calcBoardsForSingleDrawer(context, frontHeight);

        int internalDepth = formula.internalDepth(request);
        int slideLength = drawerCalc.drawerSlideLength(internalDepth);
        drawerCalc.addComponent(context, slideLength);
        log.debug("OvenTrayCalculator: added low drawer {} frontH={}mm slide={}mm",
                drawerRequest.getDrawerModel(), frontHeight, slideLength);

        if (frontHeight > 0 && frontWidth > 0) {
            List<BoardDto> tempList = new ArrayList<>();
            FrontCalcInterface frontCalc = ctx -> List.of();
            frontCalc.addFrontToList(OVEN_TRAY_FRONT, request, tempList, frontHeight, frontWidth, null);
            context.addAllBoards(tempList);
        }
    }
}
