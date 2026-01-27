package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

public class DrawerFrontCalcStrategy implements FrontCalcInterface {

  /**
   * Przy dodawaniu nowego typu szfulad nalezy dodac kalkulator i walidator do nowego enuma w DrawerModelEnum
   *
   * @param cabinetRequest     - request wyslany od klienta
   * @param resultBoardList    - lista plyt potrzebnych do szafki
   * @param componentList      - lista komponentow potrzebych do szafki
   * @param priceCatalogFacade - serwis sluzacy do pobierania aktualnych cen
   * @param boardCalculator    - kalkulator wymiarów płyt
   */
  @Override
  public void calc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      BoardCalculatorInterface boardCalculator) {

    DrawerModelEnum drawerModel = cabinetRequest.getDrawerModel();

    //calculate
    DrawerCalcInterface drawerCalculator = drawerModel.createCalculator();
    drawerCalculator
        .calc(cabinetRequest, resultBoardList, componentList, priceCatalogFacade, boardCalculator);
  }
}
