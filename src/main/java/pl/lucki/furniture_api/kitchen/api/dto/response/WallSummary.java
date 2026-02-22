package pl.lucki.furniture_api.kitchen.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Podsumowanie wymiarów ściany.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WallSummary {

    private int length;
    private int height;
}
