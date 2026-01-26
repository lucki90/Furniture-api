package pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for price entry data transfer. Used in API responses and internal service communication.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceEntryDto {

  private String category;
  private String variantKey;
  private BigDecimal price;
  private String unit;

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
   * Checks if this DTO has valid price data.
   */
  public boolean hasPrice() {
    return price != null;
  }

  /**
   * Creates a DTO from entity.
   */
  public static PriceEntryDto fromEntity(PriceEntryEntity entity) {
    if (entity == null) {
      return empty();
    }
    return PriceEntryDto.builder()
        .category(entity.getCategory())
        .variantKey(entity.getVariantKey())
        .price(entity.getPrice())
        .unit(entity.getUnit())
        .sourceUrl(entity.getSourceUrl())
        .urlSelector(entity.getUrlSelector())
        .isActive(entity.getIsActive())
        .build();
  }
}
