package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.ArrayList;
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

/**
 * Strategy for calculating drawer front boards. Supports both equal-height drawers and custom-height drawers defined in
 * DrawerFrontDetails.
 */
public class DrawerXFrontsStrategy implements FrontCalcInterface {

    private static boolean isFrontHeightsDefined(CabinetRequest cabinetRequest) {
        return cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().getDrawerFrontDetails() != null
                && !cabinetRequest.getDrawerRequest().getDrawerFrontDetails().isEmpty();
    }

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();

        // Validate DrawerRequest is present for drawer calculations
        if (cabinetRequest.getDrawerRequest() == null) {
            throw new BoardServiceException("ex.validation.failed",
                    "DrawerRequest is required for drawer front calculation");
        }

        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;
        final int frontWidth = boardCalculator.singleFrontWidth(cabinetRequest, veneerQuantity);

        Optional<PriceEntryDto> frontPrice = getFrontPrice(cabinetRequest, context.priceCatalogFacade());

        if (isFrontHeightsDefined(cabinetRequest)) {
            return addDefinedHeightsDrawers(cabinetRequest, context.resultBoardList(), frontWidth, frontPrice);
        }

        return addEqualsHeightDrawers(cabinetRequest, context.resultBoardList(), veneerQuantity, frontWidth, frontPrice,
                boardCalculator);
    }

    private List<BoardDto> addDefinedHeightsDrawers(CabinetRequest cabinetRequest, List<BoardDto> resultBoardList,
            int frontWidth, Optional<PriceEntryDto> frontPrice) {
        List<BoardDto> fronts = new ArrayList<>();
        validateDefinedDrawerHeights(cabinetRequest);

        cabinetRequest.getDrawerRequest().getDrawerFrontDetails()
                .forEach(height -> fronts.add(
                        addFrontToList(
                                BoardNameEnum.FRONT_DRAWER_NAME,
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

        int drawerQuantity = cabinetRequest.getDrawerRequest().getDrawerQuantity();
        return IntStream.range(0, drawerQuantity)
                .mapToObj(i -> addFrontToList(
                        BoardNameEnum.FRONT_DRAWER_NAME,
                        cabinetRequest,
                        resultBoardList,
                        singleFrontHeight,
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
