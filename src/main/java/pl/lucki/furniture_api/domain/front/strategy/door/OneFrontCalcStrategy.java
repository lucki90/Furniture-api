package pl.lucki.furniture_api.domain.front.strategy.door;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;
import pl.lucki.furniture_api.domain.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.util.BoardCalculator;
import pl.lucki.furniture_api.domain.util.ComponentNameEnum;
import pl.lucki.furniture_api.domain.util.HingeCalculator;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.util.List;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_NAME;

public class OneFrontCalcStrategy implements FrontCalcInterface {
    @Override
    public void calc(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList, List<FurnitureComponent> componentList) {
        FurnitureBoard frontBoard = FurnitureBoard.builder()
                .quantity(1)
                .veneerX(2)
                .veneerY(2)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(BoardCalculator.calcInternalFrontHeight(cabinetRequest.getHeight(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                //TODO do poprawki, jak lakierowany, to licz bez oklein
                .sideY(BoardCalculator.calcInternalSingleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                .color(cabinetRequest.getMaterialRequest().getFrontColor())
                .painted(MaterialTypeEnum.MDF.equals(cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .boardName(FRONT_NAME.getName())
                .build();

        resultBordList.add(frontBoard);

        componentList.add(FurnitureComponent.builder()
                .componentName(ComponentNameEnum.HINGE.getName())
                .quantity(HingeCalculator.hingeQuantityCalc(frontBoard.getSideX(), frontBoard.getSideY(),
                        cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .build());

    }
}
