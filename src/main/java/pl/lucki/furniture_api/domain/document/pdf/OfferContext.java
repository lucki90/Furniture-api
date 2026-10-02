package pl.lucki.furniture_api.domain.document.pdf;

import java.util.List;
import lombok.Builder;
import lombok.Value;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;

/**
 * All data needed to render the client offer PDF. Built by KitchenController/ProjectPricingService — orchestrates
 * management + pricing + settings services.
 */
@Value
@Builder
public class OfferContext {

    // ── Project info ──────────────────────────────────────────────────────────
    String projectName;
    String projectDescription;

    // ── Client data ───────────────────────────────────────────────────────────
    String clientName;
    String clientPhone;
    String clientEmail;

    // ── Company data (from user settings) ────────────────────────────────────
    /**
     * Raw bytes of the company logo (PNG/JPEG). Null if no logo configured.
     */
    byte[] companyLogoBytes;
    String companyName;
    String companyAddress;
    String companyPhone;
    String companyEmail;
    int offerValidityDays;

    // ── Cabinet list ──────────────────────────────────────────────────────────
    List<OfferCabinetItem> cabinets;

    // ── Optional project summary fields (from offer generation dialog) ────────
    /**
     * e.g. "Lakierowane matowe MDF"
     */
    String frontDescription;
    /**
     * e.g. "38mm Dąb laminowany"
     */
    String countertopDescription;
    /**
     * e.g. "Blum"
     */
    String hardwareDescription;

    // ── Presentation options ──────────────────────────────────────────────────
    /**
     * When true, shows cost breakdown section (materials + labor + discount).
     */
    @Builder.Default
    boolean showCostDetails = true;

    // ── Pricing ───────────────────────────────────────────────────────────────
    PricingBreakdownResponse pricing;

    // ── Widoki poglądowe (strona na końcu oferty) ─────────────────────────────
    @Builder.Default
    List<OfferView> views = List.of();
}
