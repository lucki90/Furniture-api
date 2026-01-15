    package pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.THIN_BOARD_THICKNESS;

import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.model.DrawerComponent;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.exception.NoSpaceForDrawerException;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

@Slf4j
public class AntaroBlumDrawerCalc implements DrawerCalcInterface {

  // Formatting
  private static final String PIPE = " | ";
  private static final String MM = " mm";

  // Offsets and thresholds
  private static final int INTERNAL_DEPTH_OFFSET = 3;
  private static final int MIN_SLIDE_ADJUSTED_DEPTH = 270;

  private static final int BASE_X_OFFSET = 75;
  private static final int BASE_Y_OFFSET = 24;

  private static final int BACK_X_OFFSET = 87;
  private static final int BACK_HEIGHT_OFFSET = 10;
  private static final int MIN_BACK_ADJUSTED_HEIGHT = 69;

  // Static maps (ordered) for calculations
  private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_BY_ADJUSTED_DEPTH;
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
    SLIDE_LENGTH_BY_ADJUSTED_DEPTH = Collections.unmodifiableNavigableMap(slide);

    TreeMap<Integer, Integer> back = new TreeMap<>();
    back.put(84, 69);
    back.put(116, 84);
    back.put(135, 116);
    back.put(167, 167);
    back.put(Integer.MAX_VALUE, 199);
    BACK_HEIGHT_BY_ADJUSTED_FRONT = Collections.unmodifiableNavigableMap(back);
  }

  @Override
  public void calc(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      List<ComponentDto> componentList,
      ScrapedElementFacade scrapedElementFacade,
      BoardCalculatorInterface boardCalculator) {

    Objects.requireNonNull(cabinetRequest, "cabinetRequest is null");
    Objects.requireNonNull(resultBordList, "resultBordList is null");
    Objects.requireNonNull(componentList, "componentList is null");
    Objects.requireNonNull(boardCalculator, "boardCalculator is null");

    final int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    final int drawerSlideLength = drawerSlideLength(boardCalculator.internalDepth(cabinetRequest));
    final int singleFrontHeight = boardCalculator.totalDrawerFrontsHeight(cabinetRequest, veneerQuantity);
    final int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, veneerQuantity);
    final int internalWidth = boardCalculator.internalWidth(cabinetRequest);

    for (int i = 0; i < cabinetRequest.getDrawerQuantity(); i++) {
      addBoardsAndComponents(
          cabinetRequest,
          resultBordList,
          componentList,
          drawerSlideLength,
          singleFrontHeight,
          frontWidth,
          internalWidth,
          scrapedElementFacade
      );
    }
  }

  public void addBoardsAndComponents(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      List<ComponentDto> componentList,
      int drawerSlideLength,
      int frontHeight,
      int frontWidth,
      int internalWidth,
      ScrapedElementFacade scrapedElementFacade) {
    addFrontBoard(cabinetRequest, resultBordList, frontHeight, frontWidth, scrapedElementFacade);
    addBoards(cabinetRequest, resultBordList, drawerSlideLength, frontHeight, internalWidth, scrapedElementFacade);
    addComponent(componentList, drawerSlideLength, scrapedElementFacade);
  }

  public void addBoards(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      int drawerSlideLength,
      int frontHeight,
      int internalWidth,
      ScrapedElementFacade scrapedElementFacade) {

    resultBordList.add(getDrawerBase(cabinetRequest, drawerSlideLength, internalWidth));
    resultBordList.add(getDrawerBack(cabinetRequest, frontHeight, internalWidth));
  }

  private static BoardDto getDrawerBase(CabinetRequest cabinetRequest, int drawerSlideLength, int internalWidth) {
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
        .boardName(BASE_DRAWER_NAME.getKey())
        .build();
  }

  private BoardDto getDrawerBack(CabinetRequest cabinetRequest, int frontHeight, int internalWidth) {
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
        .boardName(BACK_DRAWER_NAME.getKey())
        .build();
  }

  public void addComponent(List<ComponentDto> componentList, int drawerSlideLength,
      ScrapedElementFacade scrapedElementFacade) {
    componentList.add(DrawerComponent.builder()
        .category(ComponentCategoryEnum.DRAWER.getKey())
        .model(DrawerModelEnum.ANTARO.name() + PIPE + drawerSlideLength + MM)
        .quantity(1)
        .build());
  }

  public int drawerSlideLength(int internalDepth) {
    final int adjustedDepth = internalDepth - INTERNAL_DEPTH_OFFSET;
    if (adjustedDepth < MIN_SLIDE_ADJUSTED_DEPTH) {
      log.error("Not enough space for drawer slide length: {}", adjustedDepth);
      throw new NoSpaceForDrawerException("Not enough space for drawer slide length: " + adjustedDepth);
    }
    return SLIDE_LENGTH_BY_ADJUSTED_DEPTH.ceilingEntry(adjustedDepth).getValue();
  }

  public int drawerBackHeight(int frontHeight) {
    final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET;
    if (adjustedHeight < MIN_BACK_ADJUSTED_HEIGHT) {
      log.error("Not enough space for drawer back height: {}", adjustedHeight);
      throw new NoSpaceForDrawerException("Not enough space for drawer back height: " + adjustedHeight);
    }
    return BACK_HEIGHT_BY_ADJUSTED_FRONT.ceilingEntry(adjustedHeight).getValue();
  }
}
