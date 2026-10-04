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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.UserSettingsRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserSettingsService Tests")
class UserSettingsServiceTest {

    private static final Long USER_ID = 1L;
    @Mock
    private UserSettingsRepository userSettingsRepository;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @InjectMocks
    private UserSettingsService userSettingsService;
    @Captor
    private ArgumentCaptor<UserSettingsEntity> entityCaptor;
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
            // Parametry rozkroju pochodzą z @Builder.Default encji — nowy użytkownik dostaje typową tarczę
            assertThat(result.getCuttingKerfMm()).isEqualTo(3);
            assertThat(result.getCuttingOptimizationPriority()).isEqualTo("LEAST_WASTE");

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
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultUpperFillerHeightMm()).isZero();
        }

        @Test
        @DisplayName("Should update material defaults and return updated values")
        void shouldUpdateMaterialDefaults() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .defaultBoxMaterial("MDF").defaultBoxBoardThickness(22).defaultBoxColor("OAK_NATURAL")
                    .defaultFrontMaterial("MDF_LAMINATED").defaultFrontBoardThickness(18)
                    .defaultFrontColor("ANTHRACITE")
                    .defaultBackMaterial("HDF").defaultBackBoardThickness(3)
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultBoxMaterial()).isEqualTo("MDF");
            assertThat(result.getDefaultBoxBoardThickness()).isEqualTo(22);
            assertThat(result.getDefaultBoxColor()).isEqualTo("OAK_NATURAL");
            assertThat(result.getDefaultFrontMaterial()).isEqualTo("MDF_LAMINATED");
            assertThat(result.getDefaultFrontBoardThickness()).isEqualTo(18);
            assertThat(result.getDefaultFrontColor()).isEqualTo("ANTHRACITE");
            assertThat(result.getDefaultBackMaterial()).isEqualTo("HDF");
            assertThat(result.getDefaultBackBoardThickness()).isEqualTo(3);

            verify(userSettingsRepository).save(entityCaptor.capture());
            UserSettingsEntity saved = entityCaptor.getValue();
            assertThat(saved.getDefaultBoxMaterial()).isEqualTo("MDF");
            assertThat(saved.getDefaultFrontColor()).isEqualTo("ANTHRACITE");
        }

        @Test
        @DisplayName("Should update defaultSheetSizeMode and return updated value")
        void shouldUpdateSheetSizeMode() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .defaultBoxMaterial("CHIPBOARD").defaultBoxBoardThickness(18).defaultBoxColor("WHITE")
                    .defaultFrontMaterial("CHIPBOARD").defaultFrontBoardThickness(18).defaultFrontColor("WHITE")
                    .defaultBackMaterial("HDF").defaultBackBoardThickness(3)
                    .defaultSheetSizeMode("QUARTER")
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultSheetSizeMode()).isEqualTo("QUARTER");

            verify(userSettingsRepository).save(entityCaptor.capture());
            assertThat(entityCaptor.getValue().getDefaultSheetSizeMode()).isEqualTo("QUARTER");
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @ValueSource(strings = {"FULL", "HALF", "QUARTER"})
        @DisplayName("Should persist each supported defaultSheetSizeMode unchanged and read it back")
        void shouldPersistAndReadBackEachSupportedSheetSizeMode(String mode) {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .defaultSheetSizeMode(mode)
                    .build();

            // when
            UserSettingsResponse updated = userSettingsService.updateSettings(request);
            UserSettingsResponse read = userSettingsService.getSettings();

            // then
            assertThat(updated.getDefaultSheetSizeMode()).isEqualTo(mode);
            assertThat(read.getDefaultSheetSizeMode()).isEqualTo(mode);
            verify(userSettingsRepository).save(entityCaptor.capture());
            assertThat(entityCaptor.getValue().getDefaultSheetSizeMode()).isEqualTo(mode);
            assertThat(WasteSheetSizeMode.fromString(read.getDefaultSheetSizeMode())).isEqualTo(
                    WasteSheetSizeMode.valueOf(mode));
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
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getDefaultDistanceFromWallMm()).isEqualTo(620);
        }

        @Test
        @DisplayName("Should update cutting kerf and optimization priority")
        void shouldUpdateCuttingKerfAndPriority() {
            // given
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .cuttingKerfMm(5)
                    .cuttingOptimizationPriority("FEWEST_CUTS")
                    .build();

            // when
            UserSettingsResponse result = userSettingsService.updateSettings(request);

            // then
            assertThat(result.getCuttingKerfMm()).isEqualTo(5);
            assertThat(result.getCuttingOptimizationPriority()).isEqualTo("FEWEST_CUTS");

            verify(userSettingsRepository).save(entityCaptor.capture());
            UserSettingsEntity saved = entityCaptor.getValue();
            assertThat(saved.getCuttingKerfMm()).isEqualTo(5);
            assertThat(saved.getCuttingOptimizationPriority()).isEqualTo("FEWEST_CUTS");
        }

        @Test
        @DisplayName("Ustawienia łączenia blatów: zapis wartości, a brak pól w requeście zostawia zapisane")
        void shouldUpdateCountertopJointSettings() {
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            UpdateUserSettingsRequest.UpdateUserSettingsRequestBuilder base = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .cuttingKerfMm(3).cuttingOptimizationPriority("LEAST_WASTE");

            assertThat(existingEntity.getCountertopLyzwaRecessMm()).isEqualTo(30);
            assertThat(existingEntity.getCountertopCutAllowanceMm()).isZero();

            UserSettingsResponse updated = userSettingsService.updateSettings(
                    base.countertopLyzwaRecessMm(25).countertopCutAllowanceMm(10).build());
            UserSettingsResponse untouched = userSettingsService.updateSettings(
                    base.countertopLyzwaRecessMm(null).countertopCutAllowanceMm(null).build());

            assertThat(updated.getCountertopLyzwaRecessMm()).isEqualTo(25);
            assertThat(updated.getCountertopCutAllowanceMm()).isEqualTo(10);
            assertThat(untouched.getCountertopLyzwaRecessMm()).isEqualTo(25);
            assertThat(untouched.getCountertopCutAllowanceMm()).isEqualTo(10);
        }

        @Test
        @DisplayName("Kierunek słoja: domyślnie fronty i boki wzdłuż wysokości; brak pól w requeście zostawia zapisane")
        void shouldUpdateGrainDirections() {
            when(userSettingsRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existingEntity));
            when(userSettingsRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            UpdateUserSettingsRequest.UpdateUserSettingsRequestBuilder base = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                    .cuttingKerfMm(3).cuttingOptimizationPriority("LEAST_WASTE");

            assertThat(existingEntity.getFrontGrainDirection()).isEqualTo(FrontGrainDirectionEnum.ALONG_HEIGHT);
            assertThat(existingEntity.getSideGrainDirection()).isEqualTo(SideGrainDirectionEnum.ALONG_HEIGHT);
            assertThat(existingEntity.getPanelGrainDirection()).isEqualTo(PanelGrainDirectionEnum.ALONG_WIDTH);

            UserSettingsResponse updated = userSettingsService.updateSettings(base
                    .frontGrainDirection(FrontGrainDirectionEnum.ANY)
                    .sideGrainDirection(SideGrainDirectionEnum.ALONG_DEPTH)
                    .panelGrainDirection(PanelGrainDirectionEnum.ALONG_DEPTH)
                    .build());
            UserSettingsResponse untouched = userSettingsService.updateSettings(base
                    .frontGrainDirection(null).sideGrainDirection(null).panelGrainDirection(null)
                    .build());

            assertThat(updated.getFrontGrainDirection()).isEqualTo(FrontGrainDirectionEnum.ANY);
            assertThat(updated.getSideGrainDirection()).isEqualTo(SideGrainDirectionEnum.ALONG_DEPTH);
            assertThat(updated.getPanelGrainDirection()).isEqualTo(PanelGrainDirectionEnum.ALONG_DEPTH);
            assertThat(untouched.getFrontGrainDirection()).isEqualTo(FrontGrainDirectionEnum.ANY);
            assertThat(untouched.getSideGrainDirection()).isEqualTo(SideGrainDirectionEnum.ALONG_DEPTH);
            assertThat(untouched.getPanelGrainDirection()).isEqualTo(PanelGrainDirectionEnum.ALONG_DEPTH);
        }
    }
}
