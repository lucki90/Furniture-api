package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pojedyncza płyta generowana przez kalkulację obudowy szafki.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnclosureBoardDto {

    private String label;
    private int widthMm;
    private int heightMm;
    private int thicknessMm;
    private BigDecimal materialCost;
    private boolean materialPriceConfigured;
}
