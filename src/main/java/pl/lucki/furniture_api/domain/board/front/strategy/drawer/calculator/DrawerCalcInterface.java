package pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_DRAWER_NAME;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

public interface DrawerCalcInterface {

  void calc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      BoardCalculatorInterface boardCalculator);

  default void addFrontBoard(CabinetRequest cabinetRequest, List<BoardDto> resultBoardList, int frontHeight,
      int frontWidth, PriceCatalogFacade priceCatalogFacade) {
    int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    resultBoardList.add(BoardDto.builder()
        .quantity(1)
        .veneerX(veneerQuantity)
        .veneerY(veneerQuantity)
        .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
        .sideX(frontHeight)
        .sideY(frontWidth)
        .color(cabinetRequest.getMaterialRequest().getFrontColor())
        .veneerColor(veneerQuantity == 0 ? null : cabinetRequest.getMaterialRequest().getFrontVeneerColor())
        .material(cabinetRequest.getMaterialRequest().getFrontMaterial().name())
        .varnished(cabinetRequest.isVarnishedFront())
        .boardName(FRONT_DRAWER_NAME.name())
        .build());
  }
}
