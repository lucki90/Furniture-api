package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.domain.document.pdf.OfferCabinetItem;
import pl.lucki.furniture_api.domain.document.pdf.OfferContext;
import pl.lucki.furniture_api.domain.document.pdf.OfferOptionsRequest;
import pl.lucki.furniture_api.domain.document.pdf.OfferPdfService;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Calculates full pricing breakdown for a kitchen project. Applies per-category markups (from user settings) then
 * project-level discount and optional manual override.
 * <p>
 * Flow: boardsNet × (1 + markupMaterials%) + componentsNet × (1 + markupComponents%) + jobsNet × (1 + markupJobs%) →
 * subtotal → subtotal × (1 - discountPct%) → afterDiscount → manualOverride ?? afterDiscount = finalPrice
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectPricingService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final KitchenProjectRepository projectRepository;
    private final UserSettingsService userSettingsService;
    private final OfferPdfService offerPdfService;
    private final CurrentUserProvider currentUserProvider;

    /**
     * Returns full pricing breakdown for a project. Loads project costs from DB, reads markup settings from user
     * settings, calculates breakdown.
     */
    public PricingBreakdownResponse getBreakdown(Long projectId) {
        return getBreakdown(projectId, currentUserProvider.getCurrentUserId());
    }

    public PricingBreakdownResponse getBreakdown(Long projectId, Long userId) {
        KitchenProjectEntity project = loadProject(projectId, userId);
        UserSettingsEntity settings = userSettingsService.getSettingsEntity(userId);

        BigDecimal boardsNet = nullSafe(project.getTotalBoardsCost());
        BigDecimal componentsNet = nullSafe(project.getTotalComponentsCost());
        BigDecimal jobsNet = nullSafe(project.getTotalJobsCost());

        BigDecimal markupMat = nullSafe(settings.getMarkupMaterialsPct());
        BigDecimal markupComp = nullSafe(settings.getMarkupComponentsPct());
        BigDecimal markupJobs = nullSafe(settings.getMarkupJobsPct());

        BigDecimal boardsMarkup = calculateMarkupAmount(boardsNet, markupMat);
        BigDecimal componentsMarkup = calculateMarkupAmount(componentsNet, markupComp);
        BigDecimal jobsMarkup = calculateMarkupAmount(jobsNet, markupJobs);

        BigDecimal boardsTotal = boardsNet.add(boardsMarkup);
        BigDecimal componentsTotal = componentsNet.add(componentsMarkup);
        BigDecimal jobsTotal = jobsNet.add(jobsMarkup);

        BigDecimal subtotal = boardsTotal.add(componentsTotal).add(jobsTotal);
        BigDecimal discountPct = nullSafe(project.getDiscountPct());
        BigDecimal discountAmt = calculateMarkupAmount(subtotal, discountPct);
        BigDecimal afterDiscount = subtotal.subtract(discountAmt);

        BigDecimal manualOverride = project.getManualPriceOverride();
        BigDecimal finalPrice = manualOverride != null ? manualOverride : afterDiscount;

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
     * Updates project-level pricing settings: discount, manual override, offer notes. Returns updated breakdown.
     */
    @Transactional
    public PricingBreakdownResponse updatePricingSettings(Long projectId, UpdateProjectPricingRequest request) {
        return updatePricingSettings(projectId, request, currentUserProvider.getCurrentUserId());
    }

    @Transactional
    public PricingBreakdownResponse updatePricingSettings(
            Long projectId,
            UpdateProjectPricingRequest request,
            Long userId) {
        KitchenProjectEntity project = loadProject(projectId, userId);

        project.setDiscountPct(request.getDiscountPct());
        project.setManualPriceOverride(request.getManualPriceOverride()); // null clears override
        project.setOfferNotes(request.getOfferNotes());

        projectRepository.save(project);
        log.info("Updated pricing settings for project {}: discount={}%, override={}, notes={}",
                projectId, request.getDiscountPct(), request.getManualPriceOverride(),
                request.getOfferNotes() != null ? "set" : "null");

        return getBreakdown(projectId, userId);
    }

    /**
     * Generates a PDF offer document for the given project. Loads current pricing breakdown and delegates rendering to
     * OfferPdfService.
     *
     * @param projectId project to generate offer for
     * @return raw PDF bytes
     */
    public byte[] generateOfferPdf(Long projectId, OfferOptionsRequest options) {
        return generateOfferPdfDocument(projectId, currentUserProvider.getCurrentUserId(), options).pdfBytes();
    }

    public ProjectOfferPdfDocument generateOfferPdfDocument(Long projectId, Long userId, OfferOptionsRequest options) {
        OfferOptionsRequest opts = options != null ? options : OfferOptionsRequest.builder().build();

        // Load project with walls+cabinets for the cabinet list
        KitchenProjectEntity project = projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(projectId, userId)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.not.found",
                        "Project not found or access denied: projectId=" + projectId + ", ownerId=" + userId));

        PricingBreakdownResponse breakdown = getBreakdown(projectId, userId);
        UserSettingsEntity settings = userSettingsService.getSettingsEntity(userId);

        // Build cabinet list for the offer
        List<OfferCabinetItem> cabinetItems = buildCabinetItems(project);

        OfferContext ctx = OfferContext.builder()
                .projectName(project.getName())
                .projectDescription(project.getDescription())
                .clientName(project.getClientName())
                .clientPhone(project.getClientPhone())
                .clientEmail(project.getClientEmail())
                .companyLogoBytes(settings.getCompanyLogo())
                .companyName(settings.getCompanyName())
                .companyAddress(settings.getCompanyAddress())
                .companyPhone(settings.getCompanyPhone())
                .companyEmail(settings.getCompanyEmail())
                .offerValidityDays(settings.getOfferValidityDays() != null ? settings.getOfferValidityDays() : 14)
                .cabinets(cabinetItems)
                .showCostDetails(opts.isShowCostDetails())
                .frontDescription(opts.getFrontDescription())
                .countertopDescription(opts.getCountertopDescription())
                .hardwareDescription(opts.getHardwareDescription())
                .pricing(breakdown)
                .build();

        log.info("Generating offer PDF for project {}|name={}|cabinets={}|finalPrice={}|showCostDetails={}",
                projectId, project.getName(), cabinetItems.size(), breakdown.getFinalPrice(), opts.isShowCostDetails());
        return new ProjectOfferPdfDocument(project.getName(), offerPdfService.generate(ctx));
    }

    private List<OfferCabinetItem> buildCabinetItems(KitchenProjectEntity project) {
        List<OfferCabinetItem> items = new ArrayList<>();
        for (KitchenWallEntity wall : project.getWalls()) {
            for (KitchenCabinetPlacementEntity cab : wall.getCabinetPlacements()) {
                KitchenCabinetTypeEnum type = cab.getCabinetType();
                int widthCm = (int) Math.round(cab.getWidthMm() / 10.0);
                String displayName = (type != null ? type.getClientDisplayName() : "Szafka")
                        + " " + widthCm + "cm";
                String zone = resolveZone(type);
                BigDecimal unitPrice = cab.getTotalCost(); // net cost per cabinet
                items.add(new OfferCabinetItem(displayName, 1, zone, unitPrice));
            }
        }
        return items;
    }

    /**
     * Determines the visual zone for an OfferCabinetItem ("BASE" | "UPPER" | "FULL").
     */
    private String resolveZone(KitchenCabinetTypeEnum type) {
        if (type == null) {
            return "BASE";
        }
        if (type.isUpperCabinet()) {
            return "UPPER";
        }
        if (type.isTallCabinet() || type == KitchenCabinetTypeEnum.BASE_FRIDGE
                || type == KitchenCabinetTypeEnum.BASE_FRIDGE_FREESTANDING) {
            return "FULL";
        }
        return "BASE";
    }

    /**
     * Returns the project name for use in the PDF filename. Public so KitchenController can call it.
     */
    public String getProjectName(Long projectId) {
        return getProjectName(projectId, currentUserProvider.getCurrentUserId());
    }

    public String getProjectName(Long projectId, Long userId) {
        return loadProject(projectId, userId).getName();
    }

    public record ProjectOfferPdfDocument(String projectName, byte[] pdfBytes) {

    }

    // ── private helpers ───────────────────────────────────────────────────────

    private KitchenProjectEntity loadProject(Long projectId, Long ownerId) {
        return projectRepository.findByIdAndOwnerIdAndIsActiveTrue(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.not.found",
                        "Project not found or access denied: projectId=" + projectId + ", ownerId=" + ownerId));
    }

    /**
     * Oblicza kwotę narzutu: value * pct / 100, zaokrągloną do 2 miejsc po przecinku.
     */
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
