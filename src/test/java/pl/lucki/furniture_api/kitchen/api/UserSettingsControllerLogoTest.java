package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService.LogoData;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserSettingsController logo endpoints")
class UserSettingsControllerLogoTest {

    @Mock
    private UserSettingsService userSettingsService;

    @InjectMocks
    private UserSettingsController controller;

    private MockMvc mockMvc;

    private static final byte[] VALID_PNG_BYTES = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
    }

    @Nested
    @DisplayName("POST /settings/logo")
    class UploadLogoTests {

        @Test
        void shouldReturn200ForValidPng() throws Exception {
            // arrange
            doNothing().when(userSettingsService).uploadLogo(any(), anyString());
            MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", VALID_PNG_BYTES);

            // act / assert
            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isOk());

            verify(userSettingsService).uploadLogo(any(), eq("image/png"));
        }

        @Test
        void shouldReturnValidationErrorForUnsupportedType() throws Exception {
            // arrange
            doThrow(new FileValidationException(
                    "ex.file.type.not.allowed",
                    "Logo upload rejected: unsupported contentType=application/pdf"))
                    .when(userSettingsService).uploadLogo(any(), anyString());
            MockMultipartFile file = new MockMultipartFile(
                    "file", "doc.pdf", "application/pdf", new byte[]{0x25, 0x50, 0x44, 0x46});

            // act / assert
            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.file.type.not.allowed"));
        }

        @Test
        void shouldReturnValidationErrorForOversizedFile() throws Exception {
            // arrange
            doThrow(new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    "Logo upload rejected: file too large, bytes=600000"))
                    .when(userSettingsService).uploadLogo(any(), anyString());
            MockMultipartFile file = new MockMultipartFile(
                    "file", "large.png", "image/png", new byte[600_000]);

            // act / assert
            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.file.size.exceeds.limit"));
        }

        @Test
        void shouldReturnValidationErrorForEmptyFileWithoutServiceCall() throws Exception {
            // arrange
            MockMultipartFile file = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

            // act / assert
            mockMvc.perform(multipart("/settings/logo").file(file))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.file.empty"));

            verify(userSettingsService, never()).uploadLogo(any(), anyString());
        }
    }

    @Nested
    @DisplayName("GET /settings/logo")
    class GetLogoTests {

        @Test
        void shouldReturnLogoBytesWhenLogoExists() throws Exception {
            // arrange
            when(userSettingsService.getLogoData()).thenReturn(new LogoData(VALID_PNG_BYTES, "image/png"));

            // act / assert
            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("image/png"))
                    .andExpect(content().bytes(VALID_PNG_BYTES));
        }

        @Test
        void shouldReturnNoContentWhenLogoDoesNotExist() throws Exception {
            // arrange
            when(userSettingsService.getLogoData()).thenReturn(null);

            // act / assert
            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isNoContent());
        }

        @Test
        void shouldReturnNoCacheHeaderWhenLogoExists() throws Exception {
            // arrange
            when(userSettingsService.getLogoData()).thenReturn(new LogoData(VALID_PNG_BYTES, "image/png"));

            // act / assert
            mockMvc.perform(get("/settings/logo"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"));
        }
    }

    @Nested
    @DisplayName("DELETE /settings/logo")
    class DeleteLogoTests {

        @Test
        void shouldDeleteLogo() throws Exception {
            // arrange
            doNothing().when(userSettingsService).deleteLogo();

            // act / assert
            mockMvc.perform(delete("/settings/logo"))
                    .andExpect(status().isOk());

            verify(userSettingsService).deleteLogo();
        }
    }
}
