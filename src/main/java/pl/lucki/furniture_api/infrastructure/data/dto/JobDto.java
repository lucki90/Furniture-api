package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode
@SuperBuilder
public abstract class JobDto {
    private String category;
    private String type;
    private ScrapedElementDto scrapedElement;
    @EqualsAndHashCode.Exclude
    private int quantity;
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice;

}
