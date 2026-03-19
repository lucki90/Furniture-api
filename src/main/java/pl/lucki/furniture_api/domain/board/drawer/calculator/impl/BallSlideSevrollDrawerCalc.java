package pl.lucki.furniture_api.domain.board.drawer.calculator.impl;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BACK_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BASE_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_SUPPORTER_DRAWER_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_DRAWER_NAME;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.exception.DrawerCalculationException;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;

/**
 * Calculator for Ball Slide Sevroll drawer system.
 *
 * <p>This is a traditional drawer system with wooden sides, back, and base boards.
 * The Sevroll system uses ball-bearing slides mounted on cabinet sides.</p>
 *
 * <p>Drawer box composition:</p>
 * <ul>
 *   <li>2x side boards (configurable thickness via {@link pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings})</li>
 *   <li>1x back board (same thickness)</li>
 *   <li>1x base board (HDF or chipboard depending on configuration)</li>
 * </ul>
 *
 * <p>Uses drawer system configuration from database via {@link DomainConfigService}.</p>
 */
public class BallSlideSevrollDrawerCalc extends AbstractDrawerCalc {

    private static final String DRAWER_SYSTEM_CODE = "SEVROLL_BALL";

    /**
     * Offset subtracted from internal depth to calculate final drawer depth
     */
    private static final int DEPTH_OFFSET_MM = 10;

    /**
     * Width offset for drawer clearance (12.8mm × 2 sides = 25.6mm, rounded to 26mm)
     */
    private static final int DRAWER_WIDTH_OFFSET_MM = 26;

    /**
     * Height reduction from front to back board
     */
    private static final int BACK_HEIGHT_OFFSET_MM = 30;

    /**
     * Minimum allowed back height after offset
     */
    private static final int MIN_BACK_HEIGHT_MM = 50;

    /**
     * Offset for HDF base positioning
     */
    private static final int HDF_BASE_OFFSET_MM = 5;

