package pl.lucki.furniture_api.domain.board.front.strategy;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

public class NoFrontCalcStrategy implements FrontCalcInterface {
    @Override
    public void calc(CabinetRequest cabinetRequest, List<BoardDto> resultBordList, List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade, BoardCalculatorInterface boardCalculator) {
        //empty method because there is noe front to calculate
    }
}
