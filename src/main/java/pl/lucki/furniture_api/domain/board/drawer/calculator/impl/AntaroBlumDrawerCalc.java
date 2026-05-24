package pl.lucki.furniture_api.domain.board.drawer.calculator.impl;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.AntaroHeightTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Calculator for Antaro Blum / Tandembox drawer system. This system uses thin boards (16mm by default, configurable via
 * {@link pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings}) and specific component sizing.
 *
 * <p>Uses drawer system configuration from database via {@link DomainConfigService}.</p>
 */
public class AntaroBlumDrawerCalc extends AbstractDrawerCalc {

    private static final String DRAWER_SYSTEM_CODE = "ANTARO";

    private static final int BASE_X_OFFSET = 75;
    private static final int BASE_Y_OFFSET = 24;

    private static final int BACK_X_OFFSET = 87;
    private static final int BACK_HEIGHT_OFFSET = 10;
    private static final int MIN_BACK_ADJUSTED_HEIGHT = 69;

    /**
     * Mapa: max adjustedFrontHeight → backHeight. Pozostawiona dla zachowania publicznego API metody
     * {@link #drawerBackHeight(int)} — nowe wyliczenie typu wysokości używa {@link AntaroHeightTypeEnum}.
     */
    private static final NavigableMap<Integer, Integer> BACK_HEIGHT_BY_ADJUSTED_FRONT;

    static {
        TreeMap<Integer, Integer> back = new TreeMap<>();
        back.put(84, 69);  // N
        back.put(116, 84); // M
        back.put(135, 116);// K
        back.put(167, 167);// C
        back.put(Integer.MAX_VALUE, 199); // D
        BACK_HEIGHT_BY_ADJUSTED_FRONT = Collections.unmodifiableNavigableMap(back);
    }

    /**
     * Creates a new Antaro Blum drawer calculator using configuration from database.
     *
     * @param domainConfigService service providing drawer system configuration
     */
    public AntaroBlumDrawerCalc(DomainConfigService domainConfigService) {
        super(
                DrawerModelEnum.ANTARO_TANDEMBOX,
                domainConfigService.getSlideLengthMap(DRAWER_SYSTEM_CODE),
                domainConfigService.getDrawerSystem(DRAWER_SYSTEM_CODE)
                        .map(DomainConfigService.DrawerSystemDto::minSlideAdjustedDepth)
                        .orElseThrow(() -> new IllegalStateException("Drawer system not found: " + DRAWER_SYSTEM_CODE))
        );
    }

    @Override
    protected void doCalc(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();
        PriceCatalogFacade priceCatalogFacade = context.priceCatalogFacade();

        final int drawerSlideLength = drawerSlideLength(boardCalculator.internalDepth(cabinetRequest));
        final int internalWidth = boardCalculator.internalWidth(cabinetRequest);

        // Get price once before processing fronts (optimization)
        Optional<PriceEntryDto> drawerBoardPrice = getDrawerBoardPrice(cabinetRequest, boardCalculator,
                priceCatalogFacade);

        processDrawerFronts(context, drawerSlideLength,
                (front, frontHeight) -> addBoards(cabinetRequest, context, boardCalculator, drawerSlideLength,
                        frontHeight, internalWidth, drawerBoardPrice));
    }

    private void addBoards(CabinetRequest cabinetRequest,
            BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int drawerSlideLength,
            int frontHeight,
            int internalWidth,
            Optional<PriceEntryDto> drawerBoardPrice) {

        context.addBoard(getDrawerBase(cabinetRequest, boardCalculator, drawerSlideLength, internalWidth,
                drawerBoardPrice));
        context.addBoard(getDrawerBack(cabinetRequest, boardCalculator, frontHeight, internalWidth, drawerBoardPrice));
    }

