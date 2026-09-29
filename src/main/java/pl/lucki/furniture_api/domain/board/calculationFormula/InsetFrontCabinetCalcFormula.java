package pl.lucki.furniture_api.domain.board.calculationFormula;

import java.util.ArrayList;
import java.util.List;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Geometria standardowego korpusu z frontem wpuszczanym pomiędzy boki i wieńce.
 */
@NoArgsConstructor
public class InsetFrontCabinetCalcFormula extends AbstractCabinetTypeCalcFormula {

    @Override
    public int sideDepth(CabinetRequest request) {
        int boardDepth = boardBaseDepth(request);
        if (request.isNeedBacks() && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    @Override
    public int wreathDepth(CabinetRequest request) {
        int boardDepth = boardBaseDepth(request);
        if (request.isNeedBacks()) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - hdfGrooveDistance();
            }
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    private int boardBaseDepth(CabinetRequest request) {
        return request.getDepth() - veneerThickness();
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        return requirePositive(
                "shelfDepth",
                wreathDepth(request) - shelfCutoutDepth() - frontThickness - frontShift());
    }

    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        return frontHeight(request.getHeight(), boardThickness, veneersNumber,
                request.isHanging(), request.isFrontExtended());
    }

    @Override
    public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
            boolean isFrontExtended) {
        return requirePositive(
                "frontHeight",
                externalHeight
                        - (2 * boardThickness)
                        - (2 * spaceBetweenWreathAndFront())
                        - veneerAdjustment(veneerQuantity));
    }

    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        return requirePositive(
                "singleFrontWidth",
                request.getWidth()
                        - (2 * boardThickness)
                        - (2 * spaceBetweenSideAndFront())
                        - veneerAdjustment(veneersNumber));
    }

    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        return doubleFrontWidths(request, veneersNumber).get(0);
    }

    @Override
    public List<Integer> doubleFrontWidths(CabinetRequest request, int veneersNumber) {
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        int finishedTotal = request.getWidth()
                - (2 * boardThickness)
                - (2 * spaceBetweenSideAndFront())
                - verticallySpaceBetweenTwoFronts();
        return splitAndAdjust(finishedTotal, 2, veneersNumber, "doubleFrontWidth");
    }

    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        return drawerEqualFrontHeights(request, veneerQuantity).get(0);
    }

    @Override
    public List<Integer> drawerEqualFrontHeights(CabinetRequest request, int veneerQuantity) {
        int drawerQuantity = getDrawerQuantityOrThrow(request);
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        int finishedTotal = request.getHeight()
                - (2 * boardThickness)
                - (2 * spaceBetweenWreathAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts());
        return splitAndAdjust(finishedTotal, drawerQuantity, veneerQuantity, "drawerFrontHeight");
    }

    @Override
    public List<Integer> drawerMixedLowTopFrontHeights(CabinetRequest request, int veneerQuantity,
            int lowExternalHeightMm) {
        int drawerQuantity = getDrawerQuantityOrThrow(request);
        if (drawerQuantity < 2) {
            throw new BoardServiceException(
                    "ex.drawer.mixed.qty.min",
                    "MIXED_LOW_TOP drawer layout requires at least 2 drawers (current: " + drawerQuantity + ")");
        }
        requirePositive("lowDrawerFrontHeight", lowExternalHeightMm);

        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        int finishedTotal = request.getHeight()
                - (2 * boardThickness)
                - (2 * spaceBetweenWreathAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts());
        int highFrontsTotal = finishedTotal - lowExternalHeightMm;
        List<Integer> highFronts = splitAndAdjust(
                highFrontsTotal,
                drawerQuantity - 1,
                veneerQuantity,
                "highDrawerFrontHeight");

        List<Integer> result = new ArrayList<>(drawerQuantity);
        result.add(requirePositive(
                "lowDrawerFrontHeight",
                lowExternalHeightMm - veneerAdjustment(veneerQuantity)));
        result.addAll(highFronts);
        return result;
    }

    private List<Integer> splitAndAdjust(int finishedTotal, int quantity, int veneerQuantity, String dimensionName) {
        if (quantity <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    dimensionName + " quantity must be positive, was: " + quantity);
        }
        requirePositive(dimensionName + "Total", finishedTotal);

        int baseFinishedSize = finishedTotal / quantity;
        int remainder = finishedTotal % quantity;
        int veneerCorrection = veneerAdjustment(veneerQuantity);
        List<Integer> result = new ArrayList<>(quantity);
        for (int index = 0; index < quantity; index++) {
            int finishedSize = baseFinishedSize + (index < remainder ? 1 : 0);
            result.add(requirePositive(dimensionName, finishedSize - veneerCorrection));
        }
        return result;
    }

    private int requirePositive(String dimensionName, int value) {
        if (value <= 0) {
            throw new BoardServiceException(
                    "ex.cabinet.front.dimension.not.positive",
                    dimensionName + " must be positive after gaps and veneer correction, was: " + value);
        }
        return value;
    }
}
