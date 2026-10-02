package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStateMachine;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;
import pl.lucki.furniture_api.infrastructure.persistence.converter.ProjectExtraCostItemsConverter;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectExtraCostItem;

/**
 * Entity representing a kitchen project. Contains walls with cabinet placements and calculation results.
 */
@Entity
@Table(
        name = "kitchen_project",
        indexes = {
                @Index(name = "idx_kitchen_project_owner", columnList = "owner_id"),
                @Index(name = "idx_kitchen_project_status", columnList = "status"),
                @Index(name = "idx_kitchen_project_active", columnList = "is_active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenProjectEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private AppUserEntity owner;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    @Builder.Default
    private ProjectStatusEnum status = ProjectStatusEnum.DRAFT;

    @Column(name = "total_cost", precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "total_boards_cost", precision = 12, scale = 2)
    private BigDecimal totalBoardsCost;

    @Column(name = "total_components_cost", precision = 12, scale = 2)
    private BigDecimal totalComponentsCost;

    @Column(name = "total_jobs_cost", precision = 12, scale = 2)
    private BigDecimal totalJobsCost;

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // ============ GLOBAL SETTINGS ============

    /**
     * Wysokosc cokolu w mm. Determinuje typ nozek (100mm -> FEET_100, 150mm -> FEET_150).
     */
    @Column(name = "plinth_height_mm", nullable = false)
    @Builder.Default
    private Integer plinthHeightMm = 100;

    /**
     * Grubosc blatu roboczego w mm. Typowe wartosci: 28, 38, 40, 60.
     */
    @Column(name = "countertop_thickness_mm", nullable = false)
    @Builder.Default
    private Integer countertopThicknessMm = 38;

    /**
     * Wysokosc blendy gornej w mm. 0 = brak blendy. Max 150mm.
     */
    @Column(name = "upper_filler_height_mm", nullable = false)
    @Builder.Default
    private Integer upperFillerHeightMm = 100;

    // ============ ROOM DIMENSIONS (Faza 13.4 — walidacja clearance wyspy) ============

    /**
     * Szerokość pomieszczenia w mm. Opcjonalne — używane do warningu clearance gdy w projekcie jest wyspa i odstęp do
     * ściany &lt; 1067mm (NKBA 42"). null = walidacja pomijana.
     */
    @Column(name = "room_width_mm")
    private Integer roomWidthMm;

    /**
     * Głębokość pomieszczenia w mm. Jak {@code roomWidthMm}.
     */
    @Column(name = "room_depth_mm")
    private Integer roomDepthMm;

    /** Nadpisanie kierunku słoja w projekcie; {@code null} — ustawienie użytkownika. */
    @Enumerated(EnumType.STRING)
    @Column(name = "front_grain_direction", length = 20)
    private FrontGrainDirectionEnum frontGrainDirection;

    @Enumerated(EnumType.STRING)
    @Column(name = "side_grain_direction", length = 20)
    private SideGrainDirectionEnum sideGrainDirection;

    @Enumerated(EnumType.STRING)
    @Column(name = "panel_grain_direction", length = 20)
    private PanelGrainDirectionEnum panelGrainDirection;

    /**
     * Pozycje ceny poza szafkami (dodatki ścian, łączenia blatów) z kalkulacji przy zapisie — wiersze oferty PDF.
     * Projekt zapisany przed tym polem ma pustą listę.
     */
    @Convert(converter = ProjectExtraCostItemsConverter.class)
    @Column(name = "extra_cost_items_json", columnDefinition = "TEXT")
    @Builder.Default
    private List<ProjectExtraCostItem> extraCostItems = new ArrayList<>();

    // ============ DANE KLIENTA ============

    /**
     * Imię/nazwa klienta — używane w ofercie PDF.
     */
    @Column(name = "client_name", length = 255)
    private String clientName;

    /**
     * Telefon klienta.
     */
    @Column(name = "client_phone", length = 50)
    private String clientPhone;

    /**
     * Email klienta.
     */
    @Column(name = "client_email", length = 255)
    private String clientEmail;

    // ============ PRICING / WYCENA ============

    /**
     * Rabat procentowy dla klienta (0–100). Aplikowany po marżach.
     */
    @Column(name = "discount_pct", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal discountPct = BigDecimal.ZERO;

    /**
     * Ręczne nadpisanie ceny końcowej. Gdy ustawione — zastępuje wyliczoną cenę po marżach i rabacie. null = brak
     * nadpisania, używana cena wyliczona.
     */
    @Column(name = "manual_price_override", precision = 12, scale = 2)
    private BigDecimal manualPriceOverride;

    /**
     * Uwagi do oferty widoczne dla klienta.
     */
    @Column(name = "offer_notes", columnDefinition = "TEXT")
    private String offerNotes;

    // ============ WORKFLOW TIMESTAMPS ============

    @Column(name = "offer_sent_at")
    private LocalDateTime offerSentAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "production_started_at")
    private LocalDateTime productionStartedAt;

    @Column(name = "installation_started_at")
    private LocalDateTime installationStartedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    // ============ RELATIONSHIPS ============

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("wallType ASC")
    @Builder.Default
    private Set<KitchenWallEntity> walls = new LinkedHashSet<>();

    // ============ DOMAIN METHODS ============

    /**
     * Zmienia status projektu z walidacja przejscia. Ustawia odpowiedni timestamp przy pierwszym wejsciu w dany
     * status.
     */
    public void changeStatus(ProjectStatusEnum newStatus) {
        ProjectStateMachine.assertTransitionAllowed(this.status, newStatus);

        this.status = newStatus;

        LocalDateTime now = LocalDateTime.now();
        switch (newStatus) {
            case OFFER_SENT -> {
                if (offerSentAt == null) {
                    offerSentAt = now;
                }
            }
            case ACCEPTED -> {
                if (acceptedAt == null) {
                    acceptedAt = now;
                }
            }
            case IN_PRODUCTION -> {
                if (productionStartedAt == null) {
                    productionStartedAt = now;
                }
            }
            case IN_INSTALLATION -> {
                if (installationStartedAt == null) {
                    installationStartedAt = now;
                }
            }
            case COMPLETED -> {
                if (completedAt == null) {
                    completedAt = now;
                }
            }
            case CANCELLED -> {
                if (cancelledAt == null) {
                    cancelledAt = now;
                }
            }
            default -> { /* DRAFT - brak dodatkowego timestampu */ }
        }
    }

    // ============ HELPER METHODS ============

    public void addWall(KitchenWallEntity wall) {
        walls.add(wall);
        wall.setProject(this);
    }

    public void removeWall(KitchenWallEntity wall) {
        walls.remove(wall);
        wall.setProject(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy oProxy
                ? oProxy.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        KitchenProjectEntity that = (KitchenProjectEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
