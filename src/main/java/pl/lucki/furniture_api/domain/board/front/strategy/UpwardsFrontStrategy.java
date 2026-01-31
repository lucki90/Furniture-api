package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

public class UpwardsFrontStrategy implements FrontCalcInterface {

  @Override
  public List<BoardDto> calcFronts(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList, PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator) {
    List<BoardDto> fronts = new ArrayList<>();

    int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    int frontHeight = boardCalculator.frontHeight(cabinetRequest, veneerQuantity);
    int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, veneerQuantity);
    BoardDto frontBoard = BoardDto.builder()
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
        .boardName(FRONT_NAME.name())
        .build();

    fronts.add(frontBoard);
    resultBoardList.add(frontBoard);

    return fronts;
  }


}

