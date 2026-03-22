package pl.lucki.furniture_api.domain.cabinet;

import pl.lucki.furniture_api.domain.board.calculationFormula.AbstractCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.BottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerBlindCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopGasCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopInductionCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.DishwasherCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.InternalCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.FridgeCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.SinkBottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.SinkCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

public enum CabinetTypeEnum {
    STANDARD(StandardCabinetTypeCalcFormula.class),
    INTERNAL(InternalCabinetTypeCalcFormula.class),
    /**
     * L-shaped (Type A) corner cabinet: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360.
     * Two widths (widthA + widthB), depth 560mm, L-wreaths, two HDF backs, corner panel.
     */
    CORNER(CornerCabinetTypeCalcFormula.class),
    /**
     * Rectangular (Type B) blind corner cabinet: BLIND_CORNER, MAGIC_CORNER, LE_MANS.
     * One width (widthA only), fixed depth 510mm, active front + blind panel.
     */
    CORNER_BLIND(CornerBlindCabinetCalcFormula.class),
    /**
     * Bottom wreath on floor: the bottom wreath spans the full external width,
     * and the side panels rest on top of it. Applies to BASE cabinet types only.
     */
    BOTTOM_ON_FLOOR(BottomWreathOnFloorCalcFormula.class),
    /**
     * Sink base cabinet (BASE_SINK): standard corpus but HDF back panel is only 100mm
     * (a strip at the bottom) to leave room for plumbing pipes.
     */
    SINK(SinkCabinetCalcFormula.class),
    /**
     * Sink base cabinet with bottom wreath on floor: combines BOTTOM_ON_FLOOR side/wreath
     * calculations with 100mm HDF back panel.
     */
    SINK_ON_FLOOR(SinkBottomWreathOnFloorCalcFormula.class),
    /**
     * Dishwasher module cabinet (BASE_DISHWASHER, BASE_DISHWASHER_FREESTANDING):
     * no side panels, no wreath boards — only a front board is calculated.
     */
    DISHWASHER(DishwasherCabinetCalcFormula.class),
    /**
     * Gas cooktop base cabinet (BASE_COOKTOP with cooktopType=GAS):
     * standard corpus but NO HDF back panel (backHeightHDF=0).
     * Gas regulations (PN-83/B-03430) require ventilation behind gas appliances.
     */
    COOKTOP_GAS(CooktopGasCabinetCalcFormula.class),
    /**
     * Induction cooktop base cabinet (BASE_COOKTOP with cooktopType=INDUCTION):
     * standard corpus but HDF back panel reduced by 100mm (from bottom) for heat dissipation.
     * Induction hobs generate heat in the electronics underneath — a ventilation gap is recommended.
     */
    COOKTOP_INDUCTION(CooktopInductionCabinetCalcFormula.class),
    /**
     * Built-in oven base cabinet (BASE_OVEN):
     * standard corpus (sides, wreaths) but HDF back panel covers only the lower section
     * (below the oven slot separator). Oven slot itself needs no back panel.
     */
    BASE_OVEN(OvenCabinetCalcFormula.class),

    /**
     * Built-in refrigerator enclosure cabinet (BASE_FRIDGE):
     * standard corpus (2 sides, 2 wreaths) but BRAK PLECÓW (no HDF back) in basic variant.
     * HDF back panel present when shelfQuantity &gt; 0 (variant with shelf).
     * Two front configurations: ONE_DOOR (single door) or TWO_DOORS (fridge + freezer).
     */
    FRIDGE(FridgeCabinetCalcFormula.class);

    private final Class<? extends CabinetTypeCalcFormulaInterface> boardCalculatorClass;

    CabinetTypeEnum(Class<? extends CabinetTypeCalcFormulaInterface> boardCalculatorClass) {
        this.boardCalculatorClass = boardCalculatorClass;
    }

    /**
     * Creates a calculator with default dimension settings.
     * Backward-compatible overload for tests and places that don't have user settings.
     */
    public CabinetTypeCalcFormulaInterface createCalculator() {
        return createCalculator(UserDimensionSettings.defaults());
    }

    /**
     * Creates a calculator injected with per-user dimension settings.
     *
     * @param dimensionSettings configurable technical dimensions (veneer, HDF thickness, gaps etc.)
     */
    public CabinetTypeCalcFormulaInterface createCalculator(UserDimensionSettings dimensionSettings) {
        try {
            AbstractCabinetTypeCalcFormula formula =
                    (AbstractCabinetTypeCalcFormula) boardCalculatorClass.getDeclaredConstructor().newInstance();
            formula.setSettings(dimensionSettings);
            return formula;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create cabinet type calculator for " + name(), e);
        }
    }
}
