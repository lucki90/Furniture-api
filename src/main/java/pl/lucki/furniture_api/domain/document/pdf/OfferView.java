package pl.lucki.furniture_api.domain.document.pdf;

/**
 * Sprawdzony widok poglądowy oferty: podpis i bajty obrazu PNG gotowe do osadzenia w PDF.
 *
 * @param title podpis pod rysunkiem
 * @param png   bajty obrazu PNG
 */
public record OfferView(String title, byte[] png) {
}
