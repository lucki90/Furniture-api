package pl.lucki.furniture_api.kitchen.domain.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

/**
 * Service for managing per-user global settings (default kitchen dimensions).
 *
 * <p>Currently hardcoded to userId=1 (system user).
 * When authentication is added, replace CURRENT_USER_ID with SecurityContext.getUserId().
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserSettingsService {

    // TODO: Replace with SecurityContext.getUserId() when auth is implemented
    private static final Long CURRENT_USER_ID = 1L;

    private final UserSettingsRepository userSettingsRepository;

    /**
     * Returns settings for the current user.
     * If no row exists yet (lazy init), creates one with default values.
     */
    @Transactional
    public UserSettingsResponse getSettings() {
        UserSettingsEntity entity = findOrCreateSettings(CURRENT_USER_ID);
        return toResponse(entity);
    }

    /**
     * Updates settings for the current user and returns the updated values.
     */
    @Transactional
    public UserSettingsResponse updateSettings(UpdateUserSettingsRequest request) {
        log.info("Updating user settings for userId={}: plinth={}mm, countertop={}mm, filler={}mm, distFromWall={}mm",
                CURRENT_USER_ID,
                request.getDefaultPlinthHeightMm(),
                request.getDefaultCountertopThicknessMm(),
                request.getDefaultUpperFillerHeightMm(),
                request.getDefaultDistanceFromWallMm());

        UserSettingsEntity entity = findOrCreateSettings(CURRENT_USER_ID);
        entity.setDefaultPlinthHeightMm(request.getDefaultPlinthHeightMm());
        entity.setDefaultCountertopThicknessMm(request.getDefaultCountertopThicknessMm());
        entity.setDefaultUpperFillerHeightMm(request.getDefaultUpperFillerHeightMm());
        entity.setDefaultDistanceFromWallMm(request.getDefaultDistanceFromWallMm());
        entity.setDefaultPlinthSetbackMm(request.getDefaultPlinthSetbackMm());
        entity.setDefaultFillerWidthMm(request.getDefaultFillerWidthMm());
        entity.setDefaultFrontGapMm(request.getDefaultFrontGapMm());
        entity.setDefaultSupportHeightReductionMm(request.getDefaultSupportHeightReductionMm());
        entity.setDefaultSupportWidthReductionMm(request.getDefaultSupportWidthReductionMm());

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
                .build();
    }
}
