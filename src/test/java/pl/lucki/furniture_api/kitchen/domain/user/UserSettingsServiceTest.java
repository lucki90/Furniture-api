package pl.lucki.furniture_api.kitchen.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserSettingsService Tests")
class UserSettingsServiceTest {

    @Mock
    private UserSettingsRepository userSettingsRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @InjectMocks
    private UserSettingsService userSettingsService;

    @Captor
    private ArgumentCaptor<UserSettingsEntity> entityCaptor;

    private static final Long USER_ID = 1L;

    private UserSettingsEntity existingEntity;

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);

        existingEntity = UserSettingsEntity.builder()
                .id(1L)
                .userId(USER_ID)
                .defaultPlinthHeightMm(100)
                .defaultCountertopThicknessMm(38)
                .defaultUpperFillerHeightMm(100)
                // Nowe pola obudowy — @Builder.Default ustawia 560/60/50/2/30/50 automatycznie
                .defaultDistanceFromWallMm(560)
                .defaultPlinthSetbackMm(60)
                .defaultFillerWidthMm(50)
                .defaultFrontGapMm(2)
                .defaultSupportHeightReductionMm(30)
                .defaultSupportWidthReductionMm(50)
                .build();
    }

    /** Helper: buduje pełny request z domyślnymi wartościami wszystkich pól. */
    private UpdateUserSettingsRequest fullRequest() {
        return UpdateUserSettingsRequest.builder()
                .defaultPlinthHeightMm(100)
                .defaultCountertopThicknessMm(38)
                .defaultUpperFillerHeightMm(100)
                .defaultDistanceFromWallMm(560)
                .defaultPlinthSetbackMm(60)
                .defaultFillerWidthMm(50)
                .defaultFrontGapMm(2)
                .defaultSupportHeightReductionMm(30)
                .defaultSupportWidthReductionMm(50)
                .build();
    }

    // ── getSettings ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getSettings()")
    class GetSettingsTests {

        @Test
        @DisplayName("Should return settings when row exists for user")
        void shouldReturnExistingSettings() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));

            // when
            UserSettingsResponse result = userSettingsService.getSettings();

            // then
            assertThat(result.getDefaultPlinthHeightMm()).isEqualTo(100);
            assertThat(result.getDefaultCountertopThicknessMm()).isEqualTo(38);
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(100);
            assertThat(result.getDefaultDistanceFromWallMm()).isEqualTo(560);
            assertThat(result.getDefaultFillerWidthMm()).isEqualTo(50);

            verify(userSettingsRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create default row when no settings exist for user (lazy init)")
        void shouldCreateDefaultsWhenNotFound() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            // when
            UserSettingsResponse result = userSettingsService.getSettings();

            // then — defaults should be used
            assertThat(result.getDefaultPlinthHeightMm()).isEqualTo(100);
            assertThat(result.getDefaultCountertopThicknessMm()).isEqualTo(38);
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(100);

            verify(userSettingsRepository).save(entityCaptor.capture());
            UserSettingsEntity saved = entityCaptor.getValue();
            assertThat(saved.getUserId()).isEqualTo(USER_ID);
        }

        @Test
        @DisplayName("Should return custom values when user has non-default settings")
        void shouldReturnCustomSettings() {
            // given
            UserSettingsEntity custom = UserSettingsEntity.builder()
                    .id(1L)
                    .userId(USER_ID)
                    .defaultPlinthHeightMm(150)
                    .defaultCountertopThicknessMm(40)
                    .defaultUpperFillerHeightMm(80)
                    .build();
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(custom));

            // when
            UserSettingsResponse result = userSettingsService.getSettings();

            // then
            assertThat(result.getDefaultPlinthHeightMm()).isEqualTo(150);
            assertThat(result.getDefaultCountertopThicknessMm()).isEqualTo(40);
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(80);
        }
    }

    // ── updateSettings ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("updateSettings()")
    class UpdateSettingsTests {

        @Test
        @DisplayName("Should update existing settings and return updated values")
        void shouldUpdateExistingSettings() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(150)
                    .defaultCountertopThicknessMm(40)
                    .defaultUpperFillerHeightMm(80)
                    .defaultDistanceFromWallMm(600)
                    .defaultPlinthSetbackMm(70)
                    .defaultFillerWidthMm(60)
                    .defaultFrontGapMm(3)
                    .defaultSupportHeightReductionMm(40)
                    .defaultSupportWidthReductionMm(60)
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultPlinthHeightMm()).isEqualTo(150);
            assertThat(result.getDefaultCountertopThicknessMm()).isEqualTo(40);
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(80);
            assertThat(result.getDefaultDistanceFromWallMm()).isEqualTo(600);
            assertThat(result.getDefaultFillerWidthMm()).isEqualTo(60);

            verify(userSettingsRepository).save(entityCaptor.capture());
            UserSettingsEntity saved = entityCaptor.getValue();
            assertThat(saved.getDefaultPlinthHeightMm()).isEqualTo(150);
            assertThat(saved.getDefaultCountertopThicknessMm()).isEqualTo(40);
            assertThat(saved.getDefaultUpperFillerHeightMm()).isEqualTo(80);
            assertThat(saved.getDefaultDistanceFromWallMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Should create row with new values when no settings exist (lazy init)")
        void shouldCreateAndUpdateWhenNotFound() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(80)
                    .defaultCountertopThicknessMm(28)
                    .defaultUpperFillerHeightMm(120)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultPlinthHeightMm()).isEqualTo(80);
            assertThat(result.getDefaultCountertopThicknessMm()).isEqualTo(28);
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(120);
        }

        @Test
        @DisplayName("Should set upper filler to 0 (minimum allowed value)")
        void shouldAllowZeroUpperFiller() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(0)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultUpperFillerHeightMm()).isEqualTo(0);
        }

        @Test
        @DisplayName("Should update distanceFromWall to new value")
        void shouldUpdateDistanceFromWall() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(620)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultDistanceFromWallMm()).isEqualTo(620);
        }
    }
}
