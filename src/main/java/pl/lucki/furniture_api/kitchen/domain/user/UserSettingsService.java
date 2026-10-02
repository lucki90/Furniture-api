package pl.lucki.furniture_api.kitchen.domain.user;

import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

/**
 * Service for managing per-user global settings (default kitchen dimensions). User identity resolved from
 * SecurityContext via {@link CurrentUserProvider}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSettingsService {

    /**
     * Max allowed logo size in bytes (500 KB).
     */
    private static final int MAX_LOGO_SIZE_BYTES = 512_000;
    private final CurrentUserProvider currentUserProvider;
    private final UserSettingsRepository userSettingsRepository;

    /**
     * Returns settings for the current user. If no row exists yet (lazy init), creates one with default values.
     */
    @Transactional
    public UserSettingsResponse getSettings() {
        UserSettingsEntity entity = findOrCreateSettings(currentUserProvider.getCurrentUserId());
        return toResponse(entity);
    }

    @Transactional
    public UserSettingsResponse getSettings(Long userId) {
        UserSettingsEntity entity = findOrCreateSettings(userId);
        return toResponse(entity);
    }

    /**
     * Returns per-user configurable technical dimensions for cabinet calculations. Falls back to
     * {@link UserDimensionSettings#defaults()} if no record exists.
     */
    @Transactional
    public UserDimensionSettings getDimensionSettings() {
        UserSettingsEntity entity = findOrCreateSettings(currentUserProvider.getCurrentUserId());
        return toDimensionSettings(entity);
    }

    /**
     * Returns per-user configurable technical dimensions by userId.
     */
    @Transactional
    public UserDimensionSettings getDimensionSettings(Long userId) {
        UserSettingsEntity entity = findOrCreateSettings(userId);
        return toDimensionSettings(entity);
    }

    /**
     * Returns the raw settings entity for the current user (for internal service use). If no row exists yet, creates
     * one with default values.
     */
    @Transactional
    public UserSettingsEntity getSettingsEntity(Long userId) {
        return findOrCreateSettings(userId);
    }

    /**
     * Updates settings for the current user and returns the updated values.
     */
    @Transactional
    public UserSettingsResponse updateSettings(UpdateUserSettingsRequest request) {
        Long userId = currentUserProvider.getCurrentUserId();
        return updateSettingsInternal(request, userId);
    }

    @Transactional
    public UserSettingsResponse updateSettings(UpdateUserSettingsRequest request, Long userId) {
        return updateSettingsInternal(request, userId);
    }

    // ── Logo firmy ────────────────────────────────────────────────────────────

    private UserSettingsResponse updateSettingsInternal(UpdateUserSettingsRequest request, Long userId) {
        log.info("Updating user settings for userId={}: plinth={}mm, countertop={}mm, filler={}mm, distFromWall={}mm",
                userId,
                request.getDefaultPlinthHeightMm(),
                request.getDefaultCountertopThicknessMm(),
                request.getDefaultUpperFillerHeightMm(),
                request.getDefaultDistanceFromWallMm());

        UserSettingsEntity entity = findOrCreateSettings(userId);
        entity.setDefaultPlinthHeightMm(request.getDefaultPlinthHeightMm());
        entity.setDefaultCountertopThicknessMm(request.getDefaultCountertopThicknessMm());
        entity.setDefaultUpperFillerHeightMm(request.getDefaultUpperFillerHeightMm());
        entity.setDefaultDistanceFromWallMm(request.getDefaultDistanceFromWallMm());
        entity.setDefaultPlinthSetbackMm(request.getDefaultPlinthSetbackMm());
        entity.setDefaultFillerWidthMm(request.getDefaultFillerWidthMm());
        entity.setDefaultFrontGapMm(request.getDefaultFrontGapMm());
        entity.setDefaultSupportHeightReductionMm(request.getDefaultSupportHeightReductionMm());
        // Techniczne wymiary szafek
        entity.setHdfThicknessMm(request.getHdfThicknessMm());
        entity.setHdfGrooveDistanceMm(request.getHdfGrooveDistanceMm());
        entity.setHdfGrooveDepthMm(request.getHdfGrooveDepthMm());
        entity.setHdfBorderDistanceMm(request.getHdfBorderDistanceMm());
        entity.setFrontShiftMm(request.getFrontShiftMm());
        entity.setExtendedFrontMm(request.getExtendedFrontMm());
        entity.setVeneerMm(request.getVeneerMm());
        entity.setSpaceBetweenSideAndFrontMm(request.getSpaceBetweenSideAndFrontMm());
        entity.setSpaceBetweenWreathAndFrontMm(request.getSpaceBetweenWreathAndFrontMm());
        entity.setVerticallySpaceBetweenTwoFrontsMm(request.getVerticallySpaceBetweenTwoFrontsMm());
        entity.setHorizontallySpaceBetweenTwoFrontsMm(request.getHorizontallySpaceBetweenTwoFrontsMm());
        entity.setShelfCutoutWidthMm(request.getShelfCutoutWidthMm());
        entity.setShelfCutoutDepthMm(request.getShelfCutoutDepthMm());
        entity.setBallSlideSevrollDrawerThicknessMm(request.getBallSlideSevrollDrawerThicknessMm());
        // antaroTandemboxDrawerThicknessMm jest stałą właściwością systemu — nie modyfikujemy
        // Ustawienia kalkulacji odpadu i kierunku słoi
        entity.setWasteChipboardEnabled(request.getWasteChipboardEnabled());
        entity.setWasteHdfEnabled(request.getWasteHdfEnabled());
        entity.setWasteMdfEnabled(request.getWasteMdfEnabled());
        entity.setGrainContinuityEnabled(request.getGrainContinuityEnabled());
        // Parametry rozkroju gilotynowego
        entity.setCuttingKerfMm(request.getCuttingKerfMm());
        entity.setCuttingOptimizationPriority(request.getCuttingOptimizationPriority());
        // Łączenie blatów — starszy klient bez pól nie zmienia zapisanych wartości
        if (request.getCountertopLyzwaRecessMm() != null) {
            entity.setCountertopLyzwaRecessMm(request.getCountertopLyzwaRecessMm());
        }
        if (request.getCountertopCutAllowanceMm() != null) {
            entity.setCountertopCutAllowanceMm(request.getCountertopCutAllowanceMm());
        }
        // Kierunek słoja — starszy klient bez pól nie zmienia zapisanych wartości
        if (request.getFrontGrainDirection() != null) {
            entity.setFrontGrainDirection(request.getFrontGrainDirection());
        }
        if (request.getSideGrainDirection() != null) {
            entity.setSideGrainDirection(request.getSideGrainDirection());
        }
        if (request.getPanelGrainDirection() != null) {
            entity.setPanelGrainDirection(request.getPanelGrainDirection());
        }
        // Marże i rabaty
        entity.setMarkupMaterialsPct(request.getMarkupMaterialsPct());
        entity.setMarkupComponentsPct(request.getMarkupComponentsPct());
        entity.setMarkupJobsPct(request.getMarkupJobsPct());
        entity.setDefaultDiscountPct(request.getDefaultDiscountPct());
        // Domyślne materiały i kolory płyt
        entity.setDefaultBoxMaterial(request.getDefaultBoxMaterial());
        entity.setDefaultBoxBoardThickness(request.getDefaultBoxBoardThickness());
        entity.setDefaultBoxColor(request.getDefaultBoxColor());
        entity.setDefaultFrontMaterial(request.getDefaultFrontMaterial());
        entity.setDefaultFrontBoardThickness(request.getDefaultFrontBoardThickness());
        entity.setDefaultFrontColor(request.getDefaultFrontColor());
        entity.setDefaultBackMaterial(request.getDefaultBackMaterial());
        entity.setDefaultBackBoardThickness(request.getDefaultBackBoardThickness());
        entity.setDefaultSheetSizeMode(request.getDefaultSheetSizeMode());
        entity.setDefaultVarnishedFront(Boolean.TRUE.equals(request.getDefaultVarnishedFront()));
        entity.setDefaultMaterialPresetCode(request.getDefaultMaterialPresetCode());
        // Dane firmy
        entity.setCompanyName(request.getCompanyName());
        entity.setCompanyAddress(request.getCompanyAddress());
        entity.setCompanyPhone(request.getCompanyPhone());
        entity.setCompanyEmail(request.getCompanyEmail());
        entity.setOfferValidityDays(request.getOfferValidityDays());

        UserSettingsEntity saved = userSettingsRepository.save(entity);
        return toResponse(saved);
    }

    /**
     * Saves a logo for the current user.
     *
     * @param bytes       raw image bytes (PNG or JPEG)
     * @param contentType MIME type, must be "image/png" or "image/jpeg"
     * @throws FileValidationException if type is invalid or file exceeds 500 KB
     */
    @Transactional
    public void uploadLogo(byte[] bytes, String contentType) {
        uploadLogoInternal(bytes, contentType, currentUserProvider.getCurrentUserId());
    }

    @Transactional
    public void uploadLogo(byte[] bytes, String contentType, Long userId) {
        uploadLogoInternal(bytes, contentType, userId);
    }

    private void uploadLogoInternal(byte[] bytes, String contentType, Long userId) {
        if (!"image/png".equals(contentType) && !"image/jpeg".equals(contentType)) {
            throw new FileValidationException(
                    "ex.file.type.not.allowed",
                    "Logo upload rejected: unsupported contentType=" + contentType,
                    Map.of("contentType", String.valueOf(contentType)));
        }
        if (bytes.length > MAX_LOGO_SIZE_BYTES) {
            throw new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    "Logo upload rejected: file too large, bytes=" + bytes.length,
                    Map.of(
                            "actualSize", String.valueOf(bytes.length),
                            "maxSize", String.valueOf(MAX_LOGO_SIZE_BYTES)));
        }
        UserSettingsEntity entity = findOrCreateSettings(userId);
        entity.setCompanyLogo(bytes);
        entity.setCompanyLogoContentType(contentType);
        userSettingsRepository.save(entity);
        log.info("Logo uploaded for userId={} ({} bytes, {})", userId, bytes.length, contentType);
    }

    /**
     * Removes the logo for the current user (sets both columns to null).
     */
    @Transactional
    public void deleteLogo() {
        deleteLogoInternal(currentUserProvider.getCurrentUserId());
    }

    @Transactional
    public void deleteLogo(Long userId) {
        deleteLogoInternal(userId);
    }

    private void deleteLogoInternal(Long userId) {
        UserSettingsEntity entity = findOrCreateSettings(userId);
        entity.setCompanyLogo(null);
        entity.setCompanyLogoContentType(null);
        userSettingsRepository.save(entity);
        log.info("Logo deleted for userId={}", userId);
    }

    /**
     * Returns logo bytes + content-type for the current user, or null if no logo.
     */
    @Transactional(readOnly = true)
    public LogoData getLogoData() {
        return getLogoDataInternal(currentUserProvider.getCurrentUserId());
    }

    @Transactional(readOnly = true)
    public LogoData getLogoData(Long userId) {
        return getLogoDataInternal(userId);
    }

    private LogoData getLogoDataInternal(Long userId) {
        UserSettingsEntity entity = findOrCreateSettings(userId);
        if (entity.getCompanyLogo() == null || entity.getCompanyLogo().length == 0) {
            return null;
        }
        return new LogoData(entity.getCompanyLogo(), entity.getCompanyLogoContentType());
    }

    private UserSettingsEntity findOrCreateSettings(Long userId) {
        return userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("No settings found for userId={}, creating defaults", userId);
                    UserSettingsEntity defaults = UserSettingsEntity.builder()
                            .userId(userId)
                            .defaultPlinthHeightMm(100)
                            .defaultCountertopThicknessMm(38)
                            .defaultUpperFillerHeightMm(100)
                            .defaultMaterialPresetCode("WHITE_STANDARD")
                            .build();
                    return userSettingsRepository.save(defaults);
                });
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private UserDimensionSettings toDimensionSettings(UserSettingsEntity entity) {
        return UserDimensionSettings.builder()
                .hdfThicknessMm(entity.getHdfThicknessMm())
                .hdfGrooveDistanceMm(entity.getHdfGrooveDistanceMm())
                .hdfGrooveDepthMm(entity.getHdfGrooveDepthMm())
                .hdfBorderDistanceMm(entity.getHdfBorderDistanceMm())
                .frontShiftMm(entity.getFrontShiftMm())
                .extendedFrontMm(entity.getExtendedFrontMm())
                .veneerMm(entity.getVeneerMm())
                .spaceBetweenSideAndFrontMm(entity.getSpaceBetweenSideAndFrontMm())
                .spaceBetweenWreathAndFrontMm(entity.getSpaceBetweenWreathAndFrontMm())
                .verticallySpaceBetweenTwoFrontsMm(entity.getVerticallySpaceBetweenTwoFrontsMm())
                .horizontallySpaceBetweenTwoFrontsMm(entity.getHorizontallySpaceBetweenTwoFrontsMm())
                .shelfCutoutWidthMm(entity.getShelfCutoutWidthMm())
                .shelfCutoutDepthMm(entity.getShelfCutoutDepthMm())
                .antaroTandemboxDrawerThicknessMm(entity.getAntaroTandemboxDrawerThicknessMm())
                .ballSlideSevrollDrawerThicknessMm(entity.getBallSlideSevrollDrawerThicknessMm())
                .build();
    }

    private UserSettingsResponse toResponse(UserSettingsEntity entity) {
        return UserSettingsResponse.builder()
                .defaultPlinthHeightMm(entity.getDefaultPlinthHeightMm())
                .defaultCountertopThicknessMm(entity.getDefaultCountertopThicknessMm())
                .defaultUpperFillerHeightMm(entity.getDefaultUpperFillerHeightMm())
                .defaultDistanceFromWallMm(entity.getDefaultDistanceFromWallMm())
                .defaultPlinthSetbackMm(entity.getDefaultPlinthSetbackMm())
                .defaultFillerWidthMm(entity.getDefaultFillerWidthMm())
                .defaultFrontGapMm(entity.getDefaultFrontGapMm())
                .defaultSupportHeightReductionMm(entity.getDefaultSupportHeightReductionMm())
                // Techniczne wymiary szafek
                .hdfThicknessMm(entity.getHdfThicknessMm())
                .hdfGrooveDistanceMm(entity.getHdfGrooveDistanceMm())
                .hdfGrooveDepthMm(entity.getHdfGrooveDepthMm())
                .hdfBorderDistanceMm(entity.getHdfBorderDistanceMm())
                .frontShiftMm(entity.getFrontShiftMm())
                .extendedFrontMm(entity.getExtendedFrontMm())
                .veneerMm(entity.getVeneerMm())
                .spaceBetweenSideAndFrontMm(entity.getSpaceBetweenSideAndFrontMm())
                .spaceBetweenWreathAndFrontMm(entity.getSpaceBetweenWreathAndFrontMm())
                .verticallySpaceBetweenTwoFrontsMm(entity.getVerticallySpaceBetweenTwoFrontsMm())
                .horizontallySpaceBetweenTwoFrontsMm(entity.getHorizontallySpaceBetweenTwoFrontsMm())
                .shelfCutoutWidthMm(entity.getShelfCutoutWidthMm())
                .shelfCutoutDepthMm(entity.getShelfCutoutDepthMm())
                .antaroTandemboxDrawerThicknessMm(entity.getAntaroTandemboxDrawerThicknessMm())
                .ballSlideSevrollDrawerThicknessMm(entity.getBallSlideSevrollDrawerThicknessMm())
                // Kalkulacja odpadu i kierunek słoi
                .wasteChipboardEnabled(entity.getWasteChipboardEnabled())
                .wasteHdfEnabled(entity.getWasteHdfEnabled())
                .wasteMdfEnabled(entity.getWasteMdfEnabled())
                .grainContinuityEnabled(entity.getGrainContinuityEnabled())
                // Parametry rozkroju gilotynowego
                .cuttingKerfMm(entity.getCuttingKerfMm())
                .cuttingOptimizationPriority(entity.getCuttingOptimizationPriority())
                // Łączenie blatów
                .countertopLyzwaRecessMm(entity.getCountertopLyzwaRecessMm())
                .countertopCutAllowanceMm(entity.getCountertopCutAllowanceMm())
                // Kierunek słoja
                .frontGrainDirection(entity.getFrontGrainDirection())
                .sideGrainDirection(entity.getSideGrainDirection())
                .panelGrainDirection(entity.getPanelGrainDirection())
                // Marże i rabaty
                .markupMaterialsPct(entity.getMarkupMaterialsPct())
                .markupComponentsPct(entity.getMarkupComponentsPct())
                .markupJobsPct(entity.getMarkupJobsPct())
                .defaultDiscountPct(entity.getDefaultDiscountPct())
                // Domyślne materiały i kolory płyt
                .defaultBoxMaterial(entity.getDefaultBoxMaterial())
                .defaultBoxBoardThickness(entity.getDefaultBoxBoardThickness())
                .defaultBoxColor(entity.getDefaultBoxColor())
                .defaultFrontMaterial(entity.getDefaultFrontMaterial())
                .defaultFrontBoardThickness(entity.getDefaultFrontBoardThickness())
                .defaultFrontColor(entity.getDefaultFrontColor())
                .defaultBackMaterial(entity.getDefaultBackMaterial())
                .defaultBackBoardThickness(entity.getDefaultBackBoardThickness())
                .defaultSheetSizeMode(entity.getDefaultSheetSizeMode())
                .defaultVarnishedFront(entity.getDefaultVarnishedFront())
                .defaultMaterialPresetCode(entity.getDefaultMaterialPresetCode())
                // Dane firmy
                .companyName(entity.getCompanyName())
                .companyAddress(entity.getCompanyAddress())
                .companyPhone(entity.getCompanyPhone())
                .companyEmail(entity.getCompanyEmail())
                .offerValidityDays(entity.getOfferValidityDays())
                .build();
    }

    /**
     * Holds logo bytes with its MIME content type.
     */
    public record LogoData(byte[] bytes, String contentType) {

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof LogoData other)) {
                return false;
            }
            return java.util.Arrays.equals(bytes, other.bytes)
                    && Objects.equals(contentType, other.contentType);
        }

        @Override
        public int hashCode() {
            int result = java.util.Arrays.hashCode(bytes);
            result = 31 * result + Objects.hashCode(contentType);
            return result;
        }

        @Override
        public String toString() {
            return "LogoData[bytesLength=" + (bytes == null ? 0 : bytes.length)
                    + ", contentType=" + contentType + "]";
        }
    }
}
