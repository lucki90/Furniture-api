package pl.lucki.furniture_api.domain.document.pdf;

import java.math.BigDecimal;

/**
 * Single cabinet entry for the offer PDF cabinet list.
 *
 * @param displayName  e.g. "Szafka dolna 1-drzwiowa 60cm"
 * @param quantity     number of identical cabinets
 * @param zone         cabinet zone: "BASE" | "UPPER" | "FULL"
 * @param unitPrice    net cost of a single cabinet (boards + components + jobs), nullable
 */
public record OfferCabinetItem(String displayName, int quantity, String zone, BigDecimal unitPrice) {
}
