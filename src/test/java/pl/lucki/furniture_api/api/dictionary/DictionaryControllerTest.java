package pl.lucki.furniture_api.api.dictionary;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.dictionary.dto.AllDictionariesResponse;
import pl.lucki.furniture_api.api.dictionary.dto.DictionaryItemResponse;

/**
 * Unit tests for DictionaryController. Pokrywa: all-options (z parametrem języka) oraz legacy opening-types.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DictionaryController")
@AutoConfigureMockMvc(addFilters = false)
class DictionaryControllerTest {

    @Mock
    private CabinetDictionaryService cabinetDictionaryService;
    @InjectMocks
    private DictionaryController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private AllDictionariesResponse emptyDictionaries() {
        return AllDictionariesResponse.builder()
                .cooktopTypes(List.of())
                .cooktopFrontTypes(List.of())
                .sinkFrontTypes(List.of())
                .hoodFrontTypes(List.of())
                .ovenHeightTypes(List.of())
                .ovenLowerSectionTypes(List.of())
                .fridgeSectionTypes(List.of())
                .fridgeFreestandingTypes(List.of())
                .drawerModels(List.of())
                .openingTypes(List.of())
                .countertopMaterials(List.of())
                .countertopJoints(List.of())
                .countertopEdges(List.of())
                .countertopThicknesses(List.of())
                .plinthMaterials(List.of())
                .feetTypes(List.of())
                .cornerMechanisms(List.of())
                .segmentTypes(List.of())
                .enclosureTypes(List.of())
                .build();
    }

    private AllDictionariesResponse dictionariesWithCooktopTypes() {
        return AllDictionariesResponse.builder()
                .cooktopTypes(List.of(
                        new DictionaryItemResponse("GAS", "Gazowa", null),
                        new DictionaryItemResponse("INDUCTION", "Indukcyjna", null)
                ))
                .cooktopFrontTypes(List.of())
                .sinkFrontTypes(List.of())
                .hoodFrontTypes(List.of())
                .ovenHeightTypes(List.of())
                .ovenLowerSectionTypes(List.of())
                .fridgeSectionTypes(List.of())
                .fridgeFreestandingTypes(List.of())
                .drawerModels(List.of())
                .openingTypes(List.of())
                .countertopMaterials(List.of())
                .countertopJoints(List.of())
                .countertopEdges(List.of())
                .countertopThicknesses(List.of())
                .plinthMaterials(List.of())
                .feetTypes(List.of())
                .cornerMechanisms(List.of())
                .segmentTypes(List.of())
                .enclosureTypes(List.of())
                .build();
    }

    // ── GET /dictionaries/all-options ─────────────────────────────────────────

    @Nested
    @DisplayName("GET /dictionaries/all-options")
    class GetAllOptionsTests {

        @Test
        @DisplayName("Zwraca 200 OK z odpowiedzią słownikową")
        void returns200WithDictionaries() throws Exception {
            when(cabinetDictionaryService.buildAll(anyString())).thenReturn(emptyDictionaries());

            mockMvc.perform(get("/dictionaries/all-options").param("lang", "pl"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Przekazuje parametr lang=pl do serwisu")
        void passesLangPlToService() throws Exception {
            when(cabinetDictionaryService.buildAll("pl")).thenReturn(emptyDictionaries());

            mockMvc.perform(get("/dictionaries/all-options").param("lang", "pl"))
                    .andExpect(status().isOk());

            verify(cabinetDictionaryService).buildAll("pl");
        }

        @Test
        @DisplayName("Przekazuje parametr lang=en do serwisu")
        void passesLangEnToService() throws Exception {
            when(cabinetDictionaryService.buildAll("en")).thenReturn(emptyDictionaries());

            mockMvc.perform(get("/dictionaries/all-options").param("lang", "en"))
                    .andExpect(status().isOk());

            verify(cabinetDictionaryService).buildAll("en");
        }

        @Test
        @DisplayName("Domyślny lang=pl gdy parametr nie podany")
        void defaultLangIsPlWhenNotProvided() throws Exception {
            when(cabinetDictionaryService.buildAll("pl")).thenReturn(emptyDictionaries());

            mockMvc.perform(get("/dictionaries/all-options"))
                    .andExpect(status().isOk());

            verify(cabinetDictionaryService).buildAll("pl");
        }

        @Test
        @DisplayName("Odpowiedź zawiera typy płyt grzewczych")
        void responseContainsCooktopTypes() throws Exception {
            when(cabinetDictionaryService.buildAll(anyString())).thenReturn(dictionariesWithCooktopTypes());

            mockMvc.perform(get("/dictionaries/all-options").param("lang", "pl"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cooktopTypes", hasSize(2)))
                    .andExpect(jsonPath("$.cooktopTypes[0].code").value("GAS"))
                    .andExpect(jsonPath("$.cooktopTypes[1].code").value("INDUCTION"));
        }
    }

    // ── GET /dictionaries/opening-types ───────────────────────────────────────

    @Nested
    @DisplayName("GET /dictionaries/opening-types (deprecated)")
    class GetOpeningTypesTests {

        @Test
        @DisplayName("Zwraca 200 OK z listą typów otwarcia")
        void returns200WithOpeningTypes() throws Exception {
            mockMvc.perform(get("/dictionaries/opening-types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("Zwraca 4 typy otwarcia (HANDLE, CLICK, MILLED, NONE)")
        void returnsFourOpeningTypes() throws Exception {
            mockMvc.perform(get("/dictionaries/opening-types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(4)));
        }

        @Test
        @DisplayName("Każdy typ ma pole code i label")
        void eachTypeHasCodeAndLabel() throws Exception {
            mockMvc.perform(get("/dictionaries/opening-types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].code").exists())
                    .andExpect(jsonPath("$[0].label").exists());
        }

        @Test
        @DisplayName("Zawiera kod HANDLE z opisem uchwytu")
        void containsHandleType() throws Exception {
            mockMvc.perform(get("/dictionaries/opening-types"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[?(@.code == 'HANDLE')].label").value("Uchwyt"));
        }

        @Test
        @DisplayName("Nie używa serwisu (endpoint oparty o enum)")
        void doesNotUseService() throws Exception {
            mockMvc.perform(get("/dictionaries/opening-types"))
                    .andExpect(status().isOk());

            // Weryfikacja że serwis nie był wywołany — endpoint mapuje enum bezpośrednio
            org.mockito.Mockito.verifyNoInteractions(cabinetDictionaryService);
        }
    }
}
