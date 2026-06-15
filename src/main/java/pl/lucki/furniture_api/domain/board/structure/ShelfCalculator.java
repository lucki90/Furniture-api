package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_L_SHAPE;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerWreathConstructionTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;

/**
 * Calculator for cabinet shelves. Creates shelf boards and shelf support components.
 *
 * <p>For L-shaped corner cabinets (isCornerLShaped=true): creates 2 boards per shelf
 * (Part A + Part B), using shelfWidthPartA() and shelfWidthPartB().</p>
 *
 * <p>For all other cabinets: creates 1 board per shelf using shelfWidth().</p>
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

    @SuppressWarnings("java:S2184") // shelf qty * supports per shelf never exceeds int range
    private void addShelfSupports(BoardCalculationContext context, int shelfQuantity) {
        context.addComponent(ShelfSupportComponent.builder()
                .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                .model(SHELF_SUPPORT_MODEL_STANDARD)
                .quantity(shelfQuantity * SHELF_SUPPORTS_PER_SHELF)
                .translationKey(getTranslationKey(SHELF_SUPPORT_MODEL_STANDARD))
                .build());
    }

    private void addShelfBoards(BoardCalculationContext context, int shelfQuantity) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();

        if (calculator.isCornerLShaped()) {
            addCornerLShapedShelfBoards(context, shelfQuantity, calculator);
        } else {
            addStandardShelfBoards(context, shelfQuantity, calculator);
        }
    }

    /**
     * Adds standard shelf boards: 1 board per shelf.
     */
    private void addStandardShelfBoards(BoardCalculationContext context, int shelfQuantity,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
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

    /**
     * Adds L-shaped corner shelf boards. Routing według {@code wreathConstructionType}:
     * <ul>
     *   <li>SPLIT_RECTANGLES (default) — 2 prostokątne płyty per półka (Part A + Part B)</li>
     *   <li>L_SHAPE_CNC (Iter.4 [A2 opcja C]) — 1 płyta L-shape z wycięciem CNC per półka (książka str. 173)</li>
     * </ul>
     */
    private void addCornerLShapedShelfBoards(BoardCalculationContext context, int shelfQuantity,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CornerWreathConstructionTypeEnum mode = resolveWreathConstructionType(cabinetRequest);

        if (mode == CornerWreathConstructionTypeEnum.L_SHAPE_CNC) {
            addLShapeCncShelfBoards(context, shelfQuantity, calculator);
        } else {
            addSplitShelfBoards(context, shelfQuantity, calculator);
        }
    }

    private CornerWreathConstructionTypeEnum resolveWreathConstructionType(CabinetRequest cabinetRequest) {
        CornerCabinetRequest corner = cabinetRequest.getCornerRequest();
        if (corner == null || corner.getWreathConstructionType() == null) {
            return CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES;
        }
        return corner.getWreathConstructionType();
    }

    /**
     * SPLIT_RECTANGLES — 2 prostokątne płyty per półka (Part A + Part B).
     */
    private void addSplitShelfBoards(BoardCalculationContext context, int shelfQuantity,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        int shelfDepth = calculator.shelfDepth(cabinetRequest);
        int shelfWidthA = calculator.shelfWidthPartA(cabinetRequest);
        int shelfWidthB = calculator.shelfWidthPartB(cabinetRequest);

        for (int i = 0; i < shelfQuantity; i++) {
            context.addBoard(BoardDto.builder()
                    .quantity(1).veneerY(1).veneerX(0)
                    .sideY(shelfWidthA).sideX(shelfDepth)
                    .boardThickness(m.getBoxBoardThickness())
                    .color(m.getBoxColor()).veneerColor(m.getBoxVeneerColor())
                    .material(m.getBoxMaterial())
                    .boardName(SHELF_NAME.name())
                    .build());
            context.addBoard(BoardDto.builder()
                    .quantity(1).veneerY(1).veneerX(0)
                    .sideY(shelfWidthB).sideX(shelfDepth)
                    .boardThickness(m.getBoxBoardThickness())
                    .color(m.getBoxColor()).veneerColor(m.getBoxVeneerColor())
                    .material(m.getBoxMaterial())
                    .boardName(SHELF_NAME.name())
                    .build());
        }
    }

    /**
     * Iter.4 [A2 opcja C]: L_SHAPE_CNC — 1 płyta L-shape per półka z wycięciem CNC. Książka str. 173.
     */
    private void addLShapeCncShelfBoards(BoardCalculationContext context, int shelfQuantity,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        int sideX = calculator.lShapeWreathLengthA(cabinetRequest);
        int sideY = calculator.lShapeWreathLengthB(cabinetRequest);
        Integer cutoutA = calculator.lShapeCutoutLengthA(cabinetRequest);
        Integer cutoutB = calculator.lShapeCutoutLengthB(cabinetRequest);

        for (int i = 0; i < shelfQuantity; i++) {
            context.addBoard(BoardDto.builder()
                    .quantity(1).veneerY(1).veneerX(0)
                    .sideX(sideX).sideY(sideY)
                    .lShapeCutoutLengthAMm(cutoutA > 0 ? cutoutA : null)
                    .lShapeCutoutLengthBMm(cutoutB > 0 ? cutoutB : null)
                    .boardThickness(m.getBoxBoardThickness())
                    .color(m.getBoxColor()).veneerColor(m.getBoxVeneerColor())
                    .material(m.getBoxMaterial())
                    .boardName(SHELF_L_SHAPE.name())
                    .build());
        }
    }

    private String getTranslationKey(String modelCode) {
        return componentCatalogService.getVariant(ComponentCategoryEnum.SHELF_SUPPORT.name(), modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
    }
}
