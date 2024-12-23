package pl.lucki.furniture_api.infrastructure.service.scrapedElement;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebScrapingService {
    private static final String PRICE_PATTERN = "(\\d+[.,]?\\d*)";
    private static final char COMA = ',';
    private static final char DOT = '.';

    //todo dodac scheduler ktory raz w tygodniu pobierze ceny i zapisze w bazie
//przykladowa strona pobierajaca cene silownika gazowego
//        String url ="https://bimeb.pl/pl/p/Podnosnik-gazowy-GTV-50N-ze-spowalniaczem-antracyt/10872";
//        String selector= ".price";
//        webScrapingService.findPriceByFirstSelector(url, ".main-price");

    private ScrapedElementService scrapedElementService;

    public BigDecimal getPriceByFirstSelector(String url, String selector) {
        return findPriceByFirstSelector(url, selector)
                .map(this::extractPrice)
                .map(BigDecimal::new)
                .orElseThrow(() -> new IllegalArgumentException("No price found for selector: " + selector));
    }

    public Optional<String> findPriceByFirstSelector(String url, String selector) {
        try {
            // Pobranie strony
            Document doc = Jsoup.connect(url).get();

            // Znalezienie elementu z ceną
            Element priceElement = doc.selectFirst(selector); // Dostosuj selektor CSS
            if (priceElement != null) {
                return Optional.of(priceElement.text());
            } else {
                return Optional.empty();
            }
        } catch (Exception e) {
            log.error("Error while scraping|url={}|selector={}", url, selector, e);
            return Optional.empty();
        }
    }

    private String extractPrice(String input) {
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Input string cannot be null or empty");
        }

        // Wyrażenie regularne dopasowujące liczbę (z kropką lub przecinkiem dziesiętnym)
        Pattern pattern = Pattern.compile(PRICE_PATTERN);
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            String rawPrice = matcher.group(1);
            return rawPrice.replace(COMA, DOT);
        }

        throw new IllegalArgumentException("No price found in the input string");
    }
}