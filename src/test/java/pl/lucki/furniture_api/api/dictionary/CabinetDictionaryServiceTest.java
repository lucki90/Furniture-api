package pl.lucki.furniture_api.api.dictionary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.dictionary.dto.AllDictionariesResponse;
import pl.lucki.furniture_api.api.dictionary.dto.DictionaryItemResponse;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * Unit tests for CabinetDictionaryService — budowanie słowników, normalizacja języka.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CabinetDictionaryService")
class CabinetDictionaryServiceTest {

    @Mock
    private TranslationService translationService;

    private CabinetDictionaryService service;

    @BeforeEach
    void setUp() {
        service = new CabinetDictionaryService(translationService);
        // Domyślnie translate zwraca kod jako etykietę (fallback)
        when(translationService.translate(anyString(), anyString()))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    // ── normalizeLang ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Normalizacja języka")
    class NormalizeLangTests {

        @Test
        @DisplayName("lang='pl' → przekazuje 'PL' do TranslationService")
        void langLowercase_normalizedToUppercase() {
            service.buildAll("pl");
            verify(translationService, atLeastOnce()).translate(anyString(), eq("PL"));
        }

        @Test
        @DisplayName("lang='en' → przekazuje 'EN' do TranslationService")
        void langEn_normalizedToEN() {
            service.buildAll("en");
            verify(translationService, atLeastOnce()).translate(anyString(), eq("EN"));
        }

        @Test
        @DisplayName("lang='PL' (już uppercase) → przekazuje 'PL'")
        void langAlreadyUppercase_passedAsIs() {
            service.buildAll("PL");
            verify(translationService, atLeastOnce()).translate(anyString(), eq("PL"));
        }

        @Test
        @DisplayName("lang=null → domyślnie 'PL'")
        void nullLang_defaultsToPL() {
            service.buildAll(null);
            verify(translationService, atLeastOnce()).translate(anyString(), eq("PL"));
        }

        @Test
        @DisplayName("lang='' (pusty string) → domyślnie 'PL'")
        void blankLang_defaultsToPL() {
            service.buildAll("");
            verify(translationService, atLeastOnce()).translate(anyString(), eq("PL"));
        }

        @Test
        @DisplayName("lang='  ' (same spacje) → domyślnie 'PL'")
        void whitespaceOnlyLang_defaultsToPL() {
            service.buildAll("  ");
            verify(translationService, atLeastOnce()).translate(anyString(), eq("PL"));
        }
    }

    // ── buildAll — struktura odpowiedzi ──────────────────────────────────────

    @Nested
    @DisplayName("buildAll() — struktura AllDictionariesResponse")
    class BuildAllStructureTests {

        @Test
        @DisplayName("Odpowiedź nie jest null")
        void response_notNull() {
            assertThat(service.buildAll("pl")).isNotNull();
        }

        @Test
        @DisplayName("Wszystkie 21 pól słownikowych nie są null")
        void allDictionaryFields_notNull() {
            AllDictionariesResponse resp = service.buildAll("pl");

            assertThat(resp.getCooktopTypes()).isNotNull();
            assertThat(resp.getCooktopFrontTypes()).isNotNull();
            assertThat(resp.getSinkFrontTypes()).isNotNull();
            assertThat(resp.getHoodFrontTypes()).isNotNull();
            assertThat(resp.getOvenHeightTypes()).isNotNull();
            assertThat(resp.getOvenLowerSectionTypes()).isNotNull();
            assertThat(resp.getFridgeSectionTypes()).isNotNull();
            assertThat(resp.getFridgeFreestandingTypes()).isNotNull();
            assertThat(resp.getDrawerModels()).isNotNull();
            assertThat(resp.getOpeningTypes()).isNotNull();
            assertThat(resp.getFrontMountingTypes()).isNotNull();
            assertThat(resp.getCountertopMaterials()).isNotNull();
            assertThat(resp.getCountertopJoints()).isNotNull();
            assertThat(resp.getCountertopEdges()).isNotNull();
            assertThat(resp.getCountertopThicknesses()).isNotNull();
            assertThat(resp.getPlinthMaterials()).isNotNull();
            assertThat(resp.getFeetTypes()).isNotNull();
            assertThat(resp.getCornerMechanisms()).isNotNull();
            assertThat(resp.getSegmentTypes()).isNotNull();
            assertThat(resp.getEnclosureTypes()).isNotNull();
            assertThat(resp.getLiftMechanismTypes()).isNotNull();
        }

        @Test
        @DisplayName("cooktopTypes: INDUCTION, GAS — 2 elementy w tej kolejności")
        void cooktopTypes_correctCodesAndSize() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getCooktopTypes()).hasSize(2);
            assertThat(resp.getCooktopTypes().get(0).code()).isEqualTo("INDUCTION");
            assertThat(resp.getCooktopTypes().get(1).code()).isEqualTo("GAS");
        }

        @Test
        @DisplayName("openingTypes: 4 elementy (HANDLE, CLICK, MILLED, NONE)")
        void openingTypes_fourElements() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getOpeningTypes()).hasSize(4);
        }

        @Test
        @DisplayName("frontMountingTypes: OVERLAY, INSET")
        void frontMountingTypes_correctCodes() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getFrontMountingTypes().stream().map(DictionaryItemResponse::code).toList())
                    .containsExactly("OVERLAY", "INSET");
        }

        @Test
        @DisplayName("sinkFrontTypes: ONE_DOOR, TWO_DOORS, DRAWER")
        void sinkFrontTypes_threeElements() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getSinkFrontTypes()).hasSize(3);
            assertThat(resp.getSinkFrontTypes().stream().map(DictionaryItemResponse::code).toList())
                    .containsExactly("ONE_DOOR", "TWO_DOORS", "DRAWER");
        }

        @Test
        @DisplayName("cornerMechanisms: 9 elementów (po split MAGIC_CORNER→COMFORT/STANDARD, LE_MANS→I/II)")
        void cornerMechanisms_nineElements() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getCornerMechanisms()).hasSize(9);
        }

        @Test
        @DisplayName("Każdy element ma pole code i label (label pochodzi z TranslationService)")
        void eachItem_hasCodeAndLabel() {
            when(translationService.translate(eq("COOKTOP_TYPE.INDUCTION"), anyString()))
                    .thenReturn("Płyta indukcyjna");

            AllDictionariesResponse resp = service.buildAll("pl");
            DictionaryItemResponse induction = resp.getCooktopTypes().get(0);

            assertThat(induction.code()).isEqualTo("INDUCTION");
            assertThat(induction.label()).isEqualTo("Płyta indukcyjna");
        }

        @Test
        @DisplayName("fridgeSectionTypes: ONE_DOOR, TWO_DOORS — 2 elementy")
        void fridgeSectionTypes_twoElements() {
            AllDictionariesResponse resp = service.buildAll("en");
            assertThat(resp.getFridgeSectionTypes()).hasSize(2);
        }

        @Test
        @DisplayName("enclosureTypes: 4 elementy (NONE, SIDE_PLATE_WITH_PLINTH, SIDE_PLATE_TO_FLOOR, PARALLEL_FILLER_STRIP)")
        void enclosureTypes_fourElements() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getEnclosureTypes()).hasSize(4);
        }

        @Test
        @DisplayName("liftMechanismTypes: 4 elementy (GAS_GTV, AVENTOS_HK_TOP, AVENTOS_HK_S, AVENTOS_HF_TOP)")
        void liftMechanismTypes_fourElements() {
            AllDictionariesResponse resp = service.buildAll("pl");
            assertThat(resp.getLiftMechanismTypes()).hasSize(4);
            assertThat(resp.getLiftMechanismTypes().stream().map(DictionaryItemResponse::code).toList())
                    .containsExactly("GAS_GTV", "AVENTOS_HK_TOP", "AVENTOS_HK_S", "AVENTOS_HF_TOP");
        }
    }
}
