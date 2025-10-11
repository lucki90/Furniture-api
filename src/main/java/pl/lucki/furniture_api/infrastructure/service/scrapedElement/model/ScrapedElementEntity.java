package pl.lucki.furniture_api.infrastructure.service.scrapedElement.model;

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

@Entity
@Table(name = "scraped_element")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ScrapedElementEntity extends BaseEntity {

  @EmbeddedId
  private ScrapedElementId scrapedElementId;
  private String url;
  private String urlSelector;
  private String unit;
  private BigDecimal price;

  @Override
  public final boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null) {
      return false;
    }
    Class<?> oEffectiveClass =
        o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
            : o.getClass();
    Class<?> thisEffectiveClass =
        this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
            : this.getClass();
    if (thisEffectiveClass != oEffectiveClass) {
      return false;
    }
    ScrapedElementEntity that = (ScrapedElementEntity) o;
    return getScrapedElementId() != null && Objects.equals(getScrapedElementId(), that.getScrapedElementId());
  }

  @Override
  public final int hashCode() {
    return Objects.hash(scrapedElementId);
  }
}
