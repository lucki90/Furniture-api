package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pełne zestawienie wyceny projektu kuchni: koszty netto, narzuty per kategoria, rabat i cena końcowa.
 *
 * <p>Jest kanonicznym źródłem danych cenowych dla widoku wyceny oraz generatora oferty PDF.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricingBreakdownResponse {

    // ── Materiały (płyty) ─────────────────────────────────────────────────────
    private BigDecimal boardsNet;
    private BigDecimal markupMaterialsPct;
    private BigDecimal boardsMarkupAmount;
    private BigDecimal boardsTotal;

    // ── Komponenty (zawiasy, prowadnice, nóżki...) ───────────────────────────
    private BigDecimal componentsNet;
    private BigDecimal markupComponentsPct;
    private BigDecimal componentsMarkupAmount;
    private BigDecimal componentsTotal;

    // ── Robocizna (cięcie, oklejanie, wiercenie...) ──────────────────────────
    private BigDecimal jobsNet;
    private BigDecimal markupJobsPct;
    private BigDecimal jobsMarkupAmount;
    private BigDecimal jobsTotal;

    // ── Podsumowanie ─────────────────────────────────────────────────────────
    private BigDecimal subtotal;           // boardsTotal + componentsTotal + jobsTotal

    private BigDecimal discountPct;
    private BigDecimal discountAmount;
    private BigDecimal afterDiscount;

    /**
     * Ręczne nadpisanie ceny końcowej. null = brak nadpisania. Gdy ustawione — zastępuje afterDiscount jako
     * finalPrice.
     */
    private BigDecimal manualPriceOverride;

    /**
     * Cena końcowa: manualPriceOverride ?? afterDiscount.
     */
    private BigDecimal finalPrice;

    private String offerNotes;
}
