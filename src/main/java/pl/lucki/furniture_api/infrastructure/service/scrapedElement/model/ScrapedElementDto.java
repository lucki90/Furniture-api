package pl.lucki.furniture_api.infrastructure.service.scrapedElement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScrapedElementDto {

    private String category;
    private String key;
    private String url;
    private String urlSelector;
    private String unit;
    private BigDecimal price;
}
