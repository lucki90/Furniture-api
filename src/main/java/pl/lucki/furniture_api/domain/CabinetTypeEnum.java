package pl.lucki.furniture_api.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.calculator.InternalBoardCalculator;
import pl.lucki.furniture_api.domain.board.calculator.StandardBoardCalculator;

@AllArgsConstructor
@Getter
public enum CabinetTypeEnum {
    STANDARD(new StandardBoardCalculator()),
    INTERNAL(new InternalBoardCalculator());


    private final BoardCalculatorInterface boardCalculator;
}
