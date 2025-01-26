package pl.lucki.furniture_api.domain.board.calculator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;

@NoArgsConstructor(access = AccessLevel.NONE)
public class BoardCalcFactory {

    public static BoardCalculatorInterface getCalculator(CabinetTypeEnum cabinetType) {
        return cabinetType.getBoardCalculator();
    }
}
