package pl.lucki.furniture_api.domain.board.front.strategy.drawer.antaro;


import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.DrawerComponent;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.exception.NoSpaceForDrawerException;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.THIN_BOARD_THICKNESS;

@Slf4j
public class AntaroBlumDrawerCalc implements DrawerCalcInterface {

    private static final String PIPE = " | ";
    private static final String MM = " mm";

    @Override
    public void calc(CabinetRequest cabinetRequest, List<BoardDto> resultBordList, List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade, BoardCalculatorInterface boardCalculator) {
        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        int drawerSlideLength = drawerSlideLength(boardCalculator.internalDepth(cabinetRequest.getDepth(), cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.isNeedBacks()));
        int internalFrontHeight = boardCalculator.totalDrawerFrontsHeight(cabinetRequest.getHeight(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), veneerQuantity, cabinetRequest.getDrawerQuantity());
        int internalFrontWidth = boardCalculator.singleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), veneerQuantity);
        int internalWidth = boardCalculator.internalWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness());

        for (int i = 0; i < cabinetRequest.getDrawerQuantity(); i++) {
            addBoardsAndComponents(cabinetRequest,
                    resultBordList,
                    componentList,
                    drawerSlideLength,
                    internalFrontHeight,
                    internalFrontWidth,
                    internalWidth, scrapedElementFacade);
        }
    }

    @Override
    public void addBoardsAndComponents(CabinetRequest cabinetRequest,
                                       List<BoardDto> resultBordList,
                                       List<ComponentDto> componentList,
                                       int drawerSlideLength,
                                       int frontHeight,
                                       int frontWidth,
                                       int intWidth, ScrapedElementFacade scrapedElementFacade) {
        addFrontBoard(cabinetRequest, resultBordList, frontHeight, frontWidth, scrapedElementFacade);
        addBoards(cabinetRequest, resultBordList, drawerSlideLength, frontHeight, intWidth, scrapedElementFacade);
        addComponent(componentList, drawerSlideLength, scrapedElementFacade);
    }

    @Override
    public void addBoards(CabinetRequest cabinetRequest, List<BoardDto> resultBordList,
                          int drawerSlideLength, int frontHeight, int intWidth, ScrapedElementFacade scrapedElementFacade) {

        resultBordList.add(getDrawerBase(cabinetRequest, drawerSlideLength, intWidth));
        resultBordList.add(getDrawerBack(cabinetRequest, frontHeight, intWidth));
    }

    private static BoardDto getDrawerBase(CabinetRequest cabinetRequest, int drawerSlideLength, int intWidth) {
        return BoardDto.builder()
                .quantity(1)
                .veneerX(0)
                .veneerY(0)
                .boardThickness(THIN_BOARD_THICKNESS.getDistance())
                .sideX(intWidth - 75)
                .sideY(drawerSlideLength - 24)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .boardName(BASE_DRAWER_NAME.getKey())
                .build();
    }

    private BoardDto getDrawerBack(CabinetRequest cabinetRequest, int frontHeight, int intWidth) {
        return BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(0)
                .boardThickness(THIN_BOARD_THICKNESS.getDistance())
                .sideX(intWidth - 87)
                .sideY(drawerBackHeight(frontHeight))
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .boardName(BACK_DRAWER_NAME.getKey())
                .build();
    }


    @Override
    public void addComponent(List<ComponentDto> componentList, int drawerSlideLength, ScrapedElementFacade scrapedElementFacade) {
        componentList.add(DrawerComponent.builder()
                .category(ComponentCategoryEnum.DRAWER.getKey())
                .model(DrawerModelEnum.ANTARO.name() + PIPE + drawerSlideLength + MM)
                .quantity(1)
                .build());
    }

    @Override
    public int drawerSlideLength(int internalDepth) {
        int adjustedDepth = internalDepth - 3;
        if (adjustedDepth < 270) {
            log.error("There is not enough space to adjust the drawer slide length|actualAdjustedDepth={}", adjustedDepth);
            throw new NoSpaceForDrawerException("There is not enough space to adjust the drawer slide length|actualAdjustedDepth=" + adjustedDepth);
        }

        return new TreeMap<>(Map.of(
                300, 270,
                350, 300,
                400, 350,
                450, 400,
                500, 450,
                550, 500,
                600, 550,
                650, 600,
                Integer.MAX_VALUE, 650
        )).ceilingEntry(adjustedDepth).getValue();

    }

    @Override
    public int drawerBackHeight(int frontHeight) {
        int adjustedHeight = frontHeight - 10;
        if (adjustedHeight < 69) {
            log.error("There is not enough space to adjust the drawer slide height|actualAdjustedHeight={}", adjustedHeight);
            throw new NoSpaceForDrawerException("There is not enough space to adjust the drawer slide height|actualAdjustedHeight=" + adjustedHeight);
        }

        return new TreeMap<>(Map.of(
                84, 69,
                116, 84,
                135, 116,
                167, 167,
                Integer.MAX_VALUE, 199
        )).ceilingEntry(adjustedHeight).getValue();
    }
}
