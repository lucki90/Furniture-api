package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService.LogoData;

/**
 * Unit tests for logo endpoints in UserSettingsController:
 *   POST   /settings/logo  — upload PNG/JPEG, ≤500KB
 *   GET    /settings/logo  — serve bytes or 204 when absent
 *   DELETE /settings/logo  — remove logo
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserSettingsController — Logo endpoints")
@AutoConfigureMockMvc(addFilters = false)
class UserSettingsControllerLogoTest {

    @Mock
    private UserSettingsService userSettingsService;

    @InjectMocks
    private UserSettingsController controller;

    private MockMvc mockMvc;

    private static final byte[] VALID_PNG_BYTES = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}; // PNG header

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ── POST /settings/logo ────────────────────────────────────────────────────

    @Nested
    @DisplayName("POST /settings/logo")
    class UploadLogoTests {

        @Test
        @DisplayName("Valid PNG — 200 OK")
        void validPng_returns200() throws Exception {
            doNothing().when(userSettingsService).uploadLogo(any(), anyString());

            MockMultipartFile file = new MockMultipartFile(
                    "file", "logo.png", "image/png", VALID_PNG_BYTES);

            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isOk());

            verify(userSettingsService).uploadLogo(any(), eq("image/png"));
        }

        @Test
        @DisplayName("Valid JPEG — 200 OK")
        void validJpeg_returns200() throws Exception {
            doNothing().when(userSettingsService).uploadLogo(any(), anyString());

            MockMultipartFile file = new MockMultipartFile(
                    "file", "logo.jpg", "image/jpeg", VALID_PNG_BYTES);

            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isOk());

            verify(userSettingsService).uploadLogo(any(), eq("image/jpeg"));
        }

        @Test
        @DisplayName("Invalid type (PDF) — service throws IllegalArgumentException → 400")
        void invalidType_returns400() throws Exception {
            doThrow(new IllegalArgumentException("Niedozwolony typ pliku."))
                    .when(userSettingsService).uploadLogo(any(), anyString());

            MockMultipartFile file = new MockMultipartFile(
                    "file", "doc.pdf", "application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46});

            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Oversized file — service throws IllegalArgumentException → 400")
        void oversizedFile_returns400() throws Exception {
            doThrow(new IllegalArgumentException("Logo jest za duże."))
                    .when(userSettingsService).uploadLogo(any(), anyString());

            byte[] bigBytes = new byte[600_000]; // > 500 KB
            MockMultipartFile file = new MockMultipartFile(
                    "file", "large.png", "image/png", bigBytes);

            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Empty file — 400 Bad Request (no service call)")
        void emptyFile_returns400() throws Exception {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "empty.png", "image/png", new byte[0]);

            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest());
        }
    }

    // ── GET /settings/logo ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /settings/logo")
    class GetLogoTests {

        @Test
        @DisplayName("Logo exists — 200 OK with PNG content-type")
        void logoExists_returns200() throws Exception {
            when(userSettingsService.getLogoData())
                    .thenReturn(new LogoData(VALID_PNG_BYTES, "image/png"));

            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("image/png"))
                    .andExpect(content().bytes(VALID_PNG_BYTES));
        }

        @Test
        @DisplayName("No logo — 204 No Content")
        void noLogo_returns204() throws Exception {
            when(userSettingsService.getLogoData()).thenReturn(null);

            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Logo exists — Cache-Control: no-cache header present")
        void logoExists_hasCacheControlHeader() throws Exception {
            when(userSettingsService.getLogoData())
                    .thenReturn(new LogoData(VALID_PNG_BYTES, "image/png"));

            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
        }
    }

    // ── DELETE /settings/logo ──────────────────────────────────────────────────

    @Nested
    @DisplayName("DELETE /settings/logo")
    class DeleteLogoTests {

        @Test
        @DisplayName("DELETE — 200 OK, service.deleteLogo() called")
        void deleteLogo_returns200() throws Exception {
            doNothing().when(userSettingsService).deleteLogo();

            mockMvc.perform(delete("/settings/logo"))
                    .andExpect(status().isOk());

            verify(userSettingsService).deleteLogo();
        }
    }
}
