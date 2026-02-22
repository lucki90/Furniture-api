package pl.lucki.furniture_api.domain.board.context;

import java.util.List;
import java.util.Objects;
import lombok.Builder;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Context object that encapsulates all parameters needed for board calculations. This replaces the 5-parameter method
 * signatures in FrontCalcInterface and DrawerCalcInterface.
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
        CabinetTypeCalcFormulaInterface boardCalculator,
        DrawerCalcFactory drawerCalcFactory,
        ComponentCatalogService componentCatalogService
) {

    public BoardCalculationContext {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(resultBoardList, "resultBoardList cannot be null");
        Objects.requireNonNull(componentList, "componentList cannot be null");
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
        Objects.requireNonNull(boardCalculator, "boardCalculator cannot be null");
        Objects.requireNonNull(componentCatalogService, "componentCatalogService cannot be null");
        // drawerCalcFactory może być null dla frontów które nie są szufladami
    }

    /**
     * Gets translation key for a component variant from the catalog.
     *
     * @param componentCode the component category code
     * @param modelCode     the model code
     * @return the translation key or null if not found
     */
    public String getComponentTranslationKey(String componentCode, String modelCode) {
        return componentCatalogService.getVariant(componentCode, modelCode)
                .map(ComponentCatalogService.ComponentVariantDto::translationKey)
                .orElse(null);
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
