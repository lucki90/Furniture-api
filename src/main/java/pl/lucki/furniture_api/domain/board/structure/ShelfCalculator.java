package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportModelEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.MaterialRequest;

/**
 * Calculator for cabinet shelves.
 * Creates shelf boards and shelf support components.
 */
@Component
public class ShelfCalculator implements StructurePartCalculator {

  private static final int SHELF_SUPPORTS_PER_SHELF = 4;

  @Override
  public void calculate(BoardCalculationContext context) {
    CabinetRequest cabinetRequest = context.cabinetRequest();
    int shelfQuantity = cabinetRequest.getShelfQuantity();

    if (shelfQuantity <= 0) {
      return;
    }

    addShelfSupports(context, shelfQuantity);
    addShelfBoards(context, shelfQuantity);
  }

  private void addShelfSupports(BoardCalculationContext context, int shelfQuantity) {
    context.addComponent(ShelfSupportComponent.builder()
        .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
        .model(ShelfSupportModelEnum.STANDARD.name())
        .quantity(shelfQuantity * SHELF_SUPPORTS_PER_SHELF)
        .build());
  }

  private void addShelfBoards(BoardCalculationContext context, int shelfQuantity) {
    CabinetRequest cabinetRequest = context.cabinetRequest();
    CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
    MaterialRequest m = cabinetRequest.getMaterialRequest();

    int shelfWidth = calculator.shelfWidth(cabinetRequest);
    int shelfDepth = calculator.shelfDepth(cabinetRequest);

    for (int i = 0; i < shelfQuantity; i++) {
      context.addBoard(BoardDto.builder()
          .quantity(1)
          .veneerY(1)
          .veneerX(0)
          .sideY(shelfWidth)
          .sideX(shelfDepth)
          .boardThickness(m.getBoxBoardThickness())
          .color(m.getBoxColor())
          .veneerColor(m.getBoxVeneerColor())
          .material(m.getBoxMaterial().name())
          .boardName(SHELF_NAME.name())
          .build());
    }
  }
}
