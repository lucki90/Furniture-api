package pl.lucki.furniture_api.domain.front;

import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.util.List;

public interface FrontCalcInterface {

    void calc(CabinetRequest cabinetRequest,
              List<FurnitureBoard> resultBordList,
              List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade);
}
