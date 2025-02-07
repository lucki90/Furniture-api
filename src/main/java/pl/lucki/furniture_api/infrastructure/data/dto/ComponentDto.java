package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode
@SuperBuilder(toBuilder = true)
public abstract class ComponentDto implements Comparable<ComponentDto> {
    private String category;
    private String model;
    private String info;
    private ScrapedElementDto scrapedElement;
    private List<String> additionalInfo;
    @EqualsAndHashCode.Exclude
    private double quantity;
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice;

    public abstract ComponentDto copy();

    @Override
    public int compareTo(ComponentDto other) {

        Integer compared = compareString(this.category, other.category);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.model, other.model);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.info, other.info);
        if (compared != 0) {
            return compared;
        }

        return compareLists(other.additionalInfo, compared);
    }

    private Integer compareLists(List<String> otherList, Integer compared) {
        if (this.additionalInfo == null && otherList != null) {
            return -1;
        }
        if (this.additionalInfo != null && otherList == null) {
            return 1;
        }
        if (this.additionalInfo != null) {
            int sizeComparison = Integer.compare(this.additionalInfo.size(), otherList.size());
            if (sizeComparison != 0) {
                return sizeComparison;
            }
            for (int i = 0; i < this.additionalInfo.size(); i++) {
                compared = this.additionalInfo.get(i).compareTo(otherList.get(i));
                if (compared != 0) {
                    return compared;
                }
            }
        }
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
