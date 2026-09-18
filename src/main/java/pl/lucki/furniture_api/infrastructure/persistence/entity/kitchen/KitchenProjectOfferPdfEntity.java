package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;

/**
 * Aktualny zapisany snapshot oferty PDF dla projektu kuchni.
 */
@Entity
@Table(
        name = "kitchen_project_offer_pdf",
        indexes = {
                @Index(name = "idx_project_offer_pdf_project", columnList = "project_id"),
                @Index(name = "idx_project_offer_pdf_generated_at", columnList = "generated_at")
        },
        uniqueConstraints = @UniqueConstraint(name = "uk_project_offer_pdf_project", columnNames = "project_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenProjectOfferPdfEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private KitchenProjectEntity project;

    @Column(name = "filename", nullable = false, length = 255)
    private String filename;

    @Column(name = "content_type", nullable = false, length = 100)
    @Builder.Default
    private String contentType = "application/pdf";

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Column(name = "pdf_bytes", nullable = false, columnDefinition = "BYTEA")
    private byte[] pdfBytes;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;
}
