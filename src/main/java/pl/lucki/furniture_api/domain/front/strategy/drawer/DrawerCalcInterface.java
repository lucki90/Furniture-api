package pl.lucki.furniture_api.domain.front.strategy.drawer;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_DRAWER_NAME;

public interface DrawerCalcInterface {
    void calc(CabinetRequest cabinetRequest,
              List<FurnitureBoard> resultBordList,
              List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade);

    void addBoardsAndComponents(CabinetRequest cabinetRequest,
                                List<FurnitureBoard> resultBordList,
                                List<ComponentDto> componentList,
                                int drawerSlideLength,
                                int frontHeight,
                                int frontWidth,
                                int intWidth, ScrapedElementFacade scrapedElementFacade);

    void addBoards(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList,
                   int drawerSlideLength, int frontHeight, int intWidth, ScrapedElementFacade scrapedElementFacade);

    void addComponent(List<ComponentDto> componentList, int drawerSlideLength, ScrapedElementFacade scrapedElementFacade);

    int drawerSlideLength(int internalDepth);

    int drawerBackHeight(int frontHeight);

    default void addFrontBoard(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList, int frontHeight, int frontWidth, ScrapedElementFacade scrapedElementFacade) {
        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        resultBordList.add(FurnitureBoard.builder()
                .quantity(1)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(frontHeight)
                .sideY(frontWidth)
                .color(cabinetRequest.getMaterialRequest().getFrontColor())
                .material(cabinetRequest.getMaterialRequest().getFrontMaterial().name())
                .varnished(cabinetRequest.isVarnishedFront())
                .boardName(FRONT_DRAWER_NAME.getKey())
                .build());
    }
}
