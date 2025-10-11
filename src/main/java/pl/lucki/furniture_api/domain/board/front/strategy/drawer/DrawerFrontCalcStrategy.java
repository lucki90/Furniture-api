package pl.lucki.furniture_api.domain.board.front.strategy.drawer;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

public class DrawerFrontCalcStrategy implements FrontCalcInterface {

    /**
     * TODO Tymczasowo w DrawerCalcFactory.getCalculator przekazany jest zahardcodowany parametr.
     * Jesli stworzona zostanie strategia obliczania innych szuflad, np GTV to nalezy dodac do DrawerModelEnum
     * nowy typ z przypisana mu klasa obliczajaca komponenty do tej szuflady.
     *
     * @param cabinetRequest       - request wyslany od klienta
     * @param resultBordList       - lista plyt potrzebnych do szafki
     * @param componentList        - lista komponentow potrzebych do szafki
     * @param scrapedElementFacade - serwis sluzacy do pobierania aktualnych cen
     * @param boardCalculator
     */
    @Override
    public void calc(CabinetRequest cabinetRequest,
                     List<BoardDto> resultBordList,
                     List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade, BoardCalculatorInterface boardCalculator) {
        DrawerCalcFactory.createStrategy(DrawerModelEnum.ANTARO)
                .calc(cabinetRequest, resultBordList, componentList, scrapedElementFacade, boardCalculator);
    }
}
