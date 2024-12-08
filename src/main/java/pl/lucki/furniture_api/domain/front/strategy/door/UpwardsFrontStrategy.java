package pl.lucki.furniture_api.domain.front.strategy.door;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;
import pl.lucki.furniture_api.domain.front.exception.FrontCalculationException;
import pl.lucki.furniture_api.domain.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.gasLift.LiftDto;
import pl.lucki.furniture_api.domain.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.util.BoardWeightCalculator;
import pl.lucki.furniture_api.domain.util.ComponentNameEnum;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_NAME;

public class UpwardsFrontStrategy extends OneInternalFrontCalcStrategy {

    @Override
    public void calc(CabinetRequest cabinetRequest,
                     List<FurnitureBoard> resultBordList,
                     List<FurnitureComponent> componentList) {
        super.calc(cabinetRequest, resultBordList, componentList);

        FurnitureBoard front = resultBordList.stream()
                .filter(board -> FRONT_NAME.equals(board.getBoardName()))
                .findFirst()
                .orElseThrow(() -> new FrontCalculationException("Something went wrong while calculating upward front"));


//        componentList.add(GasLiftCalculator.calcGTV(front.getSideX(), front.getSideY()));

        componentList.add(FurnitureComponent.builder()
                .name(ComponentNameEnum.HINGE.getName())
                .quantity(HingeCalculator.hingeQuantityCalc(front.getSideX(), front.getSideY(),
                        cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .build());
    }


}

