package pl.lucki.furniture_api.domain.board;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode
@Builder(toBuilder = true)
public class BoardDto implements Comparable<BoardDto> {
//todo rozwazyc dodanie cichych parametrow height, width, depth - to moga byc przydatne dane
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

    public BoardDto copy() {
        return this.toBuilder().build();
    }

    @Override
    public int compareTo(BoardDto other) {
        Integer compared = compareString(this.material, other.material);
        if (compared != 0) {
            return compared;
        }

        compared = Integer.compare(this.boardThickness, other.boardThickness);
        if (compared != 0) {
            return compared;
        }

        compared = Boolean.compare(this.varnished, other.varnished);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.color, other.color);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.veneerColor, other.veneerColor);
        if (compared != 0) {
            return compared;
        }

        compared = Integer.compare(this.sideX, other.sideX);
        if (compared != 0) {
            return compared;
        }

        compared = Integer.compare(this.sideY, other.sideY);
        if (compared != 0) {
            return compared;
        }

        compared = Integer.compare(this.veneerX, other.veneerX);
        if (compared != 0) {
            return compared;
        }

        compared = Integer.compare(this.veneerY, other.veneerY);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.boardName, other.boardName);
        return compared;
    }

    private Integer compareString(String el1, String el2) {
        if (el1 == null && el2 != null) {
            return -1;
        }
        if (el1 != null && el2 == null) {
            return 1;
        }
        if (el1 != null) {
            return el1.compareTo(el2);
        }
        return 0;
    }
}