    /**
     * Creates a new Sevroll ball slide drawer calculator using configuration from database.
     *
     * @param domainConfigService service providing drawer system configuration
     */
    public BallSlideSevrollDrawerCalc(DomainConfigService domainConfigService) {
        super(
                DrawerModelEnum.SEVROLL_BALL,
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

        int internalDepth = boardCalculator.internalDepth(cabinetRequest);
        int internalWidth = boardCalculator.internalWidth(cabinetRequest);

        final int drawerSlideLength = drawerSlideLength(internalDepth);
        final int finalDrawerDepth = Math.max(internalDepth - DEPTH_OFFSET_MM, drawerSlideLength);
        final int finalDrawerWidth = internalWidth - DRAWER_WIDTH_OFFSET_MM;

        processDrawerFronts(context, drawerSlideLength, (front, frontHeight) -> {
            final int finalDrawerHeight = drawerBackHeight(frontHeight);
            addBoards(cabinetRequest, context, boardCalculator, finalDrawerDepth, finalDrawerWidth, finalDrawerHeight);
        });
    }

    private void addBoards(CabinetRequest cabinetRequest,
            BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int finalDrawerDepth,
            int finalDrawerWidth,
            int finalDrawerHeight) {

        context.addBoard(getDrawerBase(cabinetRequest, boardCalculator, finalDrawerWidth, finalDrawerDepth));
        context.addBoard(getDrawerBack(cabinetRequest, boardCalculator, finalDrawerWidth, finalDrawerHeight));
        context.addBoard(
                getDrawerFrontSupporterBoard(cabinetRequest, boardCalculator, finalDrawerWidth, finalDrawerHeight));
        context.addBoard(getDrawerSides(cabinetRequest, boardCalculator, finalDrawerHeight, finalDrawerDepth));
    }

    private BoardDto getDrawerBack(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int finalDrawerWidth,
            int finalDrawerHeight) {
        boolean isHdfBase = cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().isDrawerBaseHdf();

        int backHeight = isHdfBase
                ? finalDrawerHeight - HDF_BASE_OFFSET_MM
                : finalDrawerHeight - boardCalculator.ballSlideSevrollDrawerThickness();

        return BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(0)
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .sideX(finalDrawerWidth - (2 * cabinetRequest.getMaterialRequest().getBoxBoardThickness()))
                .sideY(backHeight)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(BACK_DRAWER_NAME.name())
                .build();
    }

    private BoardDto getDrawerFrontSupporterBoard(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int finalDrawerWidth,
            int finalDrawerHeight) {
        boolean isHdfBase = cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().isDrawerBaseHdf();

        int backHeight = isHdfBase
                ? finalDrawerHeight - HDF_BASE_OFFSET_MM
                : finalDrawerHeight - boardCalculator.ballSlideSevrollDrawerThickness();

        return BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(0)
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .sideX(finalDrawerWidth - (2 * cabinetRequest.getMaterialRequest().getBoxBoardThickness()))
                .sideY(backHeight)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(FRONT_SUPPORTER_DRAWER_NAME.name())
                .build();
    }

    private BoardDto getDrawerBase(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int finalDrawerWidth,
            int finalDrawerDepth) {
        boolean isHdfBase = cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().isDrawerBaseHdf();

        int baseWidth = isHdfBase
                ? finalDrawerWidth - (2 * HDF_BASE_OFFSET_MM)
                : finalDrawerWidth - (2 * cabinetRequest.getMaterialRequest().getBoxBoardThickness());
        int baseDepth = isHdfBase
                ? finalDrawerDepth - HDF_BASE_OFFSET_MM
                : finalDrawerDepth;

        return BoardDto.builder()
                .quantity(1)
                .veneerX(0)
                .veneerY(0)
                .boardThickness(isHdfBase
                        ? boardCalculator.hdfThickness()
                        : cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .sideX(baseWidth)
                .sideY(baseDepth)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(null)
                .material(isHdfBase
                        ? MaterialCode.BOARD_HDF
                        : cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(BASE_DRAWER_NAME.name())
                .build();
    }

    private BoardDto getDrawerSides(CabinetRequest cabinetRequest,
            CabinetTypeCalcFormulaInterface boardCalculator,
            int finalDrawerHeight,
            int finalDrawerDepth) {
        boolean isHdfBase = cabinetRequest.getDrawerRequest() != null
                && cabinetRequest.getDrawerRequest().isDrawerBaseHdf();

        int sideHeight = isHdfBase
                ? finalDrawerHeight - boardCalculator.hdfThickness()
                : finalDrawerHeight;

        return BoardDto.builder()
                .quantity(2)
                .veneerX(2)
                .veneerY(1)
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .sideX(finalDrawerDepth)
                .sideY(sideHeight)
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial())
                .boardName(SIDE_DRAWER_NAME.name())
                .build();
    }

    /**
     * Calculates boards for a single Sevroll Ball Slide drawer with a known front height.
     * Used by {@code OvenTrayCalculator} for the oven low drawer (szuflada niska).
     *
     * <p>Adds: BASE_DRAWER_NAME (dno), BACK_DRAWER_NAME (tył),
     * FRONT_SUPPORTER_DRAWER_NAME (podpora frontu), SIDE_DRAWER_NAME (boki ×2) —
     * the four board types of the Sevroll system. The decorative front and slide
     * component are handled externally.</p>
     *
     * @param context     the board calculation context
     * @param frontHeight the drawer front height in mm
     */
    @Override
    protected void doCalcBoardsForFrontHeight(BoardCalculationContext context, int frontHeight) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface boardCalculator = context.boardCalculator();

        int internalDepth = boardCalculator.internalDepth(cabinetRequest);
        int internalWidth = boardCalculator.internalWidth(cabinetRequest);

        final int drawerSlideLength = drawerSlideLength(internalDepth);
        final int finalDrawerDepth = Math.max(internalDepth - DEPTH_OFFSET_MM, drawerSlideLength);
        final int finalDrawerWidth = internalWidth - DRAWER_WIDTH_OFFSET_MM;
        final int finalDrawerHeight = drawerBackHeight(frontHeight);

        addBoards(cabinetRequest, context, boardCalculator, finalDrawerDepth, finalDrawerWidth, finalDrawerHeight);
    }

    /**
     * Calculates the back height based on front height.
     *
     * @param frontHeight the front height in mm
     * @return the back height in mm
     * @throws DrawerCalculationException if calculated height is below minimum
     */
    public int drawerBackHeight(int frontHeight) {
        final int adjustedHeight = frontHeight - BACK_HEIGHT_OFFSET_MM;
        validateBackHeight(adjustedHeight, MIN_BACK_HEIGHT_MM);
        return adjustedHeight;
    }
}
