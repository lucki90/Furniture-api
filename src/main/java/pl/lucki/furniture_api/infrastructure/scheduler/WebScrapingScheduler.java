package pl.lucki.furniture_api.infrastructure.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebScrapingScheduler {

    private static final String SCHEDULER_STARTED_MESSAGE = "Scheduler started collecting prices.";
    private static final String SCHEDULER_FINISHED_MESSAGE = "Scheduler has finished collecting data successfully.";
    private final ScrapedElementFacade scrapedElementFacade;

    @Scheduled(cron = "${scheduler.web-scraping:0 0 3 ? * SAT}")
    public void runJob() {
        log.info(SCHEDULER_STARTED_MESSAGE);
        scrapedElementFacade.updateScrapedElements();
        log.info(SCHEDULER_FINISHED_MESSAGE);
    }
}
