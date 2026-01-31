package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

public class DrawerXFrontsStrategy implements FrontCalcInterface {

  @Override
  public List<BoardDto> calcFronts(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator) {

    int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    final int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, veneerQuantity);

    Optional<PriceEntryDto> frontPrice = getFrontPrice(cabinetRequest, priceCatalogFacade);

    if (isFrontHeightsDefined(cabinetRequest)) {
      return addDefinedHeightsDrawers(cabinetRequest, resultBoardList, frontWidth, frontPrice);
    }

    return addEqualsHeightDrawers(cabinetRequest, resultBoardList, veneerQuantity, frontWidth, frontPrice,
        boardCalculator);
  }

  private List<BoardDto> addDefinedHeightsDrawers(CabinetRequest cabinetRequest, List<BoardDto> resultBoardList,
      int frontWidth, Optional<PriceEntryDto> frontPrice) {
    List<BoardDto> fronts = new ArrayList<>();

    cabinetRequest.getDrawerRequest().getDrawerFrontDetails()
        .forEach(height -> fronts.add(
            addFrontToList(
                FrontTypeEnum.DRAWER,
                cabinetRequest,
                resultBoardList,
                height.getHeight(),
                frontWidth,
                frontPrice.orElse(null))));
    return fronts;
  }

  private List<BoardDto> addEqualsHeightDrawers(CabinetRequest cabinetRequest, List<BoardDto> resultBoardList,
      int veneerQuantity,
      int frontWidth, Optional<PriceEntryDto> frontPrice,
      CabinetTypeCalcFormulaInterface boardCalculator) {

    final int singleFrontHeight = boardCalculator.drawerXEqualsFrontHeight(cabinetRequest, veneerQuantity);

    List<BoardDto> fronts;
    int drawerQuantity = cabinetRequest.getDrawerRequest().getDrawerQuantity();
    fronts = IntStream.range(0, drawerQuantity).mapToObj(i -> addFrontToList(
            FrontTypeEnum.DRAWER,
            cabinetRequest,
            resultBoardList,
            singleFrontHeight,
            frontWidth,
            frontPrice.orElse(null)))
        .collect(Collectors.toList());
    return fronts;
  }

  private static boolean isFrontHeightsDefined(CabinetRequest cabinetRequest) {
    return cabinetRequest.getDrawerRequest().getDrawerFrontDetails() != null &&
        !cabinetRequest.getDrawerRequest().getDrawerFrontDetails().isEmpty();
  }

  private Optional<PriceEntryDto> getFrontPrice(CabinetRequest cabinetRequest,
      PriceCatalogFacade priceCatalogFacade) {
    return priceCatalogFacade.getPrice(
        new BoardPriceKey(cabinetRequest.getMaterialRequest().getFrontMaterial(),
            cabinetRequest.getMaterialRequest().getFrontBoardThickness(),
            cabinetRequest.getMaterialRequest().getFrontColor(),
            cabinetRequest.isVarnishedFront()));
  }

}

