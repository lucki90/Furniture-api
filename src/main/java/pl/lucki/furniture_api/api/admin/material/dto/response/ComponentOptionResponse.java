package pl.lucki.furniture_api.api.admin.material.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Prosta odpowiedź dla listy rozwijanej komponentów.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentOptionResponse {

    private Long id;
    private String code;
    private String category;
    private String translationKey;
}
