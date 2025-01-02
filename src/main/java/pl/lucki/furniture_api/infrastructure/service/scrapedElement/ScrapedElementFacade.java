package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ScrapedElementFacade {

    private final ScrapedElementService scrapedElementService;
    private final WebScrapingService webScrapingService;

    public void updateScrapedElements() {
        scrapedElementService.findAllDtos()
                .forEach(dto -> {
                    BigDecimal priceByFirstSelector = webScrapingService.getPriceByFirstSelector(dto.getUrl(), dto.getUrlSelector());
                    dto.setPrice(priceByFirstSelector);
                    ScrapedElementEntity updated = scrapedElementService.updatePrice(dto);
                    scrapedElementService.addScrapedElementHistory(updated);
                });
    }

    public ScrapedElementDto getScrapedElementById(String category, String key) {

        return scrapedElementService.getScrapedElementById(category, key);
    }
}
//TODO wrzucenie do bazy linków z selectorami