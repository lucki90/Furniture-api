package pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Composite primary key for price_entry table.
 */
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PriceEntryId implements Serializable {

  @Column(name = "category", nullable = false, length = 50)
  private String category;

  @Column(name = "variant_key", nullable = false, length = 100)
  private String variantKey;

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PriceEntryId that = (PriceEntryId) o;
    return Objects.equals(category, that.category) && Objects.equals(variantKey, that.variantKey);
  }

  @Override
  public int hashCode() {
    return Objects.hash(category, variantKey);
  }

  @Override
  public String toString() {
    return category + ":" + variantKey;
  }
}
