package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Calculates full pricing breakdown for a kitchen project.
 * Applies per-category markups (from user settings) then project-level discount and optional manual override.
 *
 * Flow: boardsNet × (1 + markupMaterials%) + componentsNet × (1 + markupComponents%) + jobsNet × (1 + markupJobs%)
 *       → subtotal → subtotal × (1 - discountPct%) → afterDiscount → manualOverride ?? afterDiscount = finalPrice
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectPricingService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final Long CURRENT_USER_ID = 1L; // TODO: replace with SecurityContext when auth is added

    private final KitchenProjectRepository projectRepository;
    private final UserSettingsService userSettingsService;

    /**
     * Returns full pricing breakdown for a project.
     * Loads project costs from DB, reads markup settings from user settings, calculates breakdown.
     */
    public PricingBreakdownResponse getBreakdown(Long projectId) {
        KitchenProjectEntity project = loadProject(projectId);
        UserSettingsEntity settings = userSettingsService.getSettingsEntity(CURRENT_USER_ID);

        BigDecimal boardsNet      = nullSafe(project.getTotalBoardsCost());
        BigDecimal componentsNet  = nullSafe(project.getTotalComponentsCost());
        BigDecimal jobsNet        = nullSafe(project.getTotalJobsCost());

        BigDecimal markupMat  = nullSafe(settings.getMarkupMaterialsPct());
        BigDecimal markupComp = nullSafe(settings.getMarkupComponentsPct());
        BigDecimal markupJobs = nullSafe(settings.getMarkupJobsPct());

        BigDecimal boardsMarkup     = calculateMarkupAmount(boardsNet, markupMat);
        BigDecimal componentsMarkup = calculateMarkupAmount(componentsNet, markupComp);
        BigDecimal jobsMarkup       = calculateMarkupAmount(jobsNet, markupJobs);

        BigDecimal boardsTotal     = boardsNet.add(boardsMarkup);
        BigDecimal componentsTotal = componentsNet.add(componentsMarkup);
        BigDecimal jobsTotal       = jobsNet.add(jobsMarkup);

        BigDecimal subtotal     = boardsTotal.add(componentsTotal).add(jobsTotal);
        BigDecimal discountPct  = nullSafe(project.getDiscountPct());
        BigDecimal discountAmt  = calculateMarkupAmount(subtotal, discountPct);
        BigDecimal afterDiscount = subtotal.subtract(discountAmt);

        BigDecimal manualOverride = project.getManualPriceOverride();
        BigDecimal finalPrice     = manualOverride != null ? manualOverride : afterDiscount;

        return PricingBreakdownResponse.builder()
                .boardsNet(boardsNet)
                .markupMaterialsPct(markupMat)
                .boardsMarkupAmount(boardsMarkup)
                .boardsTotal(boardsTotal)
                .componentsNet(componentsNet)
                .markupComponentsPct(markupComp)
                .componentsMarkupAmount(componentsMarkup)
                .componentsTotal(componentsTotal)
                .jobsNet(jobsNet)
                .markupJobsPct(markupJobs)
                .jobsMarkupAmount(jobsMarkup)
                .jobsTotal(jobsTotal)
                .subtotal(subtotal)
                .discountPct(discountPct)
                .discountAmount(discountAmt)
                .afterDiscount(afterDiscount)
                .manualPriceOverride(manualOverride)
                .finalPrice(finalPrice)
                .offerNotes(project.getOfferNotes())
                .build();
    }

    /**
     * Updates project-level pricing settings: discount, manual override, offer notes.
     * Returns updated breakdown.
     */
    @Transactional
    public PricingBreakdownResponse updatePricingSettings(Long projectId, UpdateProjectPricingRequest request) {
        KitchenProjectEntity project = loadProject(projectId);

        project.setDiscountPct(request.getDiscountPct());
        project.setManualPriceOverride(request.getManualPriceOverride()); // null clears override
        project.setOfferNotes(request.getOfferNotes());

        projectRepository.save(project);
        log.info("Updated pricing settings for project {}: discount={}%, override={}, notes={}",
                projectId, request.getDiscountPct(), request.getManualPriceOverride(),
                request.getOfferNotes() != null ? "set" : "null");

        return getBreakdown(projectId);
    }

    // ── private helpers ───────────────────────────────────────────────────────

    private KitchenProjectEntity loadProject(Long projectId) {
        return projectRepository.findById(projectId)
                .filter(p -> Boolean.TRUE.equals(p.getIsActive()))
                .orElseThrow(() -> new KitchenLayoutException("Project not found: " + projectId));
    }

    /** Oblicza kwotę narzutu: value * pct / 100, zaokrągloną do 2 miejsc po przecinku. */
    private BigDecimal calculateMarkupAmount(BigDecimal value, BigDecimal pct) {
        if (value.compareTo(BigDecimal.ZERO) == 0 || pct.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        }
        return value.multiply(pct)
                .divide(BigDecimal.valueOf(100), SCALE, ROUNDING);
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
