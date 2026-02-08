package pl.lucki.furniture_api.domain.material.model.entity;

import jakarta.persistence.*;
import lombok.*;
import pl.lucki.furniture_api.infrastructure.data.entity.BaseEntity;

@Entity
@Table(
    name = "material_type",
    indexes = {
        @Index(name = "idx_material_type_code", columnList = "code"),
        @Index(name = "idx_material_type_active", columnList = "is_active")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialTypeEntity extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 50)
  private String code;

  @Column(name = "translation_key", nullable = false, length = 255)
  private String translationKey;

  @Column(name = "is_active", nullable = false)
  private boolean active = true;

}
