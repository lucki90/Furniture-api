package pl.lucki.furniture_api.domain.board;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode
@Builder
public class BoardDto {

    @EqualsAndHashCode.Exclude
    private int quantity;
    private int sideX;
    private int sideY;
    private int boardThickness;
    private int veneerX;
    private int veneerY;
    private String boardName;
    private String color;
    private String veneerColor;
    private String material;
    private boolean varnished;
    private ScrapedElementDto scrapedElement;
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice;
}
