package pl.lucki.furniture_api.domain.board.calculationFormula;

import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

public interface CabinetTypeCalcFormulaInterface {

    //wewnętrzne wymiary
    int internalWidth(CabinetRequest request);

    int internalHeight(CabinetRequest request);

    int internalDepth(CabinetRequest request);

    /**
     * Clear width available for an inset front. By default this is the carcass internal width. Profiles with a
     * non-standard front opening may override it without changing the remaining carcass calculations.
     */
    default int insetFrontOpeningWidth(CabinetRequest request) {
        return internalWidth(request);
    }

    /**
     * Clear height available for an inset front. By default this is the carcass internal height. Special profiles
     * (for example an oven lower section or a drainer without a bottom wreath) override this value.
     */
    default int insetFrontOpeningHeight(CabinetRequest request) {
        return internalHeight(request);
    }

    //bok szafki
    int sideHeight(CabinetRequest request);

    int sideDepth(CabinetRequest request);

    /**
     * Number of Y-direction edges (top/bottom) of the side panel that get veneer. Standard: 2 (both top and bottom
     * edges). BottomOnFloor: 1 (only top — bottom edge hidden under bottom wreath).
     */
    default int sideVeneerY() {
        return 2;
    }

    //wieniec
    int wreathWidth(CabinetRequest request);

    int wreathDepth(CabinetRequest request);

    /**
     * Width of the bottom wreath board. Standard: wreathWidth() = W - 2×T (fits between sides). BottomOnFloor: W -
     * 2×VENEER (full external width minus veneer on both short ends).
     */
    default int bottomWreathWidth(CabinetRequest request) {
        return wreathWidth(request);
    }

    /**
     * Number of X-direction edges (depth ends) of the bottom wreath that get veneer. Standard: 0 (hidden by side
     * panels). BottomOnFloor: 2 (both depth ends visible — sides rest on top, not alongside).
     */
    default int bottomWreathVeneerX() {
        return 0;
    }

    //polka
    int shelfWidth(CabinetRequest request);

    int shelfDepth(CabinetRequest request);

    // 1 front
    int frontHeight(CabinetRequest request, int veneersNumber);

    int frontHeight(int externalHeight, int boardThickness, int veneerQuantity, boolean isHanging,
            boolean isFrontExtended);

    int singleFrontWidth(CabinetRequest request, int veneersNumber);

    // 2 fronty
    int doubleFrontWidth(CabinetRequest request, int veneersNumber);

    /**
     * Szerokości dwóch frontów. Domyślnie zachowuje legacy dwa równe skrzydła; formuła wpuszczana rozdziela resztę
     * dzielenia tak, aby nie zgubić 1 mm.
     */
    default List<Integer> doubleFrontWidths(CabinetRequest request, int veneersNumber) {
        int width = doubleFrontWidth(request, veneersNumber);
        return List.of(width, width);
    }

