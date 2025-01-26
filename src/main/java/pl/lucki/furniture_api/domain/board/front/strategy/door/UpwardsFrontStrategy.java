package pl.lucki.furniture_api.domain.board.front.strategy.door;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeTypeEnum;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

public class UpwardsFrontStrategy implements FrontCalcInterface {

    @Override
    public void calc(CabinetRequest cabinetRequest,
                     List<BoardDto> resultBordList,
                     List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade, BoardCalculatorInterface boardCalculator) {
        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        int frontHeight = boardCalculator.frontHeight(cabinetRequest.getHeight(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), veneerQuantity);
        int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), veneerQuantity);
        BoardDto frontBoard = BoardDto.builder()
                .quantity(1)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(frontHeight)
                .sideY(frontWidth)
                .color(cabinetRequest.getMaterialRequest().getFrontColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getFrontVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getFrontMaterial().name())
                .varnished(cabinetRequest.isVarnishedFront())
                .boardName(FRONT_NAME.getKey())
                .build();

        resultBordList.add(frontBoard);

        componentList.add(HingeComponent.builder()
                .category(ComponentCategoryEnum.HINGE.getKey())
                .model(HingeTypeEnum.BLUM_STANDARD_QUIET.name())
                .quantity(HingeCalculator.hingeQuantityCalc(frontWidth, frontHeight,
                        cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .build());

        componentList.add(GasLiftCalculator.calcGTV(frontWidth, frontHeight));
    }


}

