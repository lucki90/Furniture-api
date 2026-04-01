package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserSettingsController Tests")
@AutoConfigureMockMvc(addFilters = false)
class UserSettingsControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private UserSettingsService userSettingsService;

    @InjectMocks
    private UserSettingsController userSettingsController;

    private static final String BASE_URL = "/settings";

    private UserSettingsResponse defaultResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(userSettingsController).build();

        defaultResponse = UserSettingsResponse.builder()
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

    /**
     * Helper: creates a fully-populated valid request with default values.
     * All @NotNull fields are set — avoids 400 due to missing fields in tests.
     */
    private UpdateUserSettingsRequest validRequest() {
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
                // Techniczne wymiary szafek — wartości domyślne
                .hdfThicknessMm(3)
                .hdfGrooveDistanceMm(20)
                .hdfGrooveDepthMm(10)
                .hdfBorderDistanceMm(5)
                .frontShiftMm(2)
                .extendedFrontMm(23)
                .veneerMm(1)
                .spaceBetweenSideAndFrontMm(2)
                .spaceBetweenWreathAndFrontMm(3)
                .verticallySpaceBetweenTwoFrontsMm(4)
                .horizontallySpaceBetweenTwoFrontsMm(3)
                .shelfCutoutWidthMm(1)
                .shelfCutoutDepthMm(2)
                .ballSlideSevrollDrawerThicknessMm(18)
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(false)
                .wasteMdfEnabled(false)
                .grainContinuityEnabled(false)
                .markupMaterialsPct(java.math.BigDecimal.ZERO)
                .markupComponentsPct(java.math.BigDecimal.ZERO)
                .markupJobsPct(java.math.BigDecimal.ZERO)
                .defaultDiscountPct(java.math.BigDecimal.ZERO)
                .offerValidityDays(14)
                .build();
    }

    // ── GET /api/settings ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/settings")
    class GetSettingsTests {

        @Test
        @DisplayName("Should return 200 with default settings")
        void shouldReturn200WithSettings() throws Exception {
            // given
            when(userSettingsService.getSettings()).thenReturn(defaultResponse);

            // when/then
            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.defaultPlinthHeightMm").value(100))
                    .andExpect(jsonPath("$.defaultCountertopThicknessMm").value(38))
                    .andExpect(jsonPath("$.defaultUpperFillerHeightMm").value(100))
                    .andExpect(jsonPath("$.defaultDistanceFromWallMm").value(560))
                    .andExpect(jsonPath("$.defaultFillerWidthMm").value(50));
        }

        @Test
        @DisplayName("Should return 200 with custom settings")
        void shouldReturn200WithCustomSettings() throws Exception {
            // given
            UserSettingsResponse custom = UserSettingsResponse.builder()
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
            when(userSettingsService.getSettings()).thenReturn(custom);

            // when/then
            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.defaultPlinthHeightMm").value(150))
                    .andExpect(jsonPath("$.defaultCountertopThicknessMm").value(40))
                    .andExpect(jsonPath("$.defaultUpperFillerHeightMm").value(80))
                    .andExpect(jsonPath("$.defaultDistanceFromWallMm").value(600))
                    .andExpect(jsonPath("$.defaultFillerWidthMm").value(60));
        }
    }

    // ── PUT /api/settings ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("PUT /api/settings")
    class UpdateSettingsTests {

        @Test
        @DisplayName("Should return 200 with updated settings on valid request")
        void shouldReturn200OnValidRequest() throws Exception {
            // given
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
                    .hdfThicknessMm(3).hdfGrooveDistanceMm(20).hdfGrooveDepthMm(10).hdfBorderDistanceMm(5)
                    .frontShiftMm(2).extendedFrontMm(23).veneerMm(1)
                    .spaceBetweenSideAndFrontMm(2).spaceBetweenWreathAndFrontMm(3)
                    .verticallySpaceBetweenTwoFrontsMm(4).horizontallySpaceBetweenTwoFrontsMm(3)
                    .shelfCutoutWidthMm(1).shelfCutoutDepthMm(2)
                    .ballSlideSevrollDrawerThicknessMm(18)
                    .wasteChipboardEnabled(true).wasteHdfEnabled(false).wasteMdfEnabled(false).grainContinuityEnabled(false)
                    .markupMaterialsPct(java.math.BigDecimal.ZERO).markupComponentsPct(java.math.BigDecimal.ZERO)
                    .markupJobsPct(java.math.BigDecimal.ZERO).defaultDiscountPct(java.math.BigDecimal.ZERO)
                    .offerValidityDays(14)
                    .build();
            UserSettingsResponse updatedResponse = UserSettingsResponse.builder()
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
            when(userSettingsService.updateSettings(any())).thenReturn(updatedResponse);

            // when/then
            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.defaultPlinthHeightMm").value(150))
                    .andExpect(jsonPath("$.defaultCountertopThicknessMm").value(40))
                    .andExpect(jsonPath("$.defaultUpperFillerHeightMm").value(80))
                    .andExpect(jsonPath("$.defaultDistanceFromWallMm").value(600))
                    .andExpect(jsonPath("$.defaultFillerWidthMm").value(60));
        }

        @Test
        @DisplayName("Should return 400 when plinth is below minimum (80mm)")
        void shouldReturn400WhenPlinthTooSmall() throws Exception {
            // given — only plinth is invalid; all other fields valid
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(79)   // below @Min(80)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            // when/then
            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when plinth exceeds maximum (200mm)")
        void shouldReturn400WhenPlinthTooLarge() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(201)  // above @Max(200)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when countertop is below minimum (18mm)")
        void shouldReturn400WhenCountertopTooSmall() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(17)   // below @Min(18)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when countertop exceeds maximum (80mm)")
        void shouldReturn400WhenCountertopTooLarge() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(81)   // above @Max(80)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when filler exceeds maximum (150mm)")
        void shouldReturn400WhenFillerTooLarge() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(151)    // above @Max(150)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when filler is below minimum (0mm)")
        void shouldReturn400WhenFillerBelowZero() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(-1)     // below @Min(0)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should accept filler = 0 (minimum allowed)")
        void shouldAcceptZeroFiller() throws Exception {
            // given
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
                    .hdfThicknessMm(3).hdfGrooveDistanceMm(20).hdfGrooveDepthMm(10).hdfBorderDistanceMm(5)
                    .frontShiftMm(2).extendedFrontMm(23).veneerMm(1)
                    .spaceBetweenSideAndFrontMm(2).spaceBetweenWreathAndFrontMm(3)
                    .verticallySpaceBetweenTwoFrontsMm(4).horizontallySpaceBetweenTwoFrontsMm(3)
                    .shelfCutoutWidthMm(1).shelfCutoutDepthMm(2)
                    .ballSlideSevrollDrawerThicknessMm(18)
                    .wasteChipboardEnabled(true).wasteHdfEnabled(false).wasteMdfEnabled(false).grainContinuityEnabled(false)
                    .markupMaterialsPct(java.math.BigDecimal.ZERO).markupComponentsPct(java.math.BigDecimal.ZERO)
                    .markupJobsPct(java.math.BigDecimal.ZERO).defaultDiscountPct(java.math.BigDecimal.ZERO)
                    .offerValidityDays(14)
                    .build();
            when(userSettingsService.updateSettings(any())).thenReturn(defaultResponse);

            // when/then
            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        // ── Nowe pola obudowy — walidacja ──────────────────────────────────────

        @Test
        @DisplayName("Should return 400 when distanceFromWall is below minimum (400mm)")
        void shouldReturn400WhenDistanceFromWallTooSmall() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(399)  // below @Min(400)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when distanceFromWall exceeds maximum (700mm)")
        void shouldReturn400WhenDistanceFromWallTooLarge() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(701)  // above @Max(700)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when fillerWidth is below minimum (20mm)")
        void shouldReturn400WhenFillerWidthTooSmall() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(19)  // below @Min(20)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should accept distanceFromWall = 400 (minimum allowed)")
        void shouldAcceptMinDistanceFromWall() throws Exception {
            UpdateUserSettingsRequest request = UpdateUserSettingsRequest.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(400)  // exactly @Min(400)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(50)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .hdfThicknessMm(3).hdfGrooveDistanceMm(20).hdfGrooveDepthMm(10).hdfBorderDistanceMm(5)
                    .frontShiftMm(2).extendedFrontMm(23).veneerMm(1)
                    .spaceBetweenSideAndFrontMm(2).spaceBetweenWreathAndFrontMm(3)
                    .verticallySpaceBetweenTwoFrontsMm(4).horizontallySpaceBetweenTwoFrontsMm(3)
                    .shelfCutoutWidthMm(1).shelfCutoutDepthMm(2)
                    .ballSlideSevrollDrawerThicknessMm(18)
                    .wasteChipboardEnabled(true).wasteHdfEnabled(false).wasteMdfEnabled(false).grainContinuityEnabled(false)
                    .markupMaterialsPct(java.math.BigDecimal.ZERO).markupComponentsPct(java.math.BigDecimal.ZERO)
                    .markupJobsPct(java.math.BigDecimal.ZERO).defaultDiscountPct(java.math.BigDecimal.ZERO)
                    .offerValidityDays(14)
                    .build();
            when(userSettingsService.updateSettings(any())).thenReturn(defaultResponse);

            mockMvc.perform(put(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }
    }
}
