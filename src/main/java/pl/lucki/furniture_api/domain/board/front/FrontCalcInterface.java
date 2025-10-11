package pl.lucki.furniture_api.domain.board.front;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

public interface FrontCalcInterface {

    void calc(CabinetRequest cabinetRequest,
              List<BoardDto> resultBordList,
              List<ComponentDto> componentList,
              ScrapedElementFacade scrapedElementFacade,
              BoardCalculatorInterface boardCalculator);
}
