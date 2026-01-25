package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementEntity;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScrapedElementFacade {

  private final ScrapedElementService scrapedElementService;
  private final WebScrapingService webScrapingService;

  public void updateScrapedElements() {
    List<ScrapedElementDto> elements = scrapedElementService.findAllDtos();
    int successCount = 0;
    int failCount = 0;

    for (ScrapedElementDto dto : elements) {
      try {
        BigDecimal price = webScrapingService.getPriceByFirstSelector(dto.getUrl(), dto.getUrlSelector());
        dto.setPrice(price);
        ScrapedElementEntity updated = scrapedElementService.updatePrice(dto);
        scrapedElementService.addScrapedElementHistory(updated);
        successCount++;
        log.debug("Updated scraped element|category={}|key={}|price={}", dto.getCategory(), dto.getKey(), price);
      } catch (Exception e) {
        failCount++;
        log.error("Failed to update scraped element|category={}|key={}|url={}",
            dto.getCategory(), dto.getKey(), dto.getUrl(), e);
      }
    }

    log.info("Scraping completed|total={}|success={}|failed={}", elements.size(), successCount, failCount);
  }

  public ScrapedElementDto getScrapedElementById(String category, String key) {
    return scrapedElementService.getScrapedElementById(category, key);
  }
}
