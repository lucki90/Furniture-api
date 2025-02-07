package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode
@SuperBuilder(toBuilder = true)
public abstract class JobDto implements Comparable<JobDto> {
    private String category;
    private String type;
    private List<String> additionalInfo;
    private ScrapedElementDto scrapedElement;
    @EqualsAndHashCode.Exclude
    private double quantity;
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice;

    public abstract JobDto copy();

    @Override
    public int compareTo(JobDto other) {

        Integer compared = compareString(this.category, other.category);
        if (compared != 0) {
            return compared;
        }

        compared = compareString(this.type, other.type);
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
