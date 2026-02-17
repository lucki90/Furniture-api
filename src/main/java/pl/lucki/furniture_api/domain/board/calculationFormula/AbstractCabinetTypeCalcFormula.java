package pl.lucki.furniture_api.domain.board.calculationFormula;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.FRONT_SHIFT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_BORDER_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_17;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_GROOVE_DISTANCE;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_DEPTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SHELF_CUTOUT_WIDTH;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_SIDE_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VERTICALLY_SPACE_BETWEEN_TWO_FRONTS;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.SPACE_BETWEEN_WREATH_AND_FRONT;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Base class for cabinet type calculation formulas. Contains shared logic for Standard and Internal cabinet types.
 */
public abstract class AbstractCabinetTypeCalcFormula implements CabinetTypeCalcFormulaInterface {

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
    return externalDepth - frontThickness - FRONT_SHIFT.getDistance();
  }

  /**
   * Adjusts depth for a back panel (HDF groove or standard).
   */
  protected int adjustDepthForBack(CabinetRequest request, int depth) {
    if (!request.isNeedBacks()) {
      return depth;
    }
    if (request.isBackInGroove() || request.isHangingOnRail()) {
      return depth - HDF_GROOVE_DISTANCE.getDistance();
    }
    return depth - HDF_THICKNESS.getDistance();
  }

  // ==================== SIDE DIMENSIONS ====================

  @Override
  public int sideHeight(CabinetRequest request) {
    return request.getHeight() - (VENEER.getDistance() * 2);
  }

  @Override
  public abstract int sideDepth(CabinetRequest request);

  // ==================== WREATH DIMENSIONS ====================

  @Override
  public int wreathWidth(CabinetRequest request) {
    int externalWidth = request.getWidth();
    int thickness = request.getMaterialRequest().getBoxBoardThickness();
    return externalWidth - (2 * thickness);
  }

  @Override
  public abstract int wreathDepth(CabinetRequest request);

  // ==================== SHELF DIMENSIONS ====================

  @Override
  public int shelfWidth(CabinetRequest request) {
    return wreathWidth(request) - SHELF_CUTOUT_WIDTH.getDistance();
  }

  @Override
  public abstract int shelfDepth(CabinetRequest request);

  // ==================== FRONT DIMENSIONS ====================

  @Override
  public abstract int frontHeight(CabinetRequest request, int veneersNumber);

  @Override
  public abstract int singleFrontWidth(CabinetRequest request, int veneersNumber);

  @Override
  public abstract int doubleFrontWidth(CabinetRequest request, int veneersNumber);

  // ==================== DRAWER DIMENSIONS ====================

  @Override
  public abstract int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity);

  // ==================== HDF BACK DIMENSIONS ====================

  @Override
  public int backWidthHDF(CabinetRequest request) {
    if (request.isBackInGroove() || request.isHangingOnRail()) {
      return wreathWidth(request) + HDF_GROOVE_17.getDistance();
    }
    return request.getWidth() - HDF_BORDER_DISTANCE.getDistance();
  }

  @Override
  public int backHeightHDF(CabinetRequest request) {
    return request.getHeight() - HDF_BORDER_DISTANCE.getDistance();
  }

  // ==================== HELPER METHODS ====================

  /**
   * Calculates veneer adjustment for dimensions.
   */
  protected int veneerAdjustment(int veneersNumber) {
    return VENEER.getDistance() * veneersNumber;
  }

  /**
   * Gets spacing between side and front.
   */
  protected int spaceBetweenSideAndFront() {
    return SPACE_BETWEEN_SIDE_AND_FRONT.getDistance();
  }

  /**
   * Gets spacing between two fronts.
   */
  protected int verticallySpaceBetweenTwoFronts() {
    return VERTICALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();
  }

  /**
   * Gets spacing between wreath and front.
   */
  protected int spaceBetweenWreathAndFront() {
    return SPACE_BETWEEN_WREATH_AND_FRONT.getDistance();
  }

  /**
   * Gets spacing between two drawers.
   */
  protected int horizontallySpaceBetweenTwoFronts() {
    return HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();
  }

  /**
   * Gets shelf cutout depth.
   */
  protected int shelfCutoutDepth() {
    return SHELF_CUTOUT_DEPTH.getDistance();
  }

  /**
   * Gets front shift distance.
   */
  protected int frontShift() {
    return FRONT_SHIFT.getDistance();
  }

  /**
   * Gets single veneer thickness.
   */
  protected int veneerThickness() {
    return VENEER.getDistance();
  }

  /**
   * Gets HDF thickness.
   */
  protected int hdfThickness() {
    return HDF_THICKNESS.getDistance();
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
      throw new BoardServiceException("DrawerRequest is required for drawer calculations");
    }
    return drawerRequest.getDrawerQuantity();
  }
}
