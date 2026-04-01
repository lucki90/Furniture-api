package pl.lucki.furniture_api.kitchen.domain.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

/**
 * Service for managing per-user global settings (default kitchen dimensions).
 * User identity resolved from SecurityContext via {@link CurrentUserProvider}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSettingsService {

    private final CurrentUserProvider currentUserProvider;

    private final UserSettingsRepository userSettingsRepository;

    /**
     * Returns settings for the current user.
     * If no row exists yet (lazy init), creates one with default values.
     */
    @Transactional
    public UserSettingsResponse getSettings() {
        UserSettingsEntity entity = findOrCreateSettings(currentUserProvider.getCurrentUserId());
        return toResponse(entity);
    }

    /**
     * Returns per-user configurable technical dimensions for cabinet calculations.
     * Falls back to {@link UserDimensionSettings#defaults()} if no record exists.
     */
    @Transactional
    public UserDimensionSettings getDimensionSettings() {
        return getDimensionSettings(currentUserProvider.getCurrentUserId());
    }

    /**
     * Returns per-user configurable technical dimensions by userId.
     */
    @Transactional
    public UserDimensionSettings getDimensionSettings(Long userId) {
        UserSettingsEntity entity = findOrCreateSettings(userId);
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

    /**
     * Returns the raw settings entity for the current user (for internal service use).
     * If no row exists yet, creates one with default values.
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
        log.info("Updating user settings for userId={}: plinth={}mm, countertop={}mm, filler={}mm, distFromWall={}mm",
                userId,
                request.getDefaultPlinthHeightMm(),
                request.getDefaultCountertopThicknessMm(),
                request.getDefaultUpperFillerHeightMm(),
                request.getDefaultDistanceFromWallMm());

        UserSettingsEntity entity = findOrCreateSettings(currentUserProvider.getCurrentUserId());
        entity.setDefaultPlinthHeightMm(request.getDefaultPlinthHeightMm());
        entity.setDefaultCountertopThicknessMm(request.getDefaultCountertopThicknessMm());
        entity.setDefaultUpperFillerHeightMm(request.getDefaultUpperFillerHeightMm());
        entity.setDefaultDistanceFromWallMm(request.getDefaultDistanceFromWallMm());
        entity.setDefaultPlinthSetbackMm(request.getDefaultPlinthSetbackMm());
        entity.setDefaultFillerWidthMm(request.getDefaultFillerWidthMm());
        entity.setDefaultFrontGapMm(request.getDefaultFrontGapMm());
        entity.setDefaultSupportHeightReductionMm(request.getDefaultSupportHeightReductionMm());
        entity.setDefaultSupportWidthReductionMm(request.getDefaultSupportWidthReductionMm());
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
        // Marże i rabaty
        entity.setMarkupMaterialsPct(request.getMarkupMaterialsPct());
        entity.setMarkupComponentsPct(request.getMarkupComponentsPct());
        entity.setMarkupJobsPct(request.getMarkupJobsPct());
        entity.setDefaultDiscountPct(request.getDefaultDiscountPct());
        // Dane firmy
        entity.setCompanyName(request.getCompanyName());
        entity.setCompanyAddress(request.getCompanyAddress());
        entity.setCompanyPhone(request.getCompanyPhone());
        entity.setCompanyEmail(request.getCompanyEmail());
        entity.setOfferValidityDays(request.getOfferValidityDays());

        UserSettingsEntity saved = userSettingsRepository.save(entity);
        return toResponse(saved);
    }

    // ── private helpers ──────────────────────────────────────────────────────

    private UserSettingsEntity findOrCreateSettings(Long userId) {
        return userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("No settings found for userId={}, creating defaults", userId);
                    UserSettingsEntity defaults = UserSettingsEntity.builder()
                            .userId(userId)
                            .defaultPlinthHeightMm(100)
                            .defaultCountertopThicknessMm(38)
                            .defaultUpperFillerHeightMm(100)
                            .build();
                    return userSettingsRepository.save(defaults);
                });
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
                .defaultSupportWidthReductionMm(entity.getDefaultSupportWidthReductionMm())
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
                // Marże i rabaty
                .markupMaterialsPct(entity.getMarkupMaterialsPct())
                .markupComponentsPct(entity.getMarkupComponentsPct())
                .markupJobsPct(entity.getMarkupJobsPct())
                .defaultDiscountPct(entity.getDefaultDiscountPct())
                // Dane firmy
                .companyName(entity.getCompanyName())
                .companyAddress(entity.getCompanyAddress())
                .companyPhone(entity.getCompanyPhone())
                .companyEmail(entity.getCompanyEmail())
                .offerValidityDays(entity.getOfferValidityDays())
                .build();
    }
}
