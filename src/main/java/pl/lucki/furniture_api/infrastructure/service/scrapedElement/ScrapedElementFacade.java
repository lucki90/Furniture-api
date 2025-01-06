package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementHistoryEntity;

import java.math.BigDecimal;

@Slf4j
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
                    log.info("Updated scrapedElement: " + updated);
                    ScrapedElementHistoryEntity historyUpdated = scrapedElementService.addScrapedElementHistory(updated);
                    log.info("Added ScrapedElementHistory: " + historyUpdated);
                });
    }

    public ScrapedElementDto getScrapedElementById(String category, String key) {

        return scrapedElementService.getScrapedElementById(category, key);
    }
}