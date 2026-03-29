package pl.lucki.furniture_api.infrastructure.persistence.entity.material;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;

/**
 * Entity representing a board variant with specific thickness, color, varnish flag and density. Each variant belongs to
 * a material (e.g., CHIPBOARD, MDF) and has its own price.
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

    @Column(name = "color_name", length = 200)
    private String colorName;

    /** Kolor hex do podglądu w UI (Opcja A). Format: #RRGGBB. TODO Option C: dodać thumbnail_url. */
    @Column(name = "color_hex", length = 7)
    private String colorHex;

    @Column(name = "is_varnished", nullable = false)
    @Builder.Default
    private boolean varnished = false;

    @Column(name = "price_entry_id", nullable = false)
    private Long priceEntryId;

    @Column(name = "translation_key", length = 255)
    private String translationKey;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private AppUserEntity createdBy;

}
