package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;

/**
 * Strategy for calculating drawer front boards. Supports both equal-height drawers and custom-height drawers defined in
 * DrawerFrontDetails.
 */
public class DrawerXFrontsStrategy implements FrontCalcInterface {

    /**
     * Default external (visible) height of the narrow top front for MIXED_LOW_TOP layout.
     * Per book "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 40, 43, 166: 141mm.
     */
    public static final int MIXED_LOW_TOP_DEFAULT_LOW_HEIGHT_MM = 141;

    private static boolean isFrontHeightsDefined(CabinetRequest cabinetRequest) {
        return cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().getDrawerFrontDetails() != null
                && !cabinetRequest.getDrawerRequest().getDrawerFrontDetails().isEmpty();
    }

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        List<Integer> frontHeights = resolveFrontHeights(context);
        return addFrontBoards(context, frontHeights);
    }

    protected List<Integer> resolveFrontHeights(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();

        // Validate DrawerRequest is present for drawer calculations
        if (cabinetRequest.getDrawerRequest() == null) {
            throw new BoardServiceException("ex.validation.failed",
                    "DrawerRequest is required for drawer front calculation");
        }

        // CUSTOM (drawerFrontDetails populated by user) — highest priority for backward compatibility
        if (isFrontHeightsDefined(cabinetRequest)) {
            validateDefinedDrawerHeights(cabinetRequest);
            return cabinetRequest.getDrawerRequest().getDrawerFrontDetails().stream()
                    .map(detail -> detail.getHeight())
                    .toList();
        }

        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        int drawerQuantity = cabinetRequest.getDrawerRequest().getDrawerQuantity();

        // MIXED_LOW_TOP — 1 narrow (141mm) + N tall (equal-height)
        if (cabinetRequest.getDrawerLayoutType() == DrawerLayoutTypeEnum.MIXED_LOW_TOP) {
            return boardCalculator.drawerMixedLowTopFrontHeights(
                    cabinetRequest, veneerQuantity, MIXED_LOW_TOP_DEFAULT_LOW_HEIGHT_MM);
        }

        // EQUAL (default) — all drawers equal-height
        final int singleFrontHeight = boardCalculator.drawerXEqualsFrontHeight(cabinetRequest, veneerQuantity);
        return IntStream.range(0, drawerQuantity)
                .map(i -> singleFrontHeight)
                .boxed()
                .toList();
    }

    protected List<BoardDto> addFrontBoards(BoardCalculationContext context, List<Integer> frontHeights) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();

        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        final int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, veneerQuantity);
        Optional<PriceEntryDto> frontPrice = getFrontPrice(cabinetRequest, context.priceCatalogFacade());

        return frontHeights.stream()
                .map(frontHeight -> addFrontToList(
                        BoardNameEnum.FRONT_DRAWER_NAME,
                        cabinetRequest,
                        context.resultBoardList(),
                        frontHeight,
                        frontWidth,
                        frontPrice.orElse(null)))
                .toList();
    }

    private void validateDefinedDrawerHeights(CabinetRequest cabinetRequest) {
        int drawerQuantity = cabinetRequest.getDrawerRequest().getDrawerQuantity();
        int definedFronts = cabinetRequest.getDrawerRequest().getDrawerFrontDetails().size();

        if (drawerQuantity != definedFronts) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    String.format(
                            "Drawer front details count must match drawer quantity (quantity=%d, details=%d)",
                            drawerQuantity,
                            definedFronts));
        }
    }

    /**
     * Retrieves front price from the catalog.
     *
     * @param cabinetRequest     the cabinet configuration
     * @param priceCatalogFacade the price catalog facade
     * @return optional price entry, empty if material request is invalid or price not found
     */
    private Optional<PriceEntryDto> getFrontPrice(CabinetRequest cabinetRequest,
            PriceCatalogFacade priceCatalogFacade) {
        MaterialRequest materialRequest = cabinetRequest.getMaterialRequest();
        if (materialRequest == null) {
            throw new BoardServiceException("ex.validation.failed",
                    "MaterialRequest is required for drawer front calculation");
        }
        if (materialRequest.getFrontMaterial() == null) {
            throw new BoardServiceException("ex.validation.failed",
                    "Front material is required for drawer front calculation");
        }

        return priceCatalogFacade.getPrice(
                new BoardPriceKey(
                        materialRequest.getFrontMaterial(),
                        materialRequest.getFrontBoardThickness(),
                        materialRequest.getFrontColor(),
                        cabinetRequest.isVarnishedFront()));
    }
}
