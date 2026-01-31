package pl.lucki.furniture_api.domain.board.drawer.calculator;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

public interface DrawerCalcInterface {

  void calcDrawers(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator);

}
