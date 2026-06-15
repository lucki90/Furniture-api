package pl.lucki.furniture_api.domain.board.calculationFormula;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;

/**
 * Calculation formula for Corner cabinet type — L-shaped (Type A).
 *
 * <p>Type A corner cabinets have L-shaped geometry with two arms:</p>
 * <ul>
 *   <li>Two widths: widthA (main wall) and widthB (side wall)</li>
 *   <li>Two side panels (one per arm, same depth)</li>
 *   <li>Two-part bottom wreath (L-shaped from 2 rectangular plates):
 *     <ul>
 *       <li>Part A: (widthA - T) × wreathDepth</li>
 *       <li>Part B: (widthB - depth) × wreathDepth</li>
 *     </ul>
 *   </li>
 *   <li>4 top wreath strips when covered with countertop (2 per arm × 80mm)</li>
 *   <li>Two-part shelves (2 rectangular plates per shelf, same proportions as wreaths)</li>
 *   <li>Two HDF back panels (one per arm)</li>
 *   <li>Corner structural panel (ścianka narożna) 100mm at inner corner</li>
 * </ul>
 *
 * <p>Mechanisms: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360.</p>
 *
 * <p>Note: For corner cabinets, 'width' in CabinetRequest refers to widthA.
 * WidthB is stored in CornerCabinetRequest.</p>
 *
 * <p><b>Konstrukcja wieńca/półki — [A2] opcja C (Iter.4/Iter.5b, wpięte):</b> Książka Wasiak v.2.3 str. 173 (sekcja 7)
 * opisuje wieniec i półkę narożnika jako <b>1 płytę L-shape z wycięciem CNC</b> (A × B z wcięciem A2×B2), alternatywnie
 * do 2 prostokątów. Geometria L-shape jest policzona w {@link #lShapeWreathLengthA}, {@link #lShapeWreathLengthB},
 * {@link #lShapeCutoutLengthA}, {@link #lShapeCutoutLengthB} oraz {@link #lShapeArea} i <b>jest już realnie wpięta</b>
 * przez pole {@code wreathConstructionType}
 * ({@link pl.lucki.furniture_api.api.cabinet.dto.request.CornerWreathConstructionTypeEnum}):
 * {@code SPLIT_RECTANGLES} (domyślna, kompatybilność wsteczna — 2 prostokąty) albo {@code L_SHAPE_CNC} (1 płyta z CNC).
 * Routing wybiera tryb w {@code WreathCalculator} i {@code ShelfCalculator}, wymiary wycięcia trafiają do BOM
 * ({@code BoardDto.lShapeCutoutLengthAMm/BMm}) i jako auto-uwaga „L-shape: wycięcie CNC w rogu" w eksporcie.
 * Pole jest wybierane w formularzu narożnika (FE) i przewleczone pełnym round-tripem FE↔BE.</p>
 */
@NoArgsConstructor
public class CornerCabinetTypeCalcFormula extends AbstractCabinetTypeCalcFormula {

    private static final int CORNER_PANEL_WIDTH_MM = 100;
    private static final int CORNER_FRONT_GAP_GAP_MM = 1;   // szczelina pomiędzy frontem a korpusem (książka str. 171)

    // ==================== TYPE FLAGS ====================
    private static final int CORNER_FRONT_TOLERANCE_MM = 2; // tolerancja na luz (książka str. 171)

    // ==================== SIDE DIMENSIONS ====================
    private static final int CORNER_FRONT_THICKNESS_MARGIN_MM = 1; // 1mm zapas konstrukcyjny w grubości frontu

    // ==================== WREATH DIMENSIONS ====================

    /**
     * Gets widthB from corner request, falls back to widthA if not available. widthB is Integer (nullable for Type B
     * blind corners), but this formula is only used for Type A (CabinetTypeEnum.CORNER) where widthB is always set.
     */
    private int getWidthB(CabinetRequest request) {
        CornerCabinetRequest cornerRequest = request.getCornerRequest();
        if (cornerRequest != null) {
            Integer widthB = cornerRequest.getWidthB();
            return widthB != null ? widthB : request.getWidth();
        }
        // Fallback to square corner if no corner request
        return request.getWidth();
    }

    @Override
    public boolean isCornerLShaped() {
        return true;
    }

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

    /**
     * For L-shaped corner: width of bottom wreath arm A = widthA - T. This is Part A of the two-piece L-shaped bottom
     * wreath.
     */
    @Override
    public int wreathWidthPartA(CabinetRequest request) {
        return request.getWidth() - request.getMaterialRequest().getBoxBoardThickness();
    }

    /**
     * For L-shaped corner: width of bottom wreath arm B = widthB - depth. This is Part B of the two-piece L-shaped
     * bottom wreath.
     */
    @Override
    public int wreathWidthPartB(CabinetRequest request) {
        return getWidthB(request) - request.getDepth();
    }

