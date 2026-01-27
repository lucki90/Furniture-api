package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

public class NoFrontCalcStrategy implements FrontCalcInterface {

  @Override
  public void calc(CabinetRequest cabinetRequest, List<BoardDto> resultBoardList, List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade, BoardCalculatorInterface boardCalculator) {
    //empty method because there is no front to calculate
  }
}
