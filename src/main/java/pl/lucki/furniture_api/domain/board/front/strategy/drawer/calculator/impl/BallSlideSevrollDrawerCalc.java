package pl.lucki.furniture_api.domain.board.front.strategy.drawer.calculator.impl;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.STANDARD_BOARD_THICKNESS;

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
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

@Slf4j
public class BallSlideSevrollDrawerCalc implements DrawerCalcInterface {

  // Formatting
  private static final String PIPE = " | ";
  private static final String MM = " mm";

  private static final int INTERNAL_DEPTH_OFFSET = 3;
  private static final int MM_10_OFFSET = 10;
  private static final int MIN_SLIDE_ADJUSTED_DEPTH = 250;
  private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_BY_ADJUSTED_DEPTH;
  private static final int DRAWER_WIDTH_OFFSET = 26;
  /// the offset is 12.8 * 2 =25.4 rounded to 26
  private static final int BACK_HEIGHT_OFFSET = 30;
  private static final int MIN_BACK_ADJUSTED_HEIGHT = 50;
  private static final int HDF_DRAWER_BASE_OFFSET = 5;

  static {
    TreeMap<Integer, Integer> slide = new TreeMap<>();
    slide.put(300, 250);
    slide.put(350, 300);
    slide.put(400, 350);
    slide.put(450, 400);
    slide.put(500, 450);
    slide.put(550, 500);
    slide.put(600, 550);
    slide.put(650, 600);
    slide.put(Integer.MAX_VALUE, 650);
    SLIDE_LENGTH_BY_ADJUSTED_DEPTH = Collections.unmodifiableNavigableMap(slide);
  }

  @Override
  public void calc(CabinetRequest cabinetRequest, List<BoardDto> resultBordList, List<ComponentDto> componentList,
      ScrapedElementFacade scrapedElementFacade, BoardCalculatorInterface boardCalculator) {
    Objects.requireNonNull(cabinetRequest, "cabinetRequest is null");
    Objects.requireNonNull(resultBordList, "resultBordList is null");
    Objects.requireNonNull(componentList, "componentList is null");
    Objects.requireNonNull(boardCalculator, "boardCalculator is null");

    final int frontVeneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
    final int frontHeight = boardCalculator.totalDrawerFrontsHeight(cabinetRequest, frontVeneerQuantity);
    final int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, frontVeneerQuantity);

    final int internalDepth =
        cabinetRequest.getDepth() - cabinetRequest.getMaterialRequest().getFrontBoardThickness() - (
            cabinetRequest.isNeedBacks() ? 3 : 0);
    final int internalWidth =
        cabinetRequest.getWidth() - 2 * cabinetRequest.getMaterialRequest().getBoxBoardThickness();

    final int drawerSlideLength = drawerSlideLength(internalDepth);
    final int finalDrawerDepth = Math.max(internalDepth - MM_10_OFFSET, drawerSlideLength);
    final int finalDrawerWidth = internalWidth - DRAWER_WIDTH_OFFSET;
    final int finalDrawerHeight = drawerBackHeight(frontHeight);

