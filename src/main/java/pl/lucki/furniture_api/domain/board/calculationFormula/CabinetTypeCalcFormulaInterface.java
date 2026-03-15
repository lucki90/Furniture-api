package pl.lucki.furniture_api.domain.board.calculationFormula;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

public interface CabinetTypeCalcFormulaInterface {

    //wewnętrzne wymiary
    int internalWidth(CabinetRequest request);

    int internalHeight(CabinetRequest request);

    int internalDepth(CabinetRequest request);

    //bok szafki
    int sideHeight(CabinetRequest request);

    int sideDepth(CabinetRequest request);

    /**
     * Number of Y-direction edges (top/bottom) of the side panel that get veneer.
     * Standard: 2 (both top and bottom edges).
     * BottomOnFloor: 1 (only top — bottom edge hidden under bottom wreath).
     */
    default int sideVeneerY() {
        return 2;
    }

    //wieniec
    int wreathWidth(CabinetRequest request);

    int wreathDepth(CabinetRequest request);

    /**
     * Width of the bottom wreath board.
     * Standard: wreathWidth() = W - 2×T (fits between sides).
     * BottomOnFloor: W - 2×VENEER (full external width minus veneer on both short ends).
     */
    default int bottomWreathWidth(CabinetRequest request) {
        return wreathWidth(request);
    }

    /**
     * Number of X-direction edges (depth ends) of the bottom wreath that get veneer.
     * Standard: 0 (hidden by side panels).
     * BottomOnFloor: 2 (both depth ends visible — sides rest on top, not alongside).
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

    // szuflada
    int drawerXEqualsFrontHeight(CabinetRequest request, int veneerQuantity);

    int backWidthHDF(CabinetRequest request);

    int backHeightHDF(CabinetRequest request);

    /**
     * Grubość płyty HDF tylnej ścianki. Odczytywana z {@code UserDimensionSettings} (domyślnie 3mm).
     * Implementowana przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int hdfThickness();

    /**
     * Grubość płyt szuflad systemu Blum Antaro / Tandembox (domyślnie 16mm).
     * Stała właściwość systemu — nie modyfikowana przez użytkownika.
     * Implementowana przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int antaroTandemboxDrawerThickness();

    /**
     * Grubość płyt szuflad systemu Sevroll Ball Slide (domyślnie 18mm, zakres 16–22mm).
     * Konfigurowalna per użytkownik.
     * Implementowana przez {@code AbstractCabinetTypeCalcFormula}.
     */
    int ballSlideSevrollDrawerThickness();

    /**
     * Szczelina pozioma między frontami szuflad.
     * Implementowana przez {@code AbstractCabinetTypeCalcFormula} z {@code UserDimensionSettings}.
     */
    int horizontallySpaceBetweenTwoFronts();

    /**
     * Whether this cabinet type includes side panels.
     * Standard: true. Dishwasher module: false (no corpus, only front).
     */
    default boolean includeSides() {
        return true;
    }

    /**
     * Whether this cabinet type includes wreath boards (top/bottom horizontal boards).
     * Standard: true. Dishwasher module: false (no corpus, only front).
     */
    default boolean includeWreaths() {
        return true;
    }
}
