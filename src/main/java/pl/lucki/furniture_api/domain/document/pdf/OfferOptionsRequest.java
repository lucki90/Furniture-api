package pl.lucki.furniture_api.domain.document.pdf;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Options for PDF offer generation — passed from the frontend dialog.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferOptionsRequest {

    /**
     * Whether to include the cost breakdown section (materials + labor). Default: true.
     */
    @Builder.Default
    private boolean showCostDetails = true;

    /**
     * Optional description of fronts, e.g. "Lakierowane matowe MDF".
     */
    private String frontDescription;

    /**
     * Optional description of countertop, e.g. "38mm Dąb laminowany".
     */
    private String countertopDescription;

    /**
     * Optional hardware brand/description, e.g. "Blum".
     */
    private String hardwareDescription;

    /**
     * Widoki poglądowe (rzut z góry, widoki ścian) narysowane w edytorze; brak = oferta bez strony widoków.
     */
    private List<OfferViewImage> views;
}
