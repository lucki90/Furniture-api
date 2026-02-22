package pl.lucki.furniture_api.infrastructure.service.pricing.scraping;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled task for automatic price scraping. Runs weekly on Saturdays at 3:00 AM by default.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PriceScrapingScheduler {

    private final PriceScrapingFacade priceScrapingFacade;

    @Scheduled(cron = "${scheduler.price-scraping:0 0 3 ? * SAT}")
    public void runPriceScraping() {
        log.info("Price scraping scheduler started");
        PriceScrapingFacade.ScrapingResult result = priceScrapingFacade.updateAllPrices();
        log.info("Price scraping completed|success={}|failed={}|skipped={}",
                result.success(), result.failed(), result.skipped());
    }
}
