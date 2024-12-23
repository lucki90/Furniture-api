package pl.lucki.furniture_api.infrastructure.service.scrapedElement.model;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.data.entity.BaseEntity;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "scraped_element_history")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ScrapedElementHistoryEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private ScrapedElementId scrapedElementId;
    private String url;
    private String unit;
    private BigDecimal price;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> oEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) return false;
        ScrapedElementHistoryEntity that = (ScrapedElementHistoryEntity) o;
        return getScrapedElementId() != null && Objects.equals(getScrapedElementId(), that.getScrapedElementId());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(scrapedElementId);
    }
}
