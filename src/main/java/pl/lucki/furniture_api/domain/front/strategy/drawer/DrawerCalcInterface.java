package pl.lucki.furniture_api.domain.front.strategy.drawer;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.util.List;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_DRAWER_NAME;

public interface DrawerCalcInterface {

    void calc(CabinetRequest cabinetRequest,
              List<FurnitureBoard> resultBordList,
              List<FurnitureComponent> componentList);

    void addBoardsAndComponents(CabinetRequest cabinetRequest,
                                List<FurnitureBoard> resultBordList,
                                List<FurnitureComponent> componentList,
                                int drawerSlideLength,
                                int frontHeight,
                                int frontWidth,
                                int intWidth);

    void addBoards(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList,
                   int drawerSlideLength, int frontHeight, int intWidth);

    void addComponent(List<FurnitureComponent> componentList, int drawerSlideLength);

    int drawerSlideLength(int internalDepth);

    int drawerBackHeight(int frontHeight);

    default void addFrontBoard(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList, int frontHeight, int frontWidth) {
        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        resultBordList.add(FurnitureBoard.builder()
                .quantity(1)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(frontHeight)
                .sideY(frontWidth)
                .color(cabinetRequest.getMaterialRequest().getFrontColor())
                .varnished(cabinetRequest.isVarnishedFront())
                .boardName(FRONT_DRAWER_NAME.getName())
                .build());
    }
}
