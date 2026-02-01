package pl.lucki.furniture_api.domain.board.context;

import java.util.List;
import java.util.Objects;
import lombok.Builder;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Context object that encapsulates all parameters needed for board calculations.
 * This replaces the 5-parameter method signatures in FrontCalcInterface and DrawerCalcInterface.
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * BoardCalculationContext context = BoardCalculationContext.builder()
 *     .cabinetRequest(cabinetRequest)
 *     .resultBoardList(boards)
 *     .componentList(components)
 *     .priceCatalogFacade(priceFacade)
 *     .boardCalculator(calculator)
 *     .build();
 * }</pre>
 */
@Builder
public record BoardCalculationContext(
    CabinetRequest cabinetRequest,
    List<BoardDto> resultBoardList,
    List<ComponentDto> componentList,
    PriceCatalogFacade priceCatalogFacade,
    CabinetTypeCalcFormulaInterface boardCalculator
) {

  public BoardCalculationContext {
    Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
    Objects.requireNonNull(resultBoardList, "resultBoardList cannot be null");
    Objects.requireNonNull(componentList, "componentList cannot be null");
    Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
    Objects.requireNonNull(boardCalculator, "boardCalculator cannot be null");
  }

  /**
   * Convenience method to add a board to the result list.
   *
   * @param board the board to add
   */
  public void addBoard(BoardDto board) {
    board.validateDimensions();
    resultBoardList.add(board);
  }

  /**
   * Convenience method to add all boards to the result list.
   *
   * @param boards the boards to add
   */
  public void addAllBoards(List<BoardDto> boards) {
    boards.forEach(this::addBoard);
  }

  /**
   * Convenience method to add a component to the component list.
   *
   * @param component the component to add
   */
  public void addComponent(ComponentDto component) {
    componentList.add(component);
  }
}
