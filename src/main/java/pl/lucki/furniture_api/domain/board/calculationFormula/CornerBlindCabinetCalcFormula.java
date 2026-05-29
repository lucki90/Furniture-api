package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;

/**
 * Calculation formula for Blind Corner cabinet (Type B) — rectangular shape.
 *
 * <p>Type B corner cabinets are rectangular (not L-shaped), used with blind mechanisms:</p>
 * <ul>
 *   <li>BLIND_CORNER — custom blind corner with 0–2 shelves</li>
 *   <li>MAGIC_CORNER — pull-out shelves (Blum/Hettich), 0 shelves</li>
 *   <li>LE_MANS — kidney-shaped pull-out, 0 shelves</li>
 * </ul>
 *
 * <p>Board composition (per technical spec):</p>
 * <ul>
 *   <li>2 sides: height × sideDepth</li>
 *   <li>1 bottom wreath: (widthA - 2×T) × wreathDepth</li>
 *   <li>2 top strips 100mm × wreathDepth (when covered with countertop)</li>
 *   <li>0–2 shelves (only for BLIND_CORNER)</li>
 *   <li>1 HDF back panel</li>
 *   <li>1 active front (front uchylny): frontUchylnyWidthMm × frontHeight</li>
 *   <li>1 blind panel (front ślepy): remaining width × frontHeight</li>
 * </ul>
 *
 * <p>Fixed depth: 510mm (set by preparer, not configurable by user).</p>
 */
@NoArgsConstructor
public class CornerBlindCabinetCalcFormula extends AbstractCabinetTypeCalcFormula {

    // ==================== TYPE FLAGS ====================

    @Override
    public boolean isCornerBlind() {
        return true;
    }

    // ==================== TOP STRIP WIDTH ====================

    /**
     * Top wreath strip width for blind corner: 100mm (wider than standard 80mm). Provides structural support and
     * matches the technical spec ("paski 100mm").
     */
    @Override
    public int topStripWidthMm() {
        return 100;
    }

    // ==================== SIDE DIMENSIONS ====================

    @Override
    public int sideDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - frontShift() - veneerThickness();

        if (needBacks && !(request.isHangingOnRail() || request.isBackInGroove())) {
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    // ==================== WREATH DIMENSIONS ====================

    @Override
    public int wreathDepth(CabinetRequest request) {
        int externalDepth = request.getDepth();
        int frontThickness = request.getMaterialRequest().getFrontBoardThickness();
        boolean needBacks = request.isNeedBacks();

        int boardDepth = externalDepth - frontThickness - frontShift() - veneerThickness();

        if (needBacks) {
            if (request.isBackInGroove() || request.isHangingOnRail()) {
                return boardDepth - hdfGrooveDistance();
            }
            return boardDepth - hdfThickness();
        }
        return boardDepth;
    }

    // ==================== SHELF DIMENSIONS ====================

    @Override
    public int shelfDepth(CabinetRequest request) {
        return wreathDepth(request) - shelfCutoutDepth();
    }

    // ==================== FRONT DIMENSIONS ====================

    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        return frontHeight(request.getHeight(), request.getMaterialRequest().getBoxBoardThickness(),
                veneersNumber, request.isHanging(), request.isFrontExtended());
    }

    @Override
    public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
            boolean isFrontExtended) {
        int frontHeight = externalHeight
                - (2 * spaceBetweenWreathAndFront())
                - veneerAdjustment(veneerQuantity);

        if (isHanging && isFrontExtended) {
            frontHeight += extendedFront();
        }
        return frontHeight;
    }

    /**
     * Width of the active front (front uchylny) board. Uses frontUchylnyWidthMm from cornerRequest (user-specified
     * opening width), minus side gaps and veneer adjustment.
     *
     * <p>Falls back to standard single-door formula if frontUchylnyWidthMm is not set.</p>
     */
    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest != null && cornerRequest.getFrontUchylnyWidthMm() != null
                && cornerRequest.getFrontUchylnyWidthMm() > 0) {
            return cornerRequest.getFrontUchylnyWidthMm()
                    - (2 * spaceBetweenSideAndFront())
                    - veneerAdjustment(veneersNumber);
        }
        // Fallback: standard formula
        return request.getWidth()
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    /**
     * Width of the blind panel (front ślepy) board. Blind panel fills remaining space: (widthA - frontUchylnyWidthMm)
     * minus gaps minus veneer.
     *
     * <p>Formula: (widthA - frontUchylnyWidthMm) - 2×SBSF - VSBF - veneerAdjustment</p>
     *
     * <p><b>Total width</b> — gdy włączony split FS1+FS2 (Iteracja 2 [B1]), zwracana wartość jest sumą obu części
     * i należy ją podzielić na {@link #blindPanelVisibleWidth(CabinetRequest, int)} (FS1, materiał frontu)
     * + {@link #blindPanelHiddenWidth(CabinetRequest, int)} (FS2, materiał korpusu).</p>
     */
    @Override
    public int blindPanelWidth(CabinetRequest request, int veneerCount) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        int frontUchylnyWidthMm = (cornerRequest != null && cornerRequest.getFrontUchylnyWidthMm() != null)
                ? cornerRequest.getFrontUchylnyWidthMm()
                : request.getWidth() / 2;

        int remainingWidth = request.getWidth() - frontUchylnyWidthMm;
        return remainingWidth
                - (2 * spaceBetweenSideAndFront())
                - verticallySpaceBetweenTwoFronts()
                - veneerAdjustment(veneerCount);
    }

    /**
     * FS1 — szerokość widocznej części frontu ślepego (materiał frontu).
     * Książka str. 169: typowo 150mm (z czego widoczne 50mm jako "blenda").
     *
     * <p>Gdy {@code blindPanelVisibleWidthMm} nie ustawione — zwraca cały {@link #blindPanelWidth},
     * co oznacza brak splitu (wsteczna kompatybilność).</p>
     */
    public int blindPanelVisibleWidth(CabinetRequest request, int veneerCount) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        Integer fs1 = cornerRequest != null ? cornerRequest.getBlindPanelVisibleWidthMm() : null;
        if (fs1 == null || fs1 <= 0) {
            // Brak splitu — cały panel z materiału frontu
            return blindPanelWidth(request, veneerCount);
        }
        return fs1 - veneerAdjustment(veneerCount);
    }

    /**
     * FS2 — szerokość ukrytej części frontu ślepego (materiał korpusu, schowana za sąsiednią szafką).
     * Książka str. 169: FS - FS1 = pozostała część panelu po odjęciu widocznego FS1.
     *
     * <p>Gdy {@code blindPanelVisibleWidthMm} nie ustawione — zwraca 0 (brak FS2, cały panel jest FS1).</p>
     */
    public int blindPanelHiddenWidth(CabinetRequest request, int veneerCount) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        Integer fs1 = cornerRequest != null ? cornerRequest.getBlindPanelVisibleWidthMm() : null;
        if (fs1 == null || fs1 <= 0) {
            return 0;
        }
        int totalBlindWidth = blindPanelWidth(request, veneerCount);
        int fs2 = totalBlindWidth - fs1;
        return Math.max(0, fs2);
    }

    /**
     * doubleFrontWidth is not directly used for blind corner cabinets. Returns same as singleFrontWidth for symmetry.
     */
    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        return singleFrontWidth(request, veneersNumber);
    }

    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        // Blind corner cabinets do not have drawers
        return frontHeight(request, veneerQuantity);
    }
}