    /**
     * Combined wreath width (for backward compatibility). Not used directly in L-shaped calculations (WreathCalculator
     * branches to wreathWidthPartA/B for isCornerLShaped=true). Returns Part A width as representative value.
     */
    @Override
    public int wreathWidth(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        return wreathDepth(request) - shelfCutoutDepth();
    }

    // ==================== FRONT DIMENSIONS ====================

    /**
     * For L-shaped corner: shelf Part A width = wreathWidthPartA (no cutout for corner shelves).
     */
    @Override
    public int shelfWidthPartA(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    /**
     * For L-shaped corner: shelf Part B width = wreathWidthPartB (no cutout for corner shelves).
     */
    @Override
    public int shelfWidthPartB(CabinetRequest request) {
        return wreathWidthPartB(request);
    }

    /**
     * Combined shelf width (not used directly — ShelfCalculator branches for isCornerLShaped).
     */
    @Override
    public int shelfWidth(CabinetRequest request) {
        return wreathWidthPartA(request);
    }

    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        return frontHeight(request.getHeight(), request.getMaterialRequest().getBoxBoardThickness(),
                veneersNumber, request.isHanging(), request.isFrontExtended());
    }

    // ==================== CORNER L-SHAPE — DRZWI PER RAMIĘ (Iter.5a [A6] fix 2026-05-28) ====================
    //
    // Formuły z książki Wasiak v.2.3 str. 171-173 (sekcja 7):
    //   F1 = widthA - depth - 1 (szczelina front-korpus) - frontT - 1 (zapas konstrukcyjny w grubości) - 2 (tolerancja boczna)
    //      ≈ widthA - depth - frontT - 4
    //   F2 = widthB - depth - frontT - 4  (analogiczna formuła per ramię B)
    //
    // Książkowy przykład: widthA=878, widthB=730, depth=510, frontT=18 → F1=346, F2=198 ✅
    //
    // Aplikuje się TYLKO do FrontTypeEnum.CORNER_TWO_DOORS (nowa strategia w Iter.5a).
    // BIFOLD i BLIND (Type B) używają innych formuł — patrz odpowiednie strategie.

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
     * Legacy front width formula for L-shape corner (uses depth, not widthA).
     *
     * <p><b>UWAGA (Iteracja 5a [A6] naprawa 2026-05-28):</b> ta metoda zachowana
     * dla zgodności z interfejsem `FrontCalcInterface` (np. fallback gdy strategia używa `singleFrontWidth`), ale dla
     * L-shape Type A z TWO_DOORS użytkownik dostanie poprawne wyniki przez nową strategię
     * {@code CornerTwoDoorsFrontCalcStrategy} używającą {@link #cornerFrontWidthArmA(CabinetRequest, int)} i
     * {@link #cornerFrontWidthArmB(CabinetRequest, int)}.</p>
     *
     * <p>Strategie używające tej metody (BIFOLD): w `CornerBifoldFrontCalcStrategy` half-panel = singleFrontWidth/2
     * — semantyka inna (skrzydła harmonijki, nie szerokość ramienia), więc tę legacy formułę zostawiamy.</p>
     */
    @Override
    public int singleFrontWidth(CabinetRequest request, int veneersNumber) {
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return depth - thickness
                - (2 * spaceBetweenSideAndFront())
                - veneerAdjustment(veneersNumber);
    }

    /**
     * Legacy: zwraca {@link #singleFrontWidth(CabinetRequest, int)}. Dla L-shape Type A TWO_DOORS — patrz
     * {@link #cornerFrontWidthArmB(CabinetRequest, int)}.
     */
    @Override
    public int doubleFrontWidth(CabinetRequest request, int veneersNumber) {
        return singleFrontWidth(request, veneersNumber);
    }

    /**
     * Szerokość frontu drzwi narożnika dla ramienia A (książka Wasiak v.2.3 str. 171-173, sekcja 7).
     *
     * <p>Formuła: {@code F1 = widthA - depth - 1 - frontT - 1 - 2 - veneerAdjustment(veneer)}</p>
     *
     * <p>Domyślnie 0 dla nie-CORNER (override z interfejsu) — używana TYLKO przez
     * {@code CornerTwoDoorsFrontCalcStrategy}.</p>
     */
    @Override
    public int cornerFrontWidthArmA(CabinetRequest request, int veneersNumber) {
        int widthA = request.getWidth();
        int depth = request.getDepth();
        int frontT = request.getMaterialRequest().getFrontBoardThickness();
        return widthA - depth - CORNER_FRONT_GAP_GAP_MM
                - (frontT + CORNER_FRONT_THICKNESS_MARGIN_MM)
                - CORNER_FRONT_TOLERANCE_MM
                - veneerAdjustment(veneersNumber);
    }

    /**
     * Szerokość frontu drzwi narożnika dla ramienia B (książka Wasiak v.2.3 str. 173).
     *
     * <p>Formuła: {@code F2 = widthB - depth - 1 - frontT - 1 - 2 - veneerAdjustment(veneer)} — analogicznie do
     * {@link #cornerFrontWidthArmA(CabinetRequest, int)}.</p>
     */
    @Override
    public int cornerFrontWidthArmB(CabinetRequest request, int veneersNumber) {
        int widthB = getWidthB(request);
        int depth = request.getDepth();
        int frontT = request.getMaterialRequest().getFrontBoardThickness();
        return widthB - depth - CORNER_FRONT_GAP_GAP_MM
                - (frontT + CORNER_FRONT_THICKNESS_MARGIN_MM)
                - CORNER_FRONT_TOLERANCE_MM
                - veneerAdjustment(veneersNumber);
    }

    @Override
    public int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity) {
        int externalHeight = request.getHeight();
        int drawerQuantity = getDrawerQuantityOrThrow(request);

        return (externalHeight
                - (2 * spaceBetweenWreathAndFront())
                - ((drawerQuantity - 1) * horizontallySpaceBetweenTwoFronts())) / drawerQuantity
                - veneerAdjustment(veneerQuantity);
    }

    // ==================== HDF BACK PANEL DIMENSIONS ====================

    /**
     * Width of HDF back panel for arm A (wall A side).
     */
    @Override
    public int backWidthHDF(CabinetRequest request) {
        int widthA = request.getWidth();
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return widthA - depth - thickness + veneerThickness();
    }

    /**
     * Width of HDF back panel for arm B (wall B side). Used by BackPanelCalculator when isCornerLShaped()=true to add
     * the second HDF panel.
     */
    @Override
    public int backWidthHDFWallB(CabinetRequest request) {
        int widthB = getWidthB(request);
        int depth = request.getDepth();
        int thickness = request.getMaterialRequest().getBoxBoardThickness();

        return widthB - depth - thickness + veneerThickness();
    }

    // ==================== CORNER STRUCTURAL PANEL ====================

    /**
     * Width of the corner structural panel (ścianka narożna). Fixed at 100mm for all L-shaped corner cabinets.
     */
    @Override
    public int cornerPanelWidthMm() {
        return CORNER_PANEL_WIDTH_MM;
    }

    // ==================== L-SHAPE WREATH (CNC) — Iter.4 [A2 opcja C] ====================
    //
    // Formuły z książki Wasiak v.2.3 str. 173 (sekcja 7) dla wieńca/półki L-shape z wycięciem CNC.
    //
    // Pełna płyta:  A × B   (np. 842 × 712)
    // Wycięcie:     A2 × B2 (np. 350 × 202) w jednym rogu (wewnętrzny narożnik szafki L)
    //
    // gdzie:
    //   A  = widthA - 2T          (długość ramienia A; -T bok, -T plecy laminowane usztywniające ramię B)
    //   B  = widthB - T           (długość ramienia B; -T bok; plecy HDF przybijane od tyłu, nie odejmujemy)
    //   A2 = A - A1, A1 = depth - T   (wycięcie po stronie ramienia A)
    //   B2 = B - depth                (wycięcie po stronie ramienia B)

    /**
     * Długość ramienia A wieńca L-shape (= A z książki str. 172, sekcja 7).
     * <p>Formuła: {@code A = widthA - 2*T}</p>
     */
    public int lShapeWreathLengthA(CabinetRequest request) {
        int t = request.getMaterialRequest().getBoxBoardThickness();
        return request.getWidth() - 2 * t;
    }

    /**
     * Długość ramienia B wieńca L-shape (= B z książki str. 172).
     * <p>Formuła: {@code B = widthB - T}</p>
     */
    public int lShapeWreathLengthB(CabinetRequest request) {
        int t = request.getMaterialRequest().getBoxBoardThickness();
        int widthB = getWidthB(request);
        return widthB - t;
    }

    /**
     * Długość wycięcia CNC po stronie ramienia A (= A2 z książki).
     * <p>Formuła: {@code A2 = A - (depth - T)}</p>
     */
    public int lShapeCutoutLengthA(CabinetRequest request) {
        int t = request.getMaterialRequest().getBoxBoardThickness();
        int a = lShapeWreathLengthA(request);
        int a1 = request.getDepth() - t;
        return a - a1;
    }

    /**
     * Długość wycięcia CNC po stronie ramienia B (= B2 z książki).
     * <p>Formuła: {@code B2 = B - depth}</p>
     */
    public int lShapeCutoutLengthB(CabinetRequest request) {
        int b = lShapeWreathLengthB(request);
        return b - request.getDepth();
    }

    // ==================== UTILITY ====================

    /**
     * Calculates area of L-shaped wreath/bottom for pricing. Area = widthA × depth + (widthB - depth) × depth.
     */
    public int lShapeArea(CabinetRequest request) {
        int widthA = request.getWidth();
        int widthB = getWidthB(request);
        int depth = wreathDepth(request);

        return (widthA * depth) + ((widthB - depth) * depth);
    }
}