    private BoardDto getDrawerBase(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int drawerSlideLength,
            int internalWidth,
            Optional<PriceEntryDto> drawerBoardPrice) {
        return BoardDto.builder()
                .quantity(1)
                .veneerX(0)
                .veneerY(0)
                .boardThickness(boardCalculator.antaroTandemboxDrawerThickness())
                .sideX(internalWidth - BASE_X_OFFSET)
                .sideY(drawerSlideLength - BASE_Y_OFFSET)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(null)
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(BASE_DRAWER_NAME.name())
                .priceEntry(drawerBoardPrice.orElse(null))
                .build();
    }

    private BoardDto getDrawerBack(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int frontHeight,
            int internalWidth,
            Optional<PriceEntryDto> drawerBoardPrice) {
        return BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(0)
                .boardThickness(boardCalculator.antaroTandemboxDrawerThickness())
                .sideX(internalWidth - BACK_X_OFFSET)
                .sideY(drawerBackHeight(frontHeight))
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(BACK_DRAWER_NAME.name())
                .priceEntry(drawerBoardPrice.orElse(null))
                .build();
    }

    /**
     * Calculates the back height based on front height.
     *
     * @param frontHeight the front height in mm
     * @return the back height in mm
     */
    public int drawerBackHeight(int frontHeight) {
        final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET;
        validateBackHeight(adjustedHeight, MIN_BACK_ADJUSTED_HEIGHT);
        return getCeilingValue(BACK_HEIGHT_BY_ADJUSTED_FRONT, adjustedHeight,
                "No back height available for adjusted height");
    }

    /**
     * Wskazuje typ wysokości prowadnicy Blum Antaro (N/M/K/C/D) na podstawie wysokości frontu szuflady.
     * Używane przy doborze konkretnego komponentu (np. {@code ANTARO_TANDEMBOX_N_300_mm}).
     *
     * @param frontHeight wysokość frontu szuflady (mm)
     * @return typ wysokości prowadnicy
     */
    public AntaroHeightTypeEnum drawerHeightType(int frontHeight) {
        final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET;
        validateBackHeight(adjustedHeight, MIN_BACK_ADJUSTED_HEIGHT);
        return AntaroHeightTypeEnum.forAdjustedFrontHeight(adjustedHeight);
    }

    /**
     * Zwraca token wysokości prowadnicy (N/M/K/C/D) używany w nazwie komponentu — patrz
     * {@link AbstractDrawerCalc#getComponentVariant(int)}.
     */
    @Override
    protected String getComponentVariant(int frontHeight) {
        return drawerHeightType(frontHeight).name();
    }

    /**
     * Calculates boards for a single Antaro/Tandembox drawer with a known front height. Used by
     * {@code OvenTrayCalculator} for the oven low drawer (szuflada niska).
     *
     * <p>Adds: BASE_DRAWER_NAME (dno) and BACK_DRAWER_NAME (tył) — the two internal boards
     * of the Antaro system. The decorative front and slide component are handled externally.</p>
     *
     * @param context     the board calculation context
     * @param frontHeight the drawer front height in mm
     */
    @Override
    protected void doCalcBoardsForFrontHeight(BoardCalculationContext context, int frontHeight) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();
        PriceCatalogFacade priceCatalogFacade = context.priceCatalogFacade();

        final int drawerSlideLength = drawerSlideLength(boardCalculator.internalDepth(cabinetRequest));
        final int internalWidth = boardCalculator.internalWidth(cabinetRequest);

        Optional<PriceEntryDto> drawerBoardPrice = getDrawerBoardPrice(cabinetRequest, boardCalculator,
                priceCatalogFacade);
        addBoards(cabinetRequest, context, boardCalculator, drawerSlideLength, frontHeight, internalWidth,
                drawerBoardPrice);
    }

    private Optional<PriceEntryDto> getDrawerBoardPrice(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            PriceCatalogFacade priceCatalogFacade) {
        return priceCatalogFacade.getPrice(
                new BoardPriceKey(cabinetRequest.getMaterialRequest().getBoxMaterial(),
                        boardCalculator.antaroTandemboxDrawerThickness(),
                        cabinetRequest.getMaterialRequest().getBoxColor(),
                        false));
    }
}
