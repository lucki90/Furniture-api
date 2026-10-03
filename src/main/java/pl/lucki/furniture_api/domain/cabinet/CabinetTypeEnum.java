package pl.lucki.furniture_api.domain.cabinet;

import java.util.function.Supplier;
import pl.lucki.furniture_api.domain.board.calculationFormula.AbstractCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.BottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.CargoCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopGasCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopInductionCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopGasBottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CooktopInductionBottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerBlindCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.DishwasherCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.DrainerCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.FridgeCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.InternalCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.PantryPassageCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.SinkBottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.SinkCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

public enum CabinetTypeEnum {
    /** Standardowy profil konstrukcyjny korpusu; nie określa sposobu osadzenia frontu. */
    STANDARD(StandardCabinetTypeCalcFormula::new),
    /**
     * Legacy alias dla {@code STANDARD + INSET}. Pozostaje wyłącznie dla zgodności deserializacji starszych żądań.
     */
    @Deprecated(forRemoval = false)
    INTERNAL(InternalCabinetTypeCalcFormula::new),
    /**
     * L-shaped (Type A) corner cabinet: FIXED_SHELVES, NONE, CAROUSEL_270, CAROUSEL_360. Two widths (widthA + widthB),
     * depth 560mm, L-wreaths, two HDF backs, corner panel.
     */
    CORNER(CornerCabinetTypeCalcFormula::new),
    /**
     * Rectangular (Type B) blind corner cabinet: BLIND_CORNER, MAGIC_CORNER, LE_MANS. One width (widthA only), fixed
     * depth 510mm, active front + blind panel.
     */
    CORNER_BLIND(CornerBlindCabinetCalcFormula::new),
    /**
     * Bottom wreath on floor: the bottom wreath spans the full external width, and the side panels rest on top of it.
     * Applies to BASE cabinet types only.
     */
    BOTTOM_ON_FLOOR(BottomWreathOnFloorCalcFormula::new),
    /**
     * Sink base cabinet (BASE_SINK): standard corpus but HDF back panel is only 100mm (a strip at the bottom) to leave
     * room for plumbing pipes.
     */
    SINK(SinkCabinetCalcFormula::new),
    /**
     * Sink base cabinet with bottom wreath on floor: combines BOTTOM_ON_FLOOR side/wreath calculations with 100mm HDF
     * back panel.
     */
    SINK_ON_FLOOR(SinkBottomWreathOnFloorCalcFormula::new),
    /**
     * Dishwasher module cabinet (BASE_DISHWASHER, BASE_DISHWASHER_FREESTANDING): no side panels, no wreath boards —
     * only a front board is calculated.
     */
    DISHWASHER(DishwasherCabinetCalcFormula::new),
    /**
     * Gas cooktop base cabinet (BASE_COOKTOP with cooktopType=GAS): standard corpus but NO HDF back panel
     * (backHeightHDF=0). Gas regulations (PN-83/B-03430) require ventilation behind gas appliances.
     */
    COOKTOP_GAS(CooktopGasCabinetCalcFormula::new),
    /**
     * Induction cooktop base cabinet (BASE_COOKTOP with cooktopType=INDUCTION): standard corpus but HDF back panel
     * reduced by 100mm (from bottom) for heat dissipation. Induction hobs generate heat in the electronics underneath —
     * a ventilation gap is recommended.
     */
    COOKTOP_INDUCTION(CooktopInductionCabinetCalcFormula::new),
    /** Gas cooktop ventilation combined with a full-width bottom wreath under the sides. */
    COOKTOP_GAS_ON_FLOOR(CooktopGasBottomWreathOnFloorCalcFormula::new),
    /** Induction ventilation combined with a full-width bottom wreath under the sides. */
    COOKTOP_INDUCTION_ON_FLOOR(CooktopInductionBottomWreathOnFloorCalcFormula::new),
    /**
     * Cargo base cabinet (BASE_CARGO): standard corpus dimensions but without top wreath/strips. The top is closed by
     * two dedicated cargo strips.
     */
    CARGO(CargoCabinetCalcFormula::new),
    /**
     * Built-in oven base cabinet (BASE_OVEN): standard corpus (sides, wreaths) but HDF back panel covers only the lower
     * section (below the oven slot separator). Oven slot itself needs no back panel.
     */
    BASE_OVEN(OvenCabinetCalcFormula::new),

    /**
     * Built-in refrigerator enclosure cabinet (BASE_FRIDGE): standard corpus (2 sides, 2 wreaths) but BRAK PLECÓW (no
     * HDF back) in basic variant. HDF back panel present when shelfQuantity &gt; 0 (variant with shelf). Two front
     * configurations: ONE_DOOR (single door) or TWO_DOORS (fridge + freezer).
     */
    FRIDGE(FridgeCabinetCalcFormula::new),
    /**
     * Pantry passage: frame-only furniture-board doorway (2 sides + top wreath, no bottom/back), fixed 120mm depth and
     * attached plinth boards calculated separately from the standard corpus.
     */
    PANTRY_PASSAGE(PantryPassageCabinetCalcFormula::new),
    /**
     * Dish drainer wall cabinet (UPPER_DRAINER): standard corpus (2 sides, 1 top wreath, HDF back) but NO bottom wreath
     * — the bottom is open for water to drip through to the sink. Fixed widths: 400, 500, 600, 800, 900mm (matching
     * drainer system sizes).
     */
    DRAINER(DrainerCabinetCalcFormula::new);

    private final Supplier<AbstractCabinetTypeCalcFormula> factory;

    CabinetTypeEnum(Supplier<AbstractCabinetTypeCalcFormula> factory) {
        this.factory = factory;
    }

    /**
     * Creates a calculator with default dimension settings. Backward-compatible overload for tests and places that
     * don't have user settings.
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
        AbstractCabinetTypeCalcFormula formula = factory.get();
        formula.setSettings(dimensionSettings);
        return formula;
    }
}
