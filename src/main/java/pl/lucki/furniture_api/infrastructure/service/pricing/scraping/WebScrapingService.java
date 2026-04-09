package pl.lucki.furniture_api.infrastructure.service.pricing.scraping;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Service for scraping prices from web pages.
 */
@Service
@Slf4j
public class WebScrapingService {

    private static final int TIMEOUT_MS = 10_000;
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final Pattern PRICE_PATTERN = Pattern.compile("(\\d+[.,]?\\d*)");
    private static final char COMMA = ',';
    private static final char DOT = '.';

    /**
     * Scrapes price from a URL using CSS selector.
     *
     * @param url      the URL to scrape
     * @param selector CSS selector to find price element
     * @return the scraped price
     * @throws BaseValidationException if no price found
     */
    public BigDecimal scrapePrice(String url, String selector) {
        return findPriceText(url, selector)
                .map(this::extractPrice)
                .map(BigDecimal::new)
                .orElseThrow(() -> new BaseValidationException(
                        "ex.price.scraping.failed",
                        "No price found|url=" + url + "|selector=" + selector));
    }

    /**
     * Attempts to scrape price, returning empty if failed.
     */
    public Optional<BigDecimal> tryScrapePrice(String url, String selector) {
        return findPriceText(url, selector)
                .map(this::extractPrice)
                .map(BigDecimal::new);
    }

    /**
     * Finds price text from web page.
     */
    public Optional<String> findPriceText(String url, String selector) {
        if (url == null || url.isBlank() || selector == null || selector.isBlank()) {
            return Optional.empty();
        }

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(TIMEOUT_MS)
                    .get();

            Element priceElement = doc.selectFirst(selector);
            if (priceElement != null) {
                return Optional.of(priceElement.text());
            }
            log.warn("Price element not found|url={}|selector={}", url, selector);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error while scraping|url={}|selector={}", url, selector, e);
            return Optional.empty();
        }
    }

    /**
     * Extracts numeric price from text.
     */
    private String extractPrice(String input) {
        if (input == null || input.isEmpty()) {
            throw new BaseValidationException(
                    "ex.price.extraction.failed",
                    "Input string cannot be null or empty");
        }

        Matcher matcher = PRICE_PATTERN.matcher(input);

        if (matcher.find()) {
            String rawPrice = matcher.group(1);
            return rawPrice.replace(COMMA, DOT);
        }

        throw new BaseValidationException(
                "ex.price.extraction.failed",
                "No price found in the input string: " + input);
    }

    /**
     * Exception for scraping failures.
     */
    public static class ScrapingException extends RuntimeException {

        public ScrapingException(String message) {
            super(message);
        }
    }
}
