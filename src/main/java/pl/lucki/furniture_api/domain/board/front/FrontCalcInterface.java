package pl.lucki.furniture_api.domain.board.front;

import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

public interface FrontCalcInterface {

  List<BoardDto> calcFronts(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator);

  default BoardDto addFrontToList(
      FrontTypeEnum frontType,
      CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      int height,
      int width,
      PriceEntryDto priceEntryDto) {

    boolean varnishedFront = cabinetRequest.isVarnishedFront();
    int veneerQuantity = varnishedFront ? 0 : 2;
    String veneerColor = veneerQuantity == 0 ? null : cabinetRequest.getMaterialRequest().getFrontVeneerColor();

    BoardDto front = BoardDto.builder()
        .quantity(1)
        .veneerX(veneerQuantity)
        .veneerY(veneerQuantity)
        .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
        .sideX(height)
        .sideY(width)
        .color(cabinetRequest.getMaterialRequest().getFrontColor())
        .veneerColor(veneerColor)
        .material(cabinetRequest.getMaterialRequest().getFrontMaterial().name())
        .varnished(varnishedFront)
        .boardName(frontType.name())
        .build();

    if (priceEntryDto != null) {
      front.setPriceEntry(priceEntryDto);
    }

    resultBoardList.add(front);

    return front;
  }

}