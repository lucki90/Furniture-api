package pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_DRAWER_NAME;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

public interface DrawerCalcInterface {

  void calc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      List<ComponentDto> componentList,
      ScrapedElementFacade scrapedElementFacade,
      BoardCalculatorInterface boardCalculator);

  default void addFrontBoard(CabinetRequest cabinetRequest, List<BoardDto> resultBordList, int frontHeight,
      int frontWidth, ScrapedElementFacade scrapedElementFacade) {
    int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    resultBordList.add(BoardDto.builder()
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
        .boardName(FRONT_DRAWER_NAME.getKey())
        .build());
  }
}
