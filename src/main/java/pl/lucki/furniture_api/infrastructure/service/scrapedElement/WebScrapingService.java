package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class WebScrapingService {

  private static final int TIMEOUT_MS = 10_000;
  private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
  private static final Pattern PRICE_PATTERN = Pattern.compile("(\\d+[.,]?\\d*)");
  private static final char COMMA = ',';
  private static final char DOT = '.';

  public BigDecimal getPriceByFirstSelector(String url, String selector) {
    return findPriceByFirstSelector(url, selector)
        .map(this::extractPrice)
        .map(BigDecimal::new)
        .orElseThrow(() -> new IllegalArgumentException("No price found for selector: " + selector));
  }

  public Optional<String> findPriceByFirstSelector(String url, String selector) {
    try {
      Document doc = Jsoup.connect(url)
          .userAgent(USER_AGENT)
          .timeout(TIMEOUT_MS)
          .get();

      Element priceElement = doc.selectFirst(selector);
      if (priceElement != null) {
        return Optional.of(priceElement.text());
      }
      return Optional.empty();
    } catch (Exception e) {
      log.error("Error while scraping|url={}|selector={}", url, selector, e);
      return Optional.empty();
    }
  }

  private String extractPrice(String input) {
    if (input == null || input.isEmpty()) {
      throw new IllegalArgumentException("Input string cannot be null or empty");
    }

    Matcher matcher = PRICE_PATTERN.matcher(input);

    if (matcher.find()) {
      String rawPrice = matcher.group(1);
      return rawPrice.replace(COMMA, DOT);
    }

    throw new IllegalArgumentException("No price found in the input string: " + input);
  }
}
