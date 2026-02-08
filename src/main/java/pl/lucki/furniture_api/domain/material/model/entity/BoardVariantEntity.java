package pl.lucki.furniture_api.domain.material.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import pl.lucki.furniture_api.domain.user.model.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.data.entity.BaseEntity;

/**
 * Entity representing a board variant with specific thickness, color, varnish flag and density.
 * Each variant belongs to a material (e.g., CHIPBOARD, MDF) and has its own price.
 */
@Entity
@Table(
    name = "board_variant",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_board_variant",
        columnNames = {
            "material_id",
            "thickness_mm",
            "color_code",
            "is_varnished",
            "created_by"
        }
    ),
    indexes = {
        @Index(name = "idx_board_variant_material", columnList = "material_id"),
        @Index(name = "idx_board_variant_lookup", columnList = "material_id, thickness_mm, color_code, is_varnished"),
        @Index(name = "idx_board_variant_price", columnList = "price_entry_id"),
        @Index(name = "idx_board_variant_active", columnList = "is_active")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardVariantEntity extends BaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "material_id", nullable = false)
  private MaterialEntity material;

  @Column(name = "thickness_mm", nullable = false)
  private Integer thicknessMm;

  @Column(name = "color_code", nullable = false, length = 100)
  private String colorCode;

  @Column(name = "is_varnished", nullable = false)
  private boolean varnished = false;

  @Column(name = "density_kg_dm3", precision = 6, scale = 4)
  private BigDecimal densityKgDm3;

  @Column(name = "price_entry_id", nullable = false)
  private Long priceEntryId;

  @Column(name = "translation_key", length = 255)
  private String translationKey;

  @Column(name = "is_active", nullable = false)
  private boolean active = true;

  @ManyToOne
  @JoinColumn(name = "created_by")
  private AppUserEntity createdBy;

}
