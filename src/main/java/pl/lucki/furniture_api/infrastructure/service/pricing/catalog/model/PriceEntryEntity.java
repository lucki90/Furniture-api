package pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.data.entity.BaseEntity;

/**
 * Entity representing a price catalog entry. Stores prices for boards, components, and jobs.
 */
@Entity
@Table(name = "price_entry")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PriceEntryEntity extends BaseEntity {

  @EmbeddedId
  private PriceEntryId priceEntryId;

  @Column(name = "price", precision = 12, scale = 2)
  private BigDecimal price;

  @Column(name = "unit", nullable = false, length = 20)
  private String unit;

  @Column(name = "source_url", columnDefinition = "TEXT")
  private String sourceUrl;

  @Column(name = "url_selector", columnDefinition = "TEXT")
  private String urlSelector;

  @Column(name = "is_active")
  private Boolean isActive = true;

  public String getCategory() {
    return priceEntryId != null ? priceEntryId.getCategory() : null;
  }

  public String getVariantKey() {
    return priceEntryId != null ? priceEntryId.getVariantKey() : null;
  }

  @Override
  public final boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null) {
      return false;
    }
    Class<?> oEffectiveClass = o instanceof HibernateProxy
        ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
        : o.getClass();
    Class<?> thisEffectiveClass = this instanceof HibernateProxy
        ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
        : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) {
      return false;
    }
    PriceEntryEntity that = (PriceEntryEntity) o;
    return getPriceEntryId() != null && Objects.equals(getPriceEntryId(), that.getPriceEntryId());
  }

  @Override
  public final int hashCode() {
    return Objects.hash(priceEntryId);
  }
}
