package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;

/**
 * Calculator for cabinet shelves. Creates shelf boards and shelf support components.
 */
@Component
@RequiredArgsConstructor
public class ShelfCalculator implements StructurePartCalculator {

    private static final int SHELF_SUPPORTS_PER_SHELF = 4;
    private static final String SHELF_SUPPORT_MODEL_STANDARD = "STANDARD";

    private final ComponentCatalogService componentCatalogService;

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
                .model(SHELF_SUPPORT_MODEL_STANDARD)
                .quantity(shelfQuantity * SHELF_SUPPORTS_PER_SHELF)
                .translationKey(getTranslationKey(SHELF_SUPPORT_MODEL_STANDARD))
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
                    .material(m.getBoxMaterial())
                    .boardName(SHELF_NAME.name())
                    .build());
        }
    }

    private String getTranslationKey(String modelCode) {
        return componentCatalogService.getVariant(ComponentCategoryEnum.SHELF_SUPPORT.name(), modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }

}
