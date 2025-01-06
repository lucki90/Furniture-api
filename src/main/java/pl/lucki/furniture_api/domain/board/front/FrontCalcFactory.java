package pl.lucki.furniture_api.domain.board.front;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.NONE)
public class FrontCalcFactory {

    public static FrontCalcInterface createStrategy(FrontTypeEnum frontType) {
        return frontType.getFrontCalc();
    }
}
