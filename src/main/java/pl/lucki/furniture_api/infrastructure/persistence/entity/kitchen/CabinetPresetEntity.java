package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Preset szafki: konfiguracja z kontraktu projektu bez pozycji i materiałów. Wbudowane należą do użytkownika
 * systemowego i mają klucz tłumaczenia zamiast nazwy.
 */
@Entity
@Table(
        name = "cabinet_preset",
        indexes = @Index(name = "idx_cabinet_preset_owner", columnList = "owner_id, sort_order")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CabinetPresetEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUserEntity owner;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "translation_key", length = 100)
    private String translationKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "kitchen_cabinet_type", nullable = false, length = 60)
    private KitchenCabinetTypeEnum kitchenCabinetType;

    @Column(name = "configuration_json", nullable = false, columnDefinition = "TEXT")
    private String configurationJson;

    @Builder.Default
    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;
}
