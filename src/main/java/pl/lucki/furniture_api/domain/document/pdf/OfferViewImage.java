package pl.lucki.furniture_api.domain.document.pdf;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Widok poglądowy projektu przysłany z frontendu do oferty: podpis i obraz PNG zakodowany w Base64 (bez prefiksu
 * {@code data:}). Rysunek powstaje w edytorze z tej samej geometrii co rzut z góry i widok ściany.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferViewImage {

    /**
     * Podpis widoku, np. „Rzut z góry” albo „Ściana główna — 3000 × 2600 mm”.
     */
    private String title;

    /**
     * Obraz PNG w Base64.
     */
    private String pngBase64;
}
