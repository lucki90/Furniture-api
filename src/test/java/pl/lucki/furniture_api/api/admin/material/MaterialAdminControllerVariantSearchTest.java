package pl.lucki.furniture_api.api.admin.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;
import pl.lucki.furniture_api.api.prices.UserComponentPriceService;

/**
 * Regresje wyszukiwania wariantów w MaterialAdminController: tekst + activeOnly muszą działać łącznie, a metadane
 * paginacji dotyczą zbioru spełniającego oba filtry.
 * <p>
 * Repozytoria są mockami modelującymi kontrakt zapytań (filtrowanie PRZED paginacją na stałym, posortowanym zbiorze).
 * Dowodzą wyboru właściwej ścieżki przez kontroler, ale NIE poprawności JPQL.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialAdminController — wyszukiwanie wariantów z activeOnly")
class MaterialAdminControllerVariantSearchTest {

    @Mock
    private BoardVariantRepository boardVariantRepository;
    @Mock
    private ComponentVariantRepository componentVariantRepository;
    @Mock
    private JobVariantRepository jobVariantRepository;
    @Mock
    private MaterialRepository materialRepository;
    @Mock
    private ComponentRepository componentRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private PriceCatalogService priceCatalogService;
    @Mock
    private PriceHistoryService priceHistoryService;
    @Mock
    private UserComponentPriceService userComponentPriceService;

    @InjectMocks
    private MaterialAdminController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
        lenient().when(priceCatalogService.findPricesBatch(anyList())).thenAnswer(inv -> {
            List<Long> ids = inv.getArgument(0);
            return ids.stream().collect(java.util.stream.Collectors.toMap(id -> id, id -> priceDto(id)));
        });
    }

    // ── fake catalogs (sorted like the production ORDER BY) ───────────────────

    private static boolean containsIgnoreCase(String value, String text) {
        return value.toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT));
    }

    private static <T> Page<T> slice(List<T> matching, Pageable pageable) {
        int from = (int) Math.min(pageable.getOffset(), matching.size());
        int to = Math.min(from + pageable.getPageSize(), matching.size());
        return new PageImpl<>(matching.subList(from, to), pageable, matching.size());
    }

    private static PriceEntryDto priceDto(Long id) {
        return PriceEntryDto.fromEntity(PriceEntryEntity.builder()
                .id(id).name("Price " + id).unit("m2").currentPrice(new BigDecimal("1.00")).build());
    }

    private static BoardVariantEntity board(long id, String materialCode, int thickness, boolean active) {
        return BoardVariantEntity.builder()
                .id(id)
                .material(MaterialEntity.builder().id(id).code(materialCode).translationKey("m." + id)
                        .densityKgDm3(new BigDecimal("0.72")).build())
                .thicknessMm(thickness).colorCode("WHITE").varnished(false)
                .priceEntryId(1000 + id).translationKey("b." + id).active(active).build();
    }

    private static ComponentVariantEntity component(long id, String componentCode, String modelCode, boolean active) {
        ComponentEntity c = new ComponentEntity();
        c.setId(id);
        c.setCode(componentCode);
        c.setTranslationKey("c." + id);
        ComponentVariantEntity e = new ComponentVariantEntity();
        e.setId(id);
        e.setComponent(c);
        e.setModelCode(modelCode);
        e.setPriceEntryId(2000 + id);
        e.setIsActive(active);
        return e;
    }

    private static JobVariantEntity job(long id, String jobCode, String variantCode, boolean active) {
        JobEntity j = new JobEntity();
        j.setId(id);
        j.setCode(jobCode);
        j.setTranslationKey("j." + id);
        JobVariantEntity e = new JobVariantEntity();
        e.setId(id);
        e.setJob(j);
        e.setVariantCode(variantCode);
        e.setUnit("m2");
        e.setPriceEntryId(3000 + id);
        e.setIsActive(active);
        return e;
    }

    /** Sorted by material code, thickness. Material "CHIPBOARD" has 3 active and 2 inactive variants. */
    private static final List<BoardVariantEntity> BOARDS = List.of(
            board(1, "CHIPBOARD", 8, true),
            board(2, "CHIPBOARD", 10, false),
            board(3, "CHIPBOARD", 16, true),
            board(4, "CHIPBOARD", 18, false),
            board(5, "CHIPBOARD", 25, true),
            board(6, "MDF", 18, true),
            board(7, "MDF", 22, false));

    /**
     * Sorted by component code, model code. "blum" matches by parent code (BLUM_HINGE) and, in the other branch of the
     * OR, by variant code (RAIL_BLUM_X belongs to HETTICH_RAIL).
     */
    private static final List<ComponentVariantEntity> COMPONENTS = List.of(
            component(1, "BLUM_HINGE", "BLUM_110", true),
            component(2, "BLUM_HINGE", "BLUM_95", false),
            component(3, "BLUM_HINGE", "BLUM_STD", true),
            component(4, "HETTICH_RAIL", "RAIL_50", true),
            component(5, "HETTICH_RAIL", "RAIL_BLUM_X", false),
            component(6, "HETTICH_RAIL", "RAIL_BLUM_Y", true),
            component(7, "OTHER", "OTHER_1", true));

    private static final List<JobVariantEntity> JOBS = List.of(
            job(1, "CUTTING", "CUTTING_10", false),
            job(2, "CUTTING", "CUTTING_18", true),
            job(3, "CUTTING", "CUTTING_25", true),
            job(4, "EDGING", "EDGING_CUT_X", false),
            job(5, "EDGING", "EDGING_CUT_Y", true),
            job(6, "EDGING", "EDGING_PLAIN", true));

    private static Predicate<BoardVariantEntity> boardMatches(String code) {
        return v -> containsIgnoreCase(v.getMaterial().getCode(), code);
    }

    private static Predicate<ComponentVariantEntity> componentMatches(String text) {
        return v -> containsIgnoreCase(v.getComponent().getCode(), text) || containsIgnoreCase(v.getModelCode(), text);
    }

    private static Predicate<JobVariantEntity> jobMatches(String text) {
        return v -> containsIgnoreCase(v.getJob().getCode(), text) || containsIgnoreCase(v.getVariantCode(), text);
    }

    @BeforeEach
    void stubRepositories() {
        // Dotychczasowe zapytania wyszukujące — nie filtrują aktywności.
        lenient().when(boardVariantRepository.searchByMaterialCode(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        BOARDS.stream().filter(boardMatches(inv.getArgument(0))).toList(), inv.getArgument(1)));
        lenient().when(componentVariantRepository.searchByCodeOrModel(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        COMPONENTS.stream().filter(componentMatches(inv.getArgument(0))).toList(),
                        inv.getArgument(1)));
        lenient().when(jobVariantRepository.searchByCodeOrVariant(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        JOBS.stream().filter(jobMatches(inv.getArgument(0))).toList(), inv.getArgument(1)));
        // Nowe zapytania: ten sam tekst AND aktywność, stosowane przed paginacją.
        lenient().when(boardVariantRepository.searchActiveByMaterialCode(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        BOARDS.stream().filter(boardMatches(inv.getArgument(0)))
                                .filter(BoardVariantEntity::isActive).toList(), inv.getArgument(1)));
        lenient().when(componentVariantRepository.searchActiveByCodeOrModel(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        COMPONENTS.stream().filter(componentMatches(inv.getArgument(0)))
                                .filter(ComponentVariantEntity::getIsActive).toList(), inv.getArgument(1)));
        lenient().when(jobVariantRepository.searchActiveByCodeOrVariant(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(Pageable.class))).thenAnswer(inv -> slice(
                        JOBS.stream().filter(jobMatches(inv.getArgument(0)))
                                .filter(JobVariantEntity::getIsActive).toList(), inv.getArgument(1)));
        lenient().when(boardVariantRepository.findAllPaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(BOARDS, inv.getArgument(0)));
        lenient().when(boardVariantRepository.findAllActivePaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(BOARDS.stream().filter(BoardVariantEntity::isActive).toList(),
                        inv.getArgument(0)));
        lenient().when(componentVariantRepository.findAllPaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(COMPONENTS, inv.getArgument(0)));
        lenient().when(componentVariantRepository.findAllActivePaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(COMPONENTS.stream().filter(ComponentVariantEntity::getIsActive).toList(),
                        inv.getArgument(0)));
        lenient().when(jobVariantRepository.findAllPaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(JOBS, inv.getArgument(0)));
        lenient().when(jobVariantRepository.findAllActivePaged(org.mockito.ArgumentMatchers.any(Pageable.class)))
                .thenAnswer(inv -> slice(JOBS.stream().filter(JobVariantEntity::getIsActive).toList(),
                        inv.getArgument(0)));
    }

    // ── BOARD ─────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/board-variants")
    class BoardVariants {

        @Test
        @DisplayName("materialCode + activeOnly=true — tylko aktywne")
        void searchWithActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants")
                            .param("materialCode", "chip").param("activeOnly", "true").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3, 5)))
                    .andExpect(jsonPath("$.totalElements").value(3));
        }

        @Test
        @DisplayName("materialCode + activeOnly=false — aktywne i nieaktywne")
        void searchWithoutActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants")
                            .param("materialCode", "CHIP").param("activeOnly", "false").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[*].id", contains(1, 2, 3, 4, 5)))
                    .andExpect(jsonPath("$.totalElements").value(5));
        }

        @Test
        @DisplayName("brak/blank materialCode — zachowanie jak dotąd (activeOnly true/false)")
        void blankSearchBehavesAsBefore() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants").param("materialCode", "  ")
                            .param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3, 5, 6)));
            mockMvc.perform(get("/admin/materials/board-variants").param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3, 5, 6)));
            mockMvc.perform(get("/admin/materials/board-variants").param("activeOnly", "false").param("size", "10"))
                    .andExpect(jsonPath("$.totalElements").value(7));
        }

        @Test
        @DisplayName("brak dopasowań — pusta strona")
        void noMatches() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants")
                            .param("materialCode", "NOPE").param("activeOnly", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", empty()))
                    .andExpect(jsonPath("$.totalElements").value(0));
        }

        @Test
        @DisplayName("paginacja — total/totalPages dotyczą aktywnych, kolejne strony nie gubią rekordów")
        void paginationOverActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants").param("materialCode", "CHIP")
                            .param("activeOnly", "true").param("page", "0").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3)))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2))
                    .andExpect(jsonPath("$.number").value(0));
            mockMvc.perform(get("/admin/materials/board-variants").param("materialCode", "CHIP")
                            .param("activeOnly", "true").param("page", "1").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(5)))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.number").value(1));
        }

        @Test
        @DisplayName("batch cen zawiera id tylko zwróconych wariantów")
        void priceBatchContainsReturnedIdsOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/board-variants")
                    .param("materialCode", "CHIP").param("activeOnly", "true").param("size", "10"));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Long>> ids = ArgumentCaptor.forClass(List.class);
            verify(priceCatalogService).findPricesBatch(ids.capture());
            assertThat(ids.getValue()).containsExactlyInAnyOrder(1001L, 1003L, 1005L);
        }
    }

    // ── COMPONENT ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/component-variants")
    class ComponentVariants {

        @Test
        @DisplayName("search po kodzie rodzica + activeOnly=true — bez nieaktywnych")
        void parentCodeWithActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants")
                            .param("search", "hettich").param("activeOnly", "true").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[*].id", contains(4, 6)))
                    .andExpect(jsonPath("$.totalElements").value(2));
        }

        @Test
        @DisplayName("search po kodzie wariantu + activeOnly=true — nieaktywny z gałęzi OR nie wraca")
        void variantCodeWithActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants")
                            .param("search", "blum").param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3, 6)))
                    .andExpect(jsonPath("$.totalElements").value(3));
        }

        @Test
        @DisplayName("search + activeOnly=false — aktywne i nieaktywne z obu gałęzi")
        void searchWithoutActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants")
                            .param("search", "BLUM").param("activeOnly", "false").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 2, 3, 5, 6)))
                    .andExpect(jsonPath("$.totalElements").value(5));
        }

        @Test
        @DisplayName("brak/blank search — zachowanie jak dotąd")
        void blankSearchBehavesAsBefore() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants").param("search", " ")
                            .param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3, 4, 6, 7)));
            mockMvc.perform(get("/admin/materials/component-variants").param("activeOnly", "false")
                            .param("size", "10"))
                    .andExpect(jsonPath("$.totalElements").value(7));
        }

        @Test
        @DisplayName("brak dopasowań — pusta strona")
        void noMatches() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants")
                            .param("search", "NOPE").param("activeOnly", "true"))
                    .andExpect(jsonPath("$.content", empty()))
                    .andExpect(jsonPath("$.totalElements").value(0));
        }

        @Test
        @DisplayName("paginacja — total/totalPages dotyczą aktywnych dopasowań, nie gubi rekordów")
        void paginationOverActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants").param("search", "blum")
                            .param("activeOnly", "true").param("page", "0").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 3)))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2));
            mockMvc.perform(get("/admin/materials/component-variants").param("search", "blum")
                            .param("activeOnly", "true").param("page", "1").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(6)))
                    .andExpect(jsonPath("$.number").value(1));
        }

        @Test
        @DisplayName("batch cen zawiera id tylko zwróconych wariantów")
        void priceBatchContainsReturnedIdsOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/component-variants")
                    .param("search", "blum").param("activeOnly", "true").param("size", "10"));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Long>> ids = ArgumentCaptor.forClass(List.class);
            verify(priceCatalogService).findPricesBatch(ids.capture());
            assertThat(ids.getValue()).containsExactlyInAnyOrder(2001L, 2003L, 2006L);
        }
    }

    // ── JOB ───────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/job-variants")
    class JobVariants {

        @Test
        @DisplayName("search po kodzie rodzica + activeOnly=true — bez nieaktywnych")
        void parentCodeWithActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants")
                            .param("search", "cutting").param("activeOnly", "true").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[*].id", contains(2, 3)))
                    .andExpect(jsonPath("$.totalElements").value(2));
        }

        @Test
        @DisplayName("search po kodzie wariantu + activeOnly=true — nieaktywny z gałęzi OR nie wraca")
        void variantCodeWithActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants")
                            .param("search", "cut").param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(2, 3, 5)))
                    .andExpect(jsonPath("$.totalElements").value(3));
        }

        @Test
        @DisplayName("search + activeOnly=false — aktywne i nieaktywne z obu gałęzi")
        void searchWithoutActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants")
                            .param("search", "CUT").param("activeOnly", "false").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(1, 2, 3, 4, 5)))
                    .andExpect(jsonPath("$.totalElements").value(5));
        }

        @Test
        @DisplayName("brak/blank search — zachowanie jak dotąd")
        void blankSearchBehavesAsBefore() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants").param("search", "")
                            .param("activeOnly", "true").param("size", "10"))
                    .andExpect(jsonPath("$.content[*].id", contains(2, 3, 5, 6)));
            mockMvc.perform(get("/admin/materials/job-variants").param("activeOnly", "false").param("size", "10"))
                    .andExpect(jsonPath("$.totalElements").value(6));
        }

        @Test
        @DisplayName("brak dopasowań — pusta strona")
        void noMatches() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants")
                            .param("search", "NOPE").param("activeOnly", "true"))
                    .andExpect(jsonPath("$.content", empty()))
                    .andExpect(jsonPath("$.totalElements").value(0));
        }

        @Test
        @DisplayName("paginacja — total/totalPages dotyczą aktywnych dopasowań, nie gubi rekordów")
        void paginationOverActiveOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants").param("search", "cut")
                            .param("activeOnly", "true").param("page", "0").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(2, 3)))
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(2));
            mockMvc.perform(get("/admin/materials/job-variants").param("search", "cut")
                            .param("activeOnly", "true").param("page", "1").param("size", "2"))
                    .andExpect(jsonPath("$.content[*].id", contains(5)))
                    .andExpect(jsonPath("$.number").value(1));
        }

        @Test
        @DisplayName("batch cen zawiera id tylko zwróconych wariantów")
        void priceBatchContainsReturnedIdsOnly() throws Exception {
            mockMvc.perform(get("/admin/materials/job-variants")
                    .param("search", "cut").param("activeOnly", "true").param("size", "10"));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<Long>> ids = ArgumentCaptor.forClass(List.class);
            verify(priceCatalogService).findPricesBatch(ids.capture());
            assertThat(ids.getValue()).containsExactlyInAnyOrder(3002L, 3003L, 3005L);
        }
    }
}
