package pl.lucki.furniture_api.domain.cabinet;

import java.util.Objects;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.InsetFrontCabinetCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

/**
 * Efektywny profil obliczeniowy po rozdzieleniu konstrukcji korpusu od sposobu osadzenia frontu.
 */
public record ResolvedCabinetProfile(
        CabinetTypeEnum carcassType,
        FrontMountingTypeEnum frontMountingType,
        boolean legacyAliasUsed) {

    public ResolvedCabinetProfile {
        Objects.requireNonNull(carcassType, "carcassType cannot be null");
        Objects.requireNonNull(frontMountingType, "frontMountingType cannot be null");
    }

    /**
     * Tworzy kalkulator geometrii dla rozwiązanego profilu.
     */
    public CabinetTypeCalcFormulaInterface createCalculator(UserDimensionSettings dimensionSettings) {
        UserDimensionSettings effectiveSettings = dimensionSettings != null
                ? dimensionSettings
                : UserDimensionSettings.defaults();
        CabinetTypeCalcFormulaInterface carcassFormula = carcassType.createCalculator(effectiveSettings);
        if (frontMountingType == FrontMountingTypeEnum.INSET) {
            InsetFrontCabinetCalcFormula formula = new InsetFrontCabinetCalcFormula(carcassFormula);
            formula.setSettings(effectiveSettings);
            return formula;
        }
        return carcassFormula;
    }
}
