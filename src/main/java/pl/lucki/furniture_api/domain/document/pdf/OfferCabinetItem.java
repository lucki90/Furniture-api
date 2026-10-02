package pl.lucki.furniture_api.domain.document.pdf;

import java.math.BigDecimal;

/**
 * Single cabinet entry for the offer PDF cabinet list.
 *
 * @param displayName e.g. "Szafka dolna 1-drzwiowa 60cm"
 * @param quantity    number of identical cabinets
 * @param zone        strefa: "BASE" | "UPPER" | "FULL" albo "EXTRA" (blaty i wykończenia)
 * @param unitPrice   cena jednostkowa po narzutach (nullable)
 * @param unit        jednostka miary w zestawieniu, np. „szt.” albo „kpl.”
 */
public record OfferCabinetItem(String displayName, int quantity, String zone, BigDecimal unitPrice, String unit) {

    /** Szafka liczona w sztukach. */
    public OfferCabinetItem(String displayName, int quantity, String zone, BigDecimal unitPrice) {
        this(displayName, quantity, zone, unitPrice, "szt.");
    }
}
