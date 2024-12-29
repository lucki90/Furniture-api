package pl.lucki.furniture_api.domain.front.strategy.drawer;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.front.FrontCalcInterface;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

public class DrawerFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public void calc(CabinetRequest cabinetRequest,
                     List<FurnitureBoard> resultBordList,
                     List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade) {
        DrawerCalcFactory.createStrategy(/*todo przekazac typ szuflady*/)
                .calc(cabinetRequest, resultBordList, componentList, scrapedElementFacade);
    }
}
