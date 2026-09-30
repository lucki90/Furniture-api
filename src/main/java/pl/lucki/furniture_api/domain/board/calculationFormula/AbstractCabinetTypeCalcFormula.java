package pl.lucki.furniture_api.domain.board.calculationFormula;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

/**
 * Base class for cabinet type calculation formulas. Contains shared logic for Standard and Internal cabinet types.
 *
 * <p>All dimension constants are read from {@link UserDimensionSettings}, which is injected by
 * the calculation pipeline. Default values (via {@link UserDimensionSettings#defaults()}) ensure backward compatibility
 * for tests that instantiate formulas directly with no-arg constructor.</p>
 */
public abstract class AbstractCabinetTypeCalcFormula implements CabinetTypeCalcFormulaInterface {

    /**
     * Konfigurowalne wymiary techniczne szafek.
     */
    private UserDimensionSettings settings = UserDimensionSettings.defaults();

    /**
     * Ustawia wymiary techniczne używane przez formułę.
     */
    public void setSettings(UserDimensionSettings settings) {
        this.settings = settings != null ? settings : UserDimensionSettings.defaults();
    }

    // ==================== INTERNAL DIMENSIONS ====================

    @Override
    public int internalWidth(CabinetRequest request) {
        int externalWidth = request.getWidth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();
        return externalWidth - (2 * thickness);
    }

    @Override
    public int internalHeight(CabinetRequest request) {
        int externalHeight = request.getHeight();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();
        return externalHeight - (2 * thickness);
    }

    @Override
    public int internalDepth(CabinetRequest request) {
        int baseDepth = calculateBaseInternalDepth(request);
        return adjustDepthForBack(request, baseDepth);
    }

    /**
     * Calculates base internal depth before back panel adjustment. Override in subclasses if calculation differs.
     */
    protected int calculateBaseInternalDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        return externalDepth - frontThickness - frontShift();
    }

    /**
     * Adjusts depth for a back panel (HDF groove or standard).
     */
    protected int adjustDepthForBack(CabinetRequest request, int depth) {
        if (!request.isNeedBacks()) {
            return depth;
        }
        if (request.isBackInGroove() || request.isHangingOnRail()) {
            return depth - hdfGrooveDistance();
        }
        return depth - hdfThickness();
    }

    // ==================== SIDE DIMENSIONS ====================

    @Override
    public int sideHeight(CabinetRequest request) {
        return request.getHeight() - (veneerThickness() * 2);
    }

    // ==================== WREATH DIMENSIONS ====================

    @Override
    public int wreathWidth(CabinetRequest request) {
        return internalWidth(request);
    }

    // ==================== SHELF DIMENSIONS ====================

    @Override
    public int shelfWidth(CabinetRequest request) {
        return wreathWidth(request) - shelfCutoutWidth();
    }

    // ==================== HDF BACK DIMENSIONS ====================

    @Override
    public int backWidthHDF(CabinetRequest request) {
        if (request.isBackInGroove() || request.isHangingOnRail()) {
            return wreathWidth(request) + settings.hdfGroove17();
        }
        return request.getWidth() - hdfBorderDistance();
    }

    @Override
    public int backHeightHDF(CabinetRequest request) {
        return request.getHeight() - hdfBorderDistance();
    }

    // ==================== HELPER METHODS ====================

    /**
     * Oblicza korektę okleiny dla podanej liczby krawędzi.
     */
    protected int veneerAdjustment(int veneersNumber) {
        return veneerThickness() * veneersNumber;
    }

    /**
     * Szczelina bok–front.
     */
    protected int spaceBetweenSideAndFront() {
        return settings.getSpaceBetweenSideAndFrontMm();
    }

    /**
     * Szczelina pionowa między dwoma frontami (drzwiami).
     */
    protected int verticallySpaceBetweenTwoFronts() {
        return settings.getVerticallySpaceBetweenTwoFrontsMm();
    }

    /**
     * Szczelina pionowa wieniec–front.
     */
    protected int spaceBetweenWreathAndFront() {
        return settings.getSpaceBetweenWreathAndFrontMm();
    }

    /**
     * Szczelina pozioma między frontami szuflad. Public — wymagane przez
     * {@link CabinetTypeCalcFormulaInterface#horizontallySpaceBetweenTwoFronts()}.
     */
    @Override
    public int horizontallySpaceBetweenTwoFronts() {
        return settings.getHorizontallySpaceBetweenTwoFrontsMm();
    }

    /**
     * Wcięcie półki od tyłu.
     */
    protected int shelfCutoutDepth() {
        return settings.getShelfCutoutDepthMm();
    }

    /**
     * Wcięcie półki od boku.
     */
    protected int shelfCutoutWidth() {
        return settings.getShelfCutoutWidthMm();
    }

    /**
     * Wysunięcie frontu poza ramę.
     */
    protected int frontShift() {
        return settings.getFrontShiftMm();
    }

    /**
     * Grubość jednej okleiny.
     */
    protected int veneerThickness() {
        return settings.getVeneerMm();
    }

    /**
     * Grubość płyty HDF.
     */
    @Override
    public int hdfThickness() {
        return settings.getHdfThicknessMm();
    }

    /**
     * Grubość płyt szuflad Blum Antaro / Tandembox.
     */
    @Override
    public int antaroTandemboxDrawerThickness() {
        return settings.getAntaroTandemboxDrawerThicknessMm();
    }

    /**
     * Grubość płyt szuflad Sevroll Ball Slide.
     */
    @Override
    public int ballSlideSevrollDrawerThickness() {
        return settings.getBallSlideSevrollDrawerThicknessMm();
    }

    /**
     * Odległość nutu od tylnej krawędzi.
     */
    protected int hdfGrooveDistance() {
        return settings.getHdfGrooveDistanceMm();
    }

    /**
     * Odległość HDF od krawędzi korpusu.
     */
    protected int hdfBorderDistance() {
        return settings.getHdfBorderDistanceMm();
    }

    /**
     * Naddatek wysokości dla górnych szafek (EXTENDED_FRONT).
     */
    protected int extendedFront() {
        return settings.getExtendedFrontMm();
    }

    /**
     * Gets drawer quantity from DrawerRequest with null check.
     *
     * @param request the cabinet request
     * @return the drawer quantity
     * @throws BoardServiceException if DrawerRequest is null
     */
    protected int getDrawerQuantityOrThrow(CabinetRequest request) {
        DrawerRequest drawerRequest = request.getDrawerRequest();
        if (drawerRequest == null) {
            throw new BoardServiceException(
                    "ex.drawer.request.required",
                    "DrawerRequest is required for drawer calculations, cabinetType: "
                            + request.getCabinetType());
        }
        return drawerRequest.getDrawerQuantity();
    }
}