    for (int i = 0; i < cabinetRequest.getDrawerQuantity(); i++) {
      addBoardsAndComponents(
          cabinetRequest,
          resultBordList,
          componentList,
          drawerSlideLength,
          frontHeight,
          frontWidth,
          scrapedElementFacade,
          finalDrawerDepth,
          finalDrawerWidth,
          finalDrawerHeight
      );
    }

  }

  public void addBoardsAndComponents(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      List<ComponentDto> componentList,
      int drawerSlideLength,
      int frontHeight,
      int frontWidth,
      ScrapedElementFacade scrapedElementFacade,
      int finalDrawerDepth,
      int finalDrawerWidth,
      int finalDrawerHeight) {
    addFrontBoard(cabinetRequest, resultBordList, frontHeight, frontWidth, scrapedElementFacade);
    addBoards(cabinetRequest, resultBordList, finalDrawerDepth, finalDrawerWidth, finalDrawerHeight);
    addComponent(componentList, drawerSlideLength);
  }

  public void addBoards(CabinetRequest cabinetRequest,
      List<BoardDto> resultBordList,
      int finalDrawerDepth,
      int finalDrawerWidth,
      int finalDrawerHeight) {

    resultBordList.add(getDrawerBase(cabinetRequest, finalDrawerWidth, finalDrawerDepth));
    resultBordList.add(getDrawerBack(cabinetRequest, finalDrawerWidth, finalDrawerHeight));
    resultBordList.add(getDrawerSides(cabinetRequest, finalDrawerHeight, finalDrawerDepth));
  }

  private BoardDto getDrawerBack(CabinetRequest cabinetRequest, int finalDrawerWidth, int finalDrawerHeight) {
    return BoardDto.builder()
        .quantity(1)
        .veneerX(1)
        .veneerY(0)
        .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
        .sideX(finalDrawerWidth - (2 * STANDARD_BOARD_THICKNESS.getDistance()))
        .sideY(finalDrawerHeight)
        .color(cabinetRequest.getMaterialRequest().getBoxColor())
        .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
        .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
        .boardName(BACK_DRAWER_NAME.getKey())
        .build();
  }

  private static BoardDto getDrawerBase(CabinetRequest cabinetRequest, int finalDrawerWidth, int finalDrawerDepth) {
    int baseWidth = cabinetRequest.isDrawerBaseHdf() ?
        finalDrawerWidth - (2 * HDF_DRAWER_BASE_OFFSET) :
        finalDrawerWidth - (2 * cabinetRequest.getMaterialRequest().getBoxBoardThickness());
    int baseDepth = cabinetRequest.isDrawerBaseHdf() ?
        finalDrawerDepth - HDF_DRAWER_BASE_OFFSET :
        finalDrawerDepth - cabinetRequest.getMaterialRequest().getBoxBoardThickness();

    return BoardDto.builder()
        .quantity(1)
        .veneerX(0)
        .veneerY(0)
        .boardThickness(cabinetRequest.isDrawerBaseHdf() ? StandardDimensionsEnum.HDF_THICKNESS.getDistance() : cabinetRequest.getMaterialRequest().getBoxBoardThickness())
        .sideX(baseWidth)
        .sideY(baseDepth)
        .color(cabinetRequest.getMaterialRequest().getBoxColor())
        .veneerColor(null)
        .material(
            cabinetRequest.isDrawerBaseHdf() ? MaterialTypeEnum.HDF.name() : cabinetRequest.getMaterialRequest().getBoxMaterial().name())
        .boardName(BASE_DRAWER_NAME.getKey())
        .build();
  }

  private BoardDto getDrawerSides(CabinetRequest cabinetRequest, int finalDrawerHeight, int finalDrawerDepth) {
    return BoardDto.builder()
        .quantity(2)
        .veneerX(2)
        .veneerY(1)
        .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
        .sideX(finalDrawerDepth)
        .sideY(finalDrawerHeight)
        .color(cabinetRequest.getMaterialRequest().getBoxColor())
        .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
        .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
        .boardName(SIDE_DRAWER_NAME.getKey())
        .build();
  }


  public int drawerBackHeight(int frontHeight) {
    final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET;
    if (adjustedHeight < MIN_BACK_ADJUSTED_HEIGHT) {
      log.error("Not enough space for drawer back height: {}", adjustedHeight);
      throw new NoSpaceForDrawerException("Not enough space for drawer back height: " + adjustedHeight);
    }
    return adjustedHeight;
  }

  public int drawerSlideLength(int internalDepth) {
    final int adjustedDepth = internalDepth - INTERNAL_DEPTH_OFFSET;
    if (adjustedDepth < MIN_SLIDE_ADJUSTED_DEPTH) {
      log.error("Not enough space for drawer slide length: {}", adjustedDepth);
      throw new NoSpaceForDrawerException("Not enough space for drawer slide length: " + adjustedDepth);
    }
    return SLIDE_LENGTH_BY_ADJUSTED_DEPTH.ceilingEntry(adjustedDepth).getValue();
  }

  public void addComponent(List<ComponentDto> componentList, int drawerSlideLength) {
    componentList.add(DrawerComponent.builder()
        .category(ComponentCategoryEnum.DRAWER.getKey())
        .model(DrawerModelEnum.SEVROLL_BALL.name() + PIPE + drawerSlideLength + MM)
        .quantity(1)
        .build());
  }

}

