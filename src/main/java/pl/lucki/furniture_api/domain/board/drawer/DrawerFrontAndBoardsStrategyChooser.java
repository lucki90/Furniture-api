package pl.lucki.furniture_api.domain.board.drawer;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

//TODO znalezc lepsza nazwe dla tej klasy
public class DrawerFrontAndBoardsStrategyChooser implements FrontCalcInterface {

  /**
   * Przy dodawaniu nowego typu szfulad nalezy dodac kalkulator i walidator do nowego enuma w DrawerModelEnum
   *
   * @param cabinetRequest     - request wyslany od klienta
   * @param resultBoardList    - lista plyt potrzebnych do szafki
   * @param componentList      - lista komponentow potrzebych do szafki
   * @param priceCatalogFacade - serwis sluzacy do pobierania aktualnych cen
   * @param boardCalculator    - kalkulator wymiarów płyt
   * @return
   */
  @Override
  public List<BoardDto> calcFronts(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator) {

    DrawerModelEnum drawerModel = cabinetRequest.getDrawerRequest()
        .getDrawerModel();

    //calculate
    DrawerCalcInterface drawerCalculator = drawerModel.createCalculator();
    drawerCalculator
        .calcDrawers(cabinetRequest, resultBoardList, componentList, priceCatalogFacade, boardCalculator);

    return resultBoardList;
  }
}
