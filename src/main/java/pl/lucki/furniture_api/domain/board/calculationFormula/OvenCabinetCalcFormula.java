package pl.lucki.furniture_api.domain.board.calculationFormula;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;

/**
 * Calculation formula for BASE_OVEN cabinet.
 *
 * <p>A built-in oven cabinet has a standard corpus (sides, wreaths) but the HDF back panel
 * must NOT cover the oven slot — it is limited to the lower section only (below the separator).</p>
 *
 * <p>Corpus structure (top → bottom):</p>
 * <pre>
 *  WIENIEC GÓRNY (18mm)
 *  [BLENDA opcjonalna — ovenApronHeightMm]
 *  OTWÓR NA PIEKARNIK — ovenSlotHeightMm (595mm standard / 455mm compact)
 *  SEPARATOR (18mm) — obliczany przez SegmentCalculator jako SEGMENT_DIVIDER_NAME
 *  SEKCJA DOLNA (lowerSectionH) — szuflada niska / drzwi / brak
 *  WIENIEC DOLNY (18mm)
 *  NÓŻKI
 * </pre>
 *
 * <p>HDF back panel height = lower section height =
 * {@code externalH - 2*T - ovenSlotH - apronH - T_separator - 2*SPACE}.
 * Simplified: {@code externalH - 2*T - ovenSlotH - apronH - T}.</p>
 *
 * <p>Front height = lower section front height (standard formula applied only to lower section).
 * The oven slot itself has no front board — the appliance fills it.</p>
 */
@NoArgsConstructor
public class OvenCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * Standard oven slot height (mm).
     */
    public static final int OVEN_SLOT_STANDARD_MM = 595;

    /**
     * Compact oven slot height (mm).
     */
    public static final int OVEN_SLOT_COMPACT_MM = 455;

    /**
     * Returns the oven slot height based on the request's ovenHeightType. Defaults to STANDARD if null.
     */
    public static int ovenSlotHeight(CabinetRequest request) {
        OvenHeightTypeEnum type = request.getOvenHeightType();
        if (type == OvenHeightTypeEnum.COMPACT) {
            return OVEN_SLOT_COMPACT_MM;
        }
        return OVEN_SLOT_STANDARD_MM;
    }

    /**
     * Height of the lower section (below separator, above bottom wreath). lowerH = externalH - 2×T - ovenSlotH -
     * separatorT - apronH where separatorT = boxBoardThickness (= T).
     */
    public int lowerSectionHeight(CabinetRequest request) {
        int externalH = request.getHeight();
        int T = request.getMaterialRequest().getBoxBoardThickness();
        int ovenSlot = ovenSlotHeight(request);
        int apronH = request.isOvenApronEnabled() ? request.getOvenApronHeightMm() : 0;
        // 2×T for top+bottom wreaths, T for separator, then ovenSlot and optional apron
        return externalH - (2 * T) - T - ovenSlot - apronH;
    }

    /**
     * HDF back panel height = covers only the lower section (below separator). Lower section height minus two small
     * spacing gaps (2 × spaceBetweenWreathAndFront). Guaranteed to be non-negative (clamped to 0).
     */
    @Override
    public int backHeightHDF(CabinetRequest request) {
        int lower = lowerSectionHeight(request);
        return Math.max(0, lower - 2 * spaceBetweenWreathAndFront());
    }

    /**
     * Front height applies only to the lower section (drzwi lub szuflada niska). Overrides Standard formula to use
     * lowerSectionHeight instead of total externalHeight.
     */
    @Override
    public int frontHeight(CabinetRequest request, int veneersNumber) {
        int lower = lowerSectionHeight(request);
        int veneerAdj = veneerAdjustment(veneersNumber);
        return lower - (2 * spaceBetweenWreathAndFront()) - veneerAdj;
    }

    /**
     * Front height variant (used by strategy layer).
     */
    @Override
    public int frontHeight(int externalHeight, int boardThickness, int veneerQuantity,
            boolean isHanging, boolean isFrontExtended) {
        // Not used directly for oven — delegate to instance method via request
        // Fallback: standard formula on the full height (should not happen for oven)
        return super.frontHeight(externalHeight, boardThickness, veneerQuantity, isHanging, isFrontExtended);
    }
}
