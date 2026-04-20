package pl.lucki.furniture_api.domain.pricing.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;

/**
 * DTO for price entry data transfer. Used in API responses and internal service communication.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceEntryDto {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String unit;
    private String currency;

    @JsonIgnore
    private String sourceUrl;

    @JsonIgnore
    private String urlSelector;

    @JsonIgnore
    private Boolean isActive;

    /**
     * Creates an empty DTO (used when price not found).
     */
    public static PriceEntryDto empty() {
        return PriceEntryDto.builder().build();
    }

    /**
     * Creates a DTO from entity.
     */
    public static PriceEntryDto fromEntity(PriceEntryEntity entity) {
        if (entity == null) {
            return empty();
        }
        return PriceEntryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getCurrentPrice())
                .unit(entity.getUnit())
                .currency(entity.getCurrency())
                .sourceUrl(entity.getSourceUrl())
                .urlSelector(entity.getUrlSelector())
                .isActive(entity.getIsActive())
                .build();
    }

    /**
     * Checks if this DTO has valid price data.
     */
    public boolean hasPrice() {
        return price != null;
    }

    /**
     * Gets price (alias for backwards compatibility).
     */
    public BigDecimal getPrice() {
        return price;
    }
}
