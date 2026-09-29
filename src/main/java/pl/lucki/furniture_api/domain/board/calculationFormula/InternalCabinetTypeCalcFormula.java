package pl.lucki.furniture_api.domain.board.calculationFormula;

import lombok.NoArgsConstructor;

/**
 * Adapter legacy dla dawnego {@code CabinetTypeEnum.INTERNAL}. Nowy kod używa
 * {@link InsetFrontCabinetCalcFormula} przez resolver profilu.
 */
@NoArgsConstructor
@Deprecated(forRemoval = false)
public class InternalCabinetTypeCalcFormula extends InsetFrontCabinetCalcFormula {
}
