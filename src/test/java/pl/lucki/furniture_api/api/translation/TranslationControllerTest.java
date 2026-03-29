package pl.lucki.furniture_api.api.translation;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Unit tests for TranslationController — pobieranie i przeładowanie tłumaczeń.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TranslationController")
class TranslationControllerTest {

    @Mock private TranslationService translationService;
    @InjectMocks private TranslationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ── GET /translation ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /translation")
    class GetByCategoryTests {

        @Test
        @DisplayName("Zwraca 200 OK z mapą tłumaczeń dla kategorii")
        void returns200WithTranslationMap() throws Exception {
            when(translationService.getByCategory("MATERIAL", "EN"))
                    .thenReturn(Map.of("MATERIAL.CHIPBOARD", "Chipboard", "MATERIAL.MDF", "MDF"));

            mockMvc.perform(get("/translation")
                            .param("category", "MATERIAL")
                            .param("lang", "en"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$['MATERIAL.CHIPBOARD']").value("Chipboard"));
        }

        @Test
        @DisplayName("Normalizuje lang do uppercase przed przekazaniem do serwisu")
        void normalizesLangToUppercase() throws Exception {
            when(translationService.getByCategory(eq("MATERIAL"), eq("EN")))
                    .thenReturn(Map.of());

            mockMvc.perform(get("/translation")
                            .param("category", "MATERIAL")
                            .param("lang", "en"))
                    .andExpect(status().isOk());

            verify(translationService).getByCategory("MATERIAL", "EN");
        }

        @Test
        @DisplayName("Domyślny lang=PL gdy nie podany")
        void defaultLangIsPL() throws Exception {
            when(translationService.getByCategory(eq("BOARD_NAME"), eq("PL")))
                    .thenReturn(Map.of());

            mockMvc.perform(get("/translation").param("category", "BOARD_NAME"))
                    .andExpect(status().isOk());

            verify(translationService).getByCategory("BOARD_NAME", "PL");
        }

        @Test
        @DisplayName("Pusta mapa — zwraca 200 OK z pustym obiektem JSON")
        void emptyMap_returns200() throws Exception {
            when(translationService.getByCategory(anyString(), anyString())).thenReturn(Map.of());

            mockMvc.perform(get("/translation")
                            .param("category", "UNKNOWN_CATEGORY")
                            .param("lang", "pl"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isMap());
        }
    }

    // ── GET /translation/batch ────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /translation/batch")
    class GetByCategoriesTests {

        @Test
        @DisplayName("Wiele kategorii — 200 OK z połączoną mapą")
        void multipleCategories_returns200() throws Exception {
            when(translationService.getByCategories(anyList(), eq("PL")))
                    .thenReturn(Map.of(
                            "MATERIAL.CHIPBOARD", "Płyta wiórowa",
                            "BOARD_NAME.SIDE_NAME", "Bok"
                    ));

            mockMvc.perform(get("/translation/batch")
                            .param("categories", "MATERIAL", "BOARD_NAME")
                            .param("lang", "pl"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$['MATERIAL.CHIPBOARD']").value("Płyta wiórowa"))
                    .andExpect(jsonPath("$['BOARD_NAME.SIDE_NAME']").value("Bok"));
        }

        @Test
        @DisplayName("Normalizuje lang do uppercase")
        void normalizesLangToUppercase() throws Exception {
            when(translationService.getByCategories(anyList(), eq("EN"))).thenReturn(Map.of());

            mockMvc.perform(get("/translation/batch")
                            .param("categories", "MATERIAL")
                            .param("lang", "en"))
                    .andExpect(status().isOk());

            verify(translationService).getByCategories(List.of("MATERIAL"), "EN");
        }

        @Test
        @DisplayName("Domyślny lang=PL gdy nie podany")
        void defaultLangIsPL() throws Exception {
            when(translationService.getByCategories(anyList(), eq("PL"))).thenReturn(Map.of());

            mockMvc.perform(get("/translation/batch").param("categories", "MATERIAL"))
                    .andExpect(status().isOk());

            verify(translationService).getByCategories(List.of("MATERIAL"), "PL");
        }
    }

    // ── GET /translation/all ──────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /translation/all")
    class GetAllTests {

        @Test
        @DisplayName("Zwraca 200 OK ze wszystkimi tłumaczeniami")
        void returns200WithAllTranslations() throws Exception {
            when(translationService.getAllByLang("PL"))
                    .thenReturn(Map.of(
                            "MATERIAL.CHIPBOARD", "Płyta wiórowa",
                            "BOARD_NAME.SIDE_NAME", "Bok",
                            "JOB.CUTTING", "Cięcie"
                    ));

            mockMvc.perform(get("/translation/all").param("lang", "pl"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isMap())
                    .andExpect(jsonPath("$['MATERIAL.CHIPBOARD']").value("Płyta wiórowa"));
        }

        @Test
        @DisplayName("Normalizuje lang do uppercase")
        void normalizesLangToUppercase() throws Exception {
            when(translationService.getAllByLang("EN")).thenReturn(Map.of());

            mockMvc.perform(get("/translation/all").param("lang", "en"))
                    .andExpect(status().isOk());

            verify(translationService).getAllByLang("EN");
        }

        @Test
        @DisplayName("Domyślny lang=PL gdy nie podany")
        void defaultLangIsPL() throws Exception {
            when(translationService.getAllByLang("PL")).thenReturn(Map.of());

            mockMvc.perform(get("/translation/all"))
                    .andExpect(status().isOk());

            verify(translationService).getAllByLang("PL");
        }
    }

    // ── POST /translation/reload ──────────────────────────────────────────────

    @Nested
    @DisplayName("POST /translation/reload")
    class ReloadCacheTests {

        @Test
        @DisplayName("Zwraca 200 OK po przeładowaniu cache")
        void returns200AfterReload() throws Exception {
            mockMvc.perform(post("/translation/reload"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Wywołuje translationService.loadCache()")
        void callsLoadCache() throws Exception {
            mockMvc.perform(post("/translation/reload"))
                    .andExpect(status().isOk());

            verify(translationService).loadCache();
        }
    }
}