    // szuflada
    int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity);

    /**
     * Wysokości równych frontów szuflad. Domyślna implementacja zachowuje dotychczasową geometrię profili nakładanych.
     */
    default List<Integer> drawerEqualFrontHeights(CabinetRequest request, int veneerQuantity) {
        int quantity = request.getDrawerRequest().getDrawerQuantity();
        int height = drawerXEqualsFrontHeight(request, veneerQuantity);
        return java.util.Collections.nCopies(quantity, height);
    }

    /** Converts nominal CUSTOM front heights to plate sizes using the formula's effective gaps and veneer. */
    default List<Integer> drawerCustomFrontHeights(CabinetRequest request, int veneerQuantity) {
        throw new UnsupportedOperationException("CUSTOM drawer layout not supported by formula: " + getClass().getSimpleName());
    }

    /**
     * Front heights for the MIXED_LOW_TOP drawer layout: 1 narrow front on top (default 141mm, per book Wasiak v.2.3
     * str. 40/43) + remaining drawers equal-height filling the rest of the cabinet space.
     *
     * <p>Returns plate dimensions (already reduced by veneer thickness on both top and bottom edges, similar to
     * {@link #drawerXEqualsFrontHeight}). Throws when drawer quantity is less than 2.</p>
     *
     * @param request             the cabinet request (must contain drawer quantity)
     * @param veneerQuantity      veneer edges per front (0 for varnished, 2 for veneered)
     * @param lowExternalHeightMm external (visible) height of the narrow top front (typically 141mm)
     * @return list of plate heights, one entry per drawer, [low, high, high, ...]
     */
    default List<Integer> drawerMixedLowTopFrontHeights(CabinetRequest request, int veneerQuantity,
            int lowExternalHeightMm) {
        throw new UnsupportedOperationException(
                "MIXED_LOW_TOP drawer layout not supported by formula: " + this.getClass().getSimpleName());
    }

    int backWidthHDF(CabinetRequest request);

    int backHeightHDF(CabinetRequest request);

    /**
     * Grubość płyty HDF tylnej ścianki. Odczytywana z {@code UserDimensionSettings} (domyślnie 3mm). Implementowana
     * przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int hdfThickness();

    /**
     * Grubość płyt szuflad systemu Blum Antaro / Tandembox (domyślnie 16mm). Stała właściwość systemu — nie
     * modyfikowana przez użytkownika. Implementowana przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int antaroTandemboxDrawerThickness();

    /**
     * Grubość płyt szuflad systemu Sevroll Ball Slide (domyślnie 18mm, zakres 16–22mm). Konfigurowalna per użytkownik.
     * Implementowana przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int ballSlideSevrollDrawerThickness();

    /**
     * Szczelina pozioma między frontami szuflad. Implementowana przez {@code AbstractCabinetTypeCalcFormula} z
     * {@code UserDimensionSettings}.
     */
    int horizontallySpaceBetweenTwoFronts();

    /**
     * Whether this cabinet type includes side panels. Standard: true. Dishwasher module: false (no corpus, only
     * front).
     */
    default boolean includeSides() {
        return true;
    }

    /**
     * Whether this cabinet type includes wreath boards (top/bottom horizontal boards). Standard: true. Dishwasher
     * module: false (no corpus, only front).
     */
    default boolean includeWreaths() {
        return true;
    }

    /**
     * Whether this cabinet type includes a bottom wreath board. Standard: true. Drainer cabinet (UPPER_DRAINER): false
     * — no bottom panel, water drips through to the sink below.
     */
    default boolean includeBottomWreath() {
        return true;
    }

    /**
     * Whether this cabinet type includes any top wreath/top strips. Standard: true. BASE_CARGO: false - top closure is
     * handled by dedicated cargo strips.
     */
    default boolean includeTopWreath() {
        return true;
    }

    // ==================== CORNER CABINET FLAGS ====================

    /**
     * Whether this formula produces an L-shaped (Type A) corner cabinet. Type A: FIXED_SHELVES, NONE, CAROUSEL_270,
     * CAROUSEL_360 — two widths, two HDF backs, L-wreaths. Default: false (overridden in
     * CornerCabinetTypeCalcFormula).
     */
    default boolean isCornerLShaped() {
        return false;
    }

    /**
     * Whether this formula produces a rectangular (Type B) blind corner cabinet. Type B: BLIND_CORNER, MAGIC_CORNER,
     * LE_MANS — one width, fixed depth 510mm, active front + blind panel. Default: false (overridden in
     * CornerBlindCabinetCalcFormula).
     */
    default boolean isCornerBlind() {
        return false;
    }

    // ==================== CORNER L-SHAPED WREATH / SHELF PARTS ====================

    /**
     * Width of the bottom wreath board for arm A (main wall) of an L-shaped corner cabinet. For L-shaped: widthA -
     * boxBoardThickness. Default: wreathWidth(request) — used for non-corner cabinets (single wreath board).
     */
    default int wreathWidthPartA(CabinetRequest request) {
        return wreathWidth(request);
    }

    /**
     * Width of the bottom wreath board for arm B (side wall) of an L-shaped corner cabinet. For L-shaped: widthB -
     * depth. Default: 0 — indicates no second wreath board (non-corner cabinets).
     */
    default int wreathWidthPartB(CabinetRequest request) {
        return 0;
    }

    /**
     * Width of the shelf board for arm A of an L-shaped corner cabinet. Default: shelfWidth(request).
     */
    default int shelfWidthPartA(CabinetRequest request) {
        return shelfWidth(request);
    }

    /**
     * Width of the shelf board for arm B of an L-shaped corner cabinet. Default: 0 — indicates no second shelf board
     * (non-corner cabinets).
     */
    default int shelfWidthPartB(CabinetRequest request) {
        return 0;
    }

    // ==================== CORNER HDF / STRUCTURAL ====================

    /**
     * Width of the HDF back panel for wall B of an L-shaped corner cabinet. For L-shaped: widthB - depth -
     * boxBoardThickness + veneerThickness. Default: 0 — no second HDF back (non-L-shaped cabinets).
     */
    default int backWidthHDFWallB(CabinetRequest request) {
        return 0;
    }

    /**
     * Width of the corner structural panel (ścianka narożna) inside an L-shaped corner cabinet. Mounted at the inner
     * corner for structural rigidity. Default: 0 — no corner panel (non-L-shaped cabinets).
     */
    default int cornerPanelWidthMm() {
        return 0;
    }

    // ==================== L-SHAPE WREATH/SHELF (CNC) — Iter.4 [A2 opcja C] ====================
    //
    // Cztery metody opisujące geometrię L-shape z wycięciem CNC dla wieńca/półki w szafce narożnej Type A.
    // Default 0 — szafki nie L-shape (lub L-shape ale z opcją SPLIT_RECTANGLES) nie używają tych metod.

    /**
     * Długość ramienia A wieńca/półki L-shape (= A z książki str. 172). Default 0 = brak L-shape.
     */
    default int lShapeWreathLengthA(CabinetRequest request) {
        return 0;
    }

    /**
     * Długość ramienia B wieńca/półki L-shape (= B z książki str. 172). Default 0 = brak L-shape.
     */
    default int lShapeWreathLengthB(CabinetRequest request) {
        return 0;
    }

    /**
     * Długość wycięcia CNC po stronie ramienia A (= A2 z książki). Default 0 = brak L-shape.
     */
    default int lShapeCutoutLengthA(CabinetRequest request) {
        return 0;
    }

    /**
     * Długość wycięcia CNC po stronie ramienia B (= B2 z książki). Default 0 = brak L-shape.
     */
    default int lShapeCutoutLengthB(CabinetRequest request) {
        return 0;
    }

    // ==================== CORNER L-SHAPE — DRZWI PER RAMIĘ (Iter.5a [A6] fix 2026-05-28) ====================
    //
    // Formuły zgodne z książką Wasiak v.2.3 str. 171-173 (sekcja 7): F = widthArm - depth - szczeliny - frontT.
    // Aplikowane przez `CornerTwoDoorsFrontCalcStrategy`. Default 0 dla nie-CORNER.

    /**
     * Szerokość frontu drzwi narożnika dla ramienia A (książka str. 171). Default 0 dla nie-CORNER.
     */
    default int cornerFrontWidthArmA(CabinetRequest request, int veneersNumber) {
        return 0;
    }

    /**
     * Szerokość frontu drzwi narożnika dla ramienia B (książka str. 173). Default 0 dla nie-CORNER.
     */
    default int cornerFrontWidthArmB(CabinetRequest request, int veneersNumber) {
        return 0;
    }

    // ==================== CORNER BLIND (TYPE B) FRONTS ====================

    /**
     * Width of the top wreath strip in mm. Used when cabinet is covered with a countertop. Standard: 100mm (per book
     * "Jak zrobić meble kuchenne na wymiar", p.40 — "Paski 100mm"). Blind corner (Type B): also 100mm (same value,
     * explicit override kept for clarity).
     */
    default int topStripWidthMm() {
        return 100;
    }

    /**
     * Width of the blind panel (front ślepy) for Type B corner cabinet. Blind panel fills the remaining space after the
     * active swing-out front (front uchylny). Default: 0 — no blind panel (non-Type-B cabinets).
     */
    default int blindPanelWidth(CabinetRequest request, int veneerCount) {
        return 0;
    }
}
