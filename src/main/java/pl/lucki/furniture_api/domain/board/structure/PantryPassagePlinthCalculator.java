package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.PASSAGE_PLINTH_FACE;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.PASSAGE_PLINTH_RECESSED;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

/**
 * Calculates the attached plinth boards mounted to each pantry-passage door leaf.
 */
@Component
public class PantryPassagePlinthCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        if (request.getCabinetType() != CabinetTypeEnum.PANTRY_PASSAGE) {
            return;
        }

        Integer attachedPlinthHeightMm = request.getAttachedPlinthHeightMm();
        Integer attachedPlinthSetbackMm = request.getAttachedPlinthSetbackMm();
        if (attachedPlinthHeightMm == null || attachedPlinthHeightMm <= 0) {
            return;
        }

        MaterialRequest material = request.getMaterialRequest();
        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();
        int veneerQuantity = request.isVarnishedFront() ? 0 : 2;
        FrontTypeEnum frontType = request.getFrontType() == FrontTypeEnum.ONE_DOOR
                ? FrontTypeEnum.ONE_DOOR
                : FrontTypeEnum.TWO_DOORS;
        int doorLeafCount = frontType == FrontTypeEnum.ONE_DOOR ? 1 : 2;
        int doorLeafWidthMm = frontType == FrontTypeEnum.ONE_DOOR
                ? formula.singleFrontWidth(request, veneerQuantity)
                : formula.doubleFrontWidth(request, veneerQuantity);

        if (attachedPlinthSetbackMm != null && attachedPlinthSetbackMm > 0) {
            context.addBoard(BoardDto.builder()
                    .quantity(doorLeafCount)
                    .sideX(attachedPlinthSetbackMm)
                    .sideY(doorLeafWidthMm)
                    .veneerX(0)
                    .veneerY(0)
                    .boardThickness(material.getFrontBoardThickness())
                    .color(material.getFrontColor())
                    .veneerColor(request.isVarnishedFront() ? null : material.getFrontVeneerColor())
                    .material(material.getFrontMaterial())
                    .varnished(request.isVarnishedFront())
                    .boardName(PASSAGE_PLINTH_FACE.name())
                    .build());
        }

        context.addBoard(BoardDto.builder()
                .quantity(doorLeafCount)
                .sideX(attachedPlinthHeightMm)
                .sideY(doorLeafWidthMm)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(material.getFrontBoardThickness())
                .color(material.getFrontColor())
                .veneerColor(request.isVarnishedFront() ? null : material.getFrontVeneerColor())
                .material(material.getFrontMaterial())
                .varnished(request.isVarnishedFront())
                .boardName(PASSAGE_PLINTH_RECESSED.name())
                .build());
    }
}
