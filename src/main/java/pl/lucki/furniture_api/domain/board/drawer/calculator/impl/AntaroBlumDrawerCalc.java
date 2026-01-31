package pl.lucki.furniture_api.domain.board.drawer.calculator.impl;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.THIN_BOARD_THICKNESS;

import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

public class AntaroBlumDrawerCalc extends AbstractDrawerCalc {

  private static final int MIN_SLIDE_ADJUSTED_DEPTH = 270;

  private static final int BASE_X_OFFSET = 75;
  private static final int BASE_Y_OFFSET = 24;

  private static final int BACK_X_OFFSET = 87;
  private static final int BACK_HEIGHT_OFFSET = 10;
  private static final int MIN_BACK_ADJUSTED_HEIGHT = 69;

  private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_MAP;
  private static final NavigableMap<Integer, Integer> BACK_HEIGHT_BY_ADJUSTED_FRONT;

  static {
    TreeMap<Integer, Integer> slide = new TreeMap<>();
    slide.put(300, 270);
    slide.put(350, 300);
    slide.put(400, 350);
    slide.put(450, 400);
    slide.put(500, 450);
    slide.put(550, 500);
    slide.put(600, 550);
    slide.put(650, 600);
    slide.put(Integer.MAX_VALUE, 650);
    SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(slide);

    TreeMap<Integer, Integer> back = new TreeMap<>();
    back.put(84, 69);
    back.put(116, 84);
    back.put(135, 116);
    back.put(167, 167);
    back.put(Integer.MAX_VALUE, 199);
    BACK_HEIGHT_BY_ADJUSTED_FRONT = Collections.unmodifiableNavigableMap(back);
  }

  public AntaroBlumDrawerCalc() {
    super(DrawerModelEnum.ANTARO, SLIDE_LENGTH_MAP, MIN_SLIDE_ADJUSTED_DEPTH);
  }

  @Override
  protected void doCalc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      List<ComponentDto> componentList,
      PriceCatalogFacade priceCatalogFacade,
      CabinetTypeCalcFormulaInterface boardCalculator) {

    final int drawerSlideLength = drawerSlideLength(boardCalculator.internalDepth(cabinetRequest));
    final int internalWidth = boardCalculator.internalWidth(cabinetRequest);

    List<BoardDto> fronts = calcFronts(cabinetRequest, resultBoardList, componentList, priceCatalogFacade,
        boardCalculator);

    for (BoardDto front : fronts) {
      int singleFrontHeight = front.getSideX();
      addBoards(cabinetRequest, resultBoardList, drawerSlideLength, singleFrontHeight, internalWidth,
          priceCatalogFacade);
      addComponent(componentList, drawerSlideLength ,priceCatalogFacade);
    }
  }

  private void addBoards(CabinetRequest cabinetRequest,
      List<BoardDto> resultBoardList,
      int drawerSlideLength,
      int frontHeight,
      int internalWidth,
      PriceCatalogFacade priceCatalogFacade) {

    Optional<PriceEntryDto> drawerBoardPrice = getDrawerBoardPrice(cabinetRequest, priceCatalogFacade);

    resultBoardList.add(getDrawerBase(cabinetRequest, drawerSlideLength, internalWidth, drawerBoardPrice));
    resultBoardList.add(getDrawerBack(cabinetRequest, frontHeight, internalWidth, drawerBoardPrice));
  }

  private BoardDto getDrawerBase(CabinetRequest cabinetRequest, int drawerSlideLength, int internalWidth,
      Optional<PriceEntryDto> drawerBoardPrice) {
    return BoardDto.builder()
        .quantity(1)
        .veneerX(0)
        .veneerY(0)
        .boardThickness(THIN_BOARD_THICKNESS.getDistance())
        .sideX(internalWidth - BASE_X_OFFSET)
        .sideY(drawerSlideLength - BASE_Y_OFFSET)
        .color(cabinetRequest.getMaterialRequest().getBoxColor())
        .veneerColor(null)
        .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
        .boardName(BASE_DRAWER_NAME.name())
        .priceEntry(drawerBoardPrice.orElse(null))
        .build();
  }

  private BoardDto getDrawerBack(CabinetRequest cabinetRequest, int frontHeight, int internalWidth,
      Optional<PriceEntryDto> drawerBoardPrice) {
    return BoardDto.builder()
        .quantity(1)
        .veneerX(1)
        .veneerY(0)
        .boardThickness(THIN_BOARD_THICKNESS.getDistance())
        .sideX(internalWidth - BACK_X_OFFSET)
        .sideY(drawerBackHeight(frontHeight))
        .color(cabinetRequest.getMaterialRequest().getBoxColor())
        .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
        .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
        .boardName(BACK_DRAWER_NAME.name())
        .priceEntry(drawerBoardPrice.orElse(null))
        .build();
  }

  public int drawerBackHeight(int frontHeight) {
    final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET;
    validateBackHeight(adjustedHeight, MIN_BACK_ADJUSTED_HEIGHT);
    return BACK_HEIGHT_BY_ADJUSTED_FRONT.ceilingEntry(adjustedHeight).getValue();
  }

  private Optional<PriceEntryDto> getDrawerBoardPrice(CabinetRequest cabinetRequest,
      PriceCatalogFacade priceCatalogFacade) {
    return priceCatalogFacade.getPrice(
        new BoardPriceKey(cabinetRequest.getMaterialRequest().getBoxMaterial(),
            THIN_BOARD_THICKNESS.getDistance(),
            cabinetRequest.getMaterialRequest().getBoxColor(), //TODO lub biała ?
            false));
  }

}
