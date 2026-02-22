package pl.lucki.furniture_api.infrastructure.persistence.entity.config;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

/**
 * Entity representing the gas lift selection matrix. Maps front dimensions (width x height) to the required lift
 * quantity and force. Source: https://www.fermag.pl/dokumenty/images/F/dobor_ilosci_podnosnika_gazowego_nn.pdf
 */
@Entity
@Table(name = "gas_lift_matrix")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GasLiftMatrixEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lift_type", nullable = false, length = 50)
    private String liftType;

    @Column(name = "max_width_mm", nullable = false)
    private Integer maxWidthMm;

    @Column(name = "max_height_mm", nullable = false)
    private Integer maxHeightMm;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "force_newtons")
    private Integer forceNewtons;

    @Column(name = "component_variant_id")
    private Long componentVariantId;

    @Column(name = "is_available", nullable = false)
    private Boolean isAvailable = true;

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
        GasLiftMatrixEntity that = (GasLiftMatrixEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
