package pl.lucki.furniture_api.api.admin.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.BulkPriceUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.ComponentVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.ComponentVariantUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.JobVariantCreateRequest;
import pl.lucki.furniture_api.api.prices.UserComponentPriceService;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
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

/**
 * Unit tests for MaterialAdminController — CRUD dla wariantów płyt, komponentów, robocizny oraz bulk update cen.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialAdminController")
class MaterialAdminControllerTest {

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
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private MaterialEntity materialEntity() {
        return MaterialEntity.builder()
                .id(1L)
                .code("CHIPBOARD")
                .translationKey("material.chipboard")
                .densityKgDm3(new BigDecimal("0.72"))
                .build();
    }

    private BoardVariantEntity boardVariantEntity() {
        return BoardVariantEntity.builder()
                .id(10L)
                .material(materialEntity())
                .thicknessMm(18)
                .colorCode("WHITE")
                .varnished(false)
                .priceEntryId(100L)
                .translationKey("board.white.18")
                .active(true)
                .build();
    }

    private ComponentEntity componentEntity() {
        ComponentEntity c = new ComponentEntity();
        c.setId(2L);
        c.setCode("BLUM_HINGE");
        c.setTranslationKey("component.blum_hinge");
        return c;
    }

    private ComponentVariantEntity componentVariantEntity() {
        ComponentVariantEntity e = new ComponentVariantEntity();
        e.setId(20L);
        e.setComponent(componentEntity());
        e.setModelCode("BLUM_110");
        e.setAdditionalInfo("110° otwarcia");
        e.setPriceEntryId(200L);
        e.setTranslationKey("hinge.blum.110");
        e.setIsActive(true);
        return e;
    }

    private JobEntity jobEntity() {
        JobEntity j = new JobEntity();
        j.setId(3L);
        j.setCode("CUTTING");
        j.setTranslationKey("job.cutting");
        return j;
    }

    private JobVariantEntity jobVariantEntity() {
        JobVariantEntity e = new JobVariantEntity();
        e.setId(30L);
        e.setJob(jobEntity());
        e.setVariantCode("CUTTING_18");
        e.setUnit("m2");
        e.setPriceEntryId(300L);
        e.setIsActive(true);
        return e;
    }

    private PriceEntryDto priceDto(Long id, BigDecimal price) {
        PriceEntryEntity entity = PriceEntryEntity.builder()
                .id(id)
                .name("Price " + id)
                .unit("m2")
                .currentPrice(price)
                .build();
        return PriceEntryDto.fromEntity(entity);
    }

    // ── BOARD VARIANTS ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/board-variants")
    class ListBoardVariantsTests {

        @Test
        @DisplayName("Zwraca stronę wariantów płyt")
        void returnsPaginatedBoardVariants() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            Page<BoardVariantEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);

            when(boardVariantRepository.findAllPaged(any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, priceDto(100L, new BigDecimal("45.00"))));

            mockMvc.perform(get("/admin/materials/board-variants"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(10))
                    .andExpect(jsonPath("$.content[0].materialCode").value("CHIPBOARD"))
                    .andExpect(jsonPath("$.content[0].thicknessMm").value(18))
                    .andExpect(jsonPath("$.content[0].colorCode").value("WHITE"))
                    .andExpect(jsonPath("$.content[0].currentPrice").value(45.00));
        }

        @Test
        @DisplayName("Filtrowanie po materialCode — używa searchByMaterialCode")
        void filterByMaterialCode_usesSearchRepo() throws Exception {
            Page<BoardVariantEntity> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
            when(boardVariantRepository.searchByMaterialCode(eq("CHIP"), any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            mockMvc.perform(get("/admin/materials/board-variants").param("materialCode", "CHIP"))
                    .andExpect(status().isOk());

            verify(boardVariantRepository).searchByMaterialCode(eq("CHIP"), any(Pageable.class));
        }

        @Test
        @DisplayName("activeOnly=true — używa findAllActivePaged")
        void activeOnly_usesActivePaged() throws Exception {
            Page<BoardVariantEntity> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
            when(boardVariantRepository.findAllActivePaged(any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            mockMvc.perform(get("/admin/materials/board-variants").param("activeOnly", "true"))
                    .andExpect(status().isOk());

            verify(boardVariantRepository).findAllActivePaged(any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("GET /admin/materials/board-variants/{id}")
    class GetBoardVariantByIdTests {

        @Test
        @DisplayName("Istniejący wariant — zwraca 200 z danymi")
        void existingVariant_returns200() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(get("/admin/materials/board-variants/10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.colorCode").value("WHITE"))
                    .andExpect(jsonPath("$.active").value(true));
        }

        @Test
        @DisplayName("Nieistniejący wariant — rzuca wyjątek")
        void notFound_returns404() throws Exception {
            when(boardVariantRepository.findById(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/admin/materials/board-variants/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ex.board.variant.not.found"));
        }
    }

    @Nested
    @DisplayName("POST /admin/materials/board-variants")
    class CreateBoardVariantTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 201 Created")
        void validRequest_returns201() throws Exception {
            BoardVariantCreateRequest request = BoardVariantCreateRequest.builder()
                    .materialId(1L)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .varnished(false)
                    .densityKgDm3(new BigDecimal("0.72"))
                    .currentPrice(new BigDecimal("45.00"))
                    .build();

            BoardVariantEntity saved = boardVariantEntity();
            PriceEntryEntity savedPrice = PriceEntryEntity.builder().id(100L).name("test").unit("m2")
                    .currentPrice(new BigDecimal("45.00")).build();
            when(materialRepository.findById(1L)).thenReturn(Optional.of(materialEntity()));
            when(priceCatalogService.save(any())).thenReturn(savedPrice);
            when(boardVariantRepository.save(any())).thenReturn(saved);
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(post("/admin/materials/board-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.materialCode").value("CHIPBOARD"));
        }

        @Test
        @DisplayName("Nieistniejący materialId — rzuca wyjątek")
        void unknownMaterial_returns404() throws Exception {
            BoardVariantCreateRequest request = BoardVariantCreateRequest.builder()
                    .materialId(999L)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .currentPrice(new BigDecimal("45.00"))
                    .build();

            when(materialRepository.findById(999L)).thenReturn(Optional.empty());

            mockMvc.perform(post("/admin/materials/board-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ex.material.not.found"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"#GGGGGG", "red", "#123", "ABCDEF", "", " ", " #FFFFFF", "#FFFFFF ", "#1234567"})
        @DisplayName("Nieprawidłowy colorHex — 400 z błędem colorHex i bez zapisu")
        void invalidColorHex_returns400WithoutPersistence(String colorHex) throws Exception {
            BoardVariantCreateRequest request = BoardVariantCreateRequest.builder()
                    .materialId(1L)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .currentPrice(new BigDecimal("45.00"))
                    .colorHex(colorHex)
                    .build();

            mockMvc.perform(post("/admin/materials/board-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'colorHex')].code")
                            .value(hasItem("ex.board.variant.color.hex.invalid")));

            verifyNoInteractions(materialRepository, boardVariantRepository, priceCatalogService, priceHistoryService);
        }

        @ParameterizedTest
        @ValueSource(strings = {"#000000", "#FFFFFF", "#ffffff", "#aBcDeF"})
        @DisplayName("Poprawny colorHex — 201 i dokładny kolor zapisany bez zmian")
        void validColorHex_returns201AndPersistsExactValue(String colorHex) throws Exception {
            BoardVariantCreateRequest request = BoardVariantCreateRequest.builder()
                    .materialId(1L)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .currentPrice(new BigDecimal("45.00"))
                    .colorHex(colorHex)
                    .build();

            PriceEntryEntity savedPrice = PriceEntryEntity.builder().id(100L).name("test").unit("m2")
                    .currentPrice(new BigDecimal("45.00")).build();
            when(materialRepository.findById(1L)).thenReturn(Optional.of(materialEntity()));
            when(priceCatalogService.save(any())).thenReturn(savedPrice);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(post("/admin/materials/board-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.colorHex").value(colorHex));

            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            assertThat(captor.getValue().getColorHex()).isEqualTo(colorHex);
        }

        @Test
        @DisplayName("Brak colorHex — 201 i brak koloru")
        void omittedColorHex_returns201() throws Exception {
            BoardVariantCreateRequest request = BoardVariantCreateRequest.builder()
                    .materialId(1L)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .currentPrice(new BigDecimal("45.00"))
                    .build();

            PriceEntryEntity savedPrice = PriceEntryEntity.builder().id(100L).name("test").unit("m2")
                    .currentPrice(new BigDecimal("45.00")).build();
            when(materialRepository.findById(1L)).thenReturn(Optional.of(materialEntity()));
            when(priceCatalogService.save(any())).thenReturn(savedPrice);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(post("/admin/materials/board-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }
    }

    @Nested
    @DisplayName("PUT /admin/materials/board-variants/{id}")
    class UpdateBoardVariantTests {

        @Test
        @DisplayName("Aktualizacja colorCode — zwraca 200 OK ze zaktualizowanymi danymi")
        void updatesColorCode_returns200() throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder()
                    .colorCode("ANTHRACITE")
                    .build();

            BoardVariantEntity entity = boardVariantEntity();
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorCode").value("ANTHRACITE"));
        }

        @Test
        @DisplayName("Deaktywacja wariantu (active=false) — 200 OK")
        void deactivatesVariant_returns200() throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder()
                    .active(false)
                    .build();

            BoardVariantEntity entity = boardVariantEntity();
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.active").value(false));
        }

        @ParameterizedTest
        @ValueSource(strings = {"#GGGGGG", "red", "#123", "ABCDEF", "", " ", " #FFFFFF", "#FFFFFF ", "#1234567"})
        @DisplayName("Nieprawidłowy colorHex — 400 z błędem colorHex i bez find/save")
        void invalidColorHex_returns400WithoutPersistence(String colorHex) throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder()
                    .currentPrice(new BigDecimal("50.00"))
                    .colorHex(colorHex)
                    .build();

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'colorHex')].code")
                            .value(hasItem("ex.board.variant.color.hex.invalid")));

            verifyNoInteractions(boardVariantRepository, priceCatalogService, priceHistoryService);
        }

        @ParameterizedTest
        @ValueSource(strings = {"#000000", "#FFFFFF", "#ffffff", "#aBcDeF"})
        @DisplayName("Poprawny colorHex — 200 i dokładny kolor")
        void validColorHex_returns200AndPersistsExactValue(String colorHex) throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder().colorHex(colorHex).build();

            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(boardVariantEntity()));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorHex").value(colorHex));
        }

        @Test
        @DisplayName("Brak colorHex w PUT — zachowuje istniejący kolor")
        void omittedColorHex_keepsExistingColor() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            entity.setColorHex("#aBcDeF");
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder().colorCode("ANTHRACITE").build();

            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorHex").value("#aBcDeF"));
        }

        @Test
        @DisplayName("Jawny null colorHex w PUT — zachowuje istniejący kolor")
        void nullColorHex_keepsExistingColor() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            entity.setColorHex("#123456");

            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"colorHex\":null,\"colorCode\":\"ANTHRACITE\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorHex").value("#123456"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "   ", "\t", "\n", " \t\r\n ", "\u00A0"})
        @DisplayName("Pusty/biały colorCode — 400 z błędem colorCode i bez find/save/ceny")
        void blankColorCode_returns400WithoutPersistence(String colorCode) throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder()
                    .currentPrice(new BigDecimal("50.00"))
                    .colorCode(colorCode)
                    .build();

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'colorCode')].code")
                            .value(hasItem("ex.board.variant.color.code.blank")));

            verifyNoInteractions(boardVariantRepository, priceCatalogService, priceHistoryService);
        }

        @ParameterizedTest
        @ValueSource(strings = {"anthracite", " Custom code ", "a", "WHITE\n2"})
        @DisplayName("Poprawny colorCode — 200 i dokładna wartość bez trim/uppercase")
        void validColorCode_isPersistedExactly(String colorCode) throws Exception {
            BoardVariantUpdateRequest request = BoardVariantUpdateRequest.builder().colorCode(colorCode).build();

            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(boardVariantEntity()));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorCode").value(colorCode));
        }

        @Test
        @DisplayName("colorCode: 100 znaków OK, 101 znaków — 400 bez find/save")
        void colorCodeLengthLimit() throws Exception {
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(boardVariantEntity()));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("colorCode", "C".repeat(100)))))
                    .andExpect(status().isOk());

            org.mockito.Mockito.clearInvocations(boardVariantRepository, priceCatalogService);

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("colorCode", "C".repeat(101)))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'colorCode')]").exists());

            verifyNoInteractions(boardVariantRepository, priceCatalogService, priceHistoryService);
        }

        @Test
        @DisplayName("Brak/null colorCode — zachowuje stary kod, aktualizuje pozostałe pola")
        void omittedOrNullColorCode_keepsExistingCode() throws Exception {
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(boardVariantEntity()));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(100L)).thenReturn(priceDto(100L, new BigDecimal("45.00")));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"active\":false}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorCode").value("WHITE"))
                    .andExpect(jsonPath("$.active").value(false));

            mockMvc.perform(put("/admin/materials/board-variants/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"colorCode\":null,\"currentPrice\":50.00}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.colorCode").value("WHITE"));

            verify(priceCatalogService).updatePrice(100L, new BigDecimal("50.00"));
        }
    }

    @Nested
    @DisplayName("DELETE /admin/materials/board-variants/{id}")
    class DeleteBoardVariantTests {

        @Test
        @DisplayName("Soft delete — zwraca 204 No Content")
        void softDelete_returns204() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenReturn(entity);

            mockMvc.perform(delete("/admin/materials/board-variants/10"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Ustawia active=false przed zapisem")
        void setsActiveFalseBeforeSave() throws Exception {
            BoardVariantEntity entity = boardVariantEntity();
            when(boardVariantRepository.findById(10L)).thenReturn(Optional.of(entity));
            when(boardVariantRepository.save(any())).thenReturn(entity);

            mockMvc.perform(delete("/admin/materials/board-variants/10"))
                    .andExpect(status().isNoContent());

            verify(boardVariantRepository).save(any(BoardVariantEntity.class));
        }
    }

    // ── COMPONENT VARIANTS ────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/component-variants")
    class ListComponentVariantsTests {

        @Test
        @DisplayName("Zwraca stronę wariantów komponentów")
        void returnsPaginatedComponentVariants() throws Exception {
            ComponentVariantEntity entity = componentVariantEntity();
            Page<ComponentVariantEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);

            when(componentVariantRepository.findAllPaged(any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(200L, priceDto(200L, new BigDecimal("2.50"))));

            mockMvc.perform(get("/admin/materials/component-variants"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(20))
                    .andExpect(jsonPath("$.content[0].modelCode").value("BLUM_110"))
                    .andExpect(jsonPath("$.content[0].currentPrice").value(2.50));
        }
    }

    @Nested
    @DisplayName("POST /admin/materials/component-variants")
    class CreateComponentVariantTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 201 Created")
        void validRequest_returns201() throws Exception {
            ComponentVariantCreateRequest request = ComponentVariantCreateRequest.builder()
                    .componentId(2L)
                    .modelCode("BLUM_110")
                    .currentPrice(new BigDecimal("2.50"))
                    .build();

            PriceEntryEntity savedPriceEntry = PriceEntryEntity.builder().id(200L).name("BLUM_HINGE BLUM_110")
                    .unit("szt").currentPrice(new BigDecimal("2.50")).build();
            when(priceCatalogService.save(any())).thenReturn(savedPriceEntry);

            ComponentVariantEntity saved = componentVariantEntity();
            when(componentRepository.findById(2L)).thenReturn(Optional.of(componentEntity()));
            when(componentVariantRepository.save(any())).thenReturn(saved);
            when(priceCatalogService.getById(200L)).thenReturn(priceDto(200L, new BigDecimal("2.50")));

            mockMvc.perform(post("/admin/materials/component-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(20))
                    .andExpect(jsonPath("$.modelCode").value("BLUM_110"));
        }
    }

    @Nested
    @DisplayName("PUT /admin/materials/component-variants/{id}")
    class UpdateComponentVariantTests {

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "   ", "\t", "\n", " \t\r\n ", "\u00A0"})
        @DisplayName("Pusty/biały modelCode — 400 z błędem modelCode i bez find/save/ceny")
        void blankModelCode_returns400WithoutPersistence(String modelCode) throws Exception {
            ComponentVariantUpdateRequest request = ComponentVariantUpdateRequest.builder()
                    .currentPrice(new BigDecimal("50.00"))
                    .modelCode(modelCode)
                    .build();

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'modelCode')].code")
                            .value(hasItem("ex.component.variant.model.code.blank")));

            verifyNoInteractions(componentVariantRepository, priceCatalogService, priceHistoryService);
        }

        @ParameterizedTest
        @ValueSource(strings = {"custom_model", " Custom Model ", "a", "BLUM\n2"})
        @DisplayName("Poprawny modelCode — 200 i dokładna wartość bez trim/uppercase")
        void validModelCode_isPersistedExactly(String modelCode) throws Exception {
            ComponentVariantUpdateRequest request = ComponentVariantUpdateRequest.builder().modelCode(modelCode).build();

            when(componentVariantRepository.findById(20L)).thenReturn(Optional.of(componentVariantEntity()));
            when(componentVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(200L)).thenReturn(priceDto(200L, new BigDecimal("10.00")));

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.modelCode").value(modelCode));
        }

        @Test
        @DisplayName("modelCode: 100 znaków OK, 101 znaków — 400 bez find/save")
        void modelCodeLengthLimit() throws Exception {
            when(componentVariantRepository.findById(20L)).thenReturn(Optional.of(componentVariantEntity()));
            when(componentVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(200L)).thenReturn(priceDto(200L, new BigDecimal("10.00")));

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("modelCode", "M".repeat(100)))))
                    .andExpect(status().isOk());

            org.mockito.Mockito.clearInvocations(componentVariantRepository, priceCatalogService);

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("modelCode", "M".repeat(101)))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field == 'modelCode')]").exists());

            verifyNoInteractions(componentVariantRepository, priceCatalogService, priceHistoryService);
        }

        @Test
        @DisplayName("Brak/null modelCode — zachowuje stary kod, aktualizuje pozostałe pola")
        void omittedOrNullModelCode_keepsExistingCode() throws Exception {
            when(componentVariantRepository.findById(20L)).thenReturn(Optional.of(componentVariantEntity()));
            when(componentVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            when(priceCatalogService.getById(200L)).thenReturn(priceDto(200L, new BigDecimal("10.00")));

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"active\":false}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.modelCode").value("BLUM_110"))
                    .andExpect(jsonPath("$.additionalInfo").value("110° otwarcia"));

            mockMvc.perform(put("/admin/materials/component-variants/20")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"modelCode\":null,\"currentPrice\":50.00}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.modelCode").value("BLUM_110"));

            verify(priceCatalogService).updatePrice(200L, new BigDecimal("50.00"));
        }
    }

    @Nested
    @DisplayName("DELETE /admin/materials/component-variants/{id}")
    class DeleteComponentVariantTests {

        @Test
        @DisplayName("Soft delete — zwraca 204 No Content")
        void softDelete_returns204() throws Exception {
            ComponentVariantEntity entity = componentVariantEntity();
            when(componentVariantRepository.findById(20L)).thenReturn(Optional.of(entity));
            when(componentVariantRepository.save(any())).thenReturn(entity);

            mockMvc.perform(delete("/admin/materials/component-variants/20"))
                    .andExpect(status().isNoContent());

            verify(componentVariantRepository).save(any());
        }
    }

    @Nested
    @DisplayName("Component CSV import")
    class ComponentCsvImportTests {

        @Test
        @DisplayName("GET /admin/materials/components/template returns CSV template")
        void returnsComponentTemplate() throws Exception {
            when(userComponentPriceService.getCsvTemplate()).thenReturn(
                    "componentCode;modelCode;pricePerUnit\n".getBytes());

            mockMvc.perform(get("/admin/materials/components/template"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /admin/materials/components/import delegates to admin upsert mode")
        void importsComponentCsvInAdminMode() throws Exception {
            CsvImportResultResponse result = CsvImportResultResponse.builder()
                    .added(1)
                    .updated(0)
                    .errors(List.of())
                    .build();
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "components.csv",
                    "text/csv",
                    "componentCode;modelCode;pricePerUnit\nHINGE;GTV_NEW;8.50\n".getBytes());

            when(userComponentPriceService.importCsv(any(), eq(true))).thenReturn(result);

            mockMvc.perform(multipart("/admin/materials/components/import").file(file))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.added").value(1))
                    .andExpect(jsonPath("$.updated").value(0))
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors").isEmpty());

            verify(userComponentPriceService).importCsv(any(), eq(true));
        }
    }

    // ── JOB VARIANTS ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /admin/materials/job-variants")
    class ListJobVariantsTests {

        @Test
        @DisplayName("Zwraca stronę wariantów prac")
        void returnsPaginatedJobVariants() throws Exception {
            JobVariantEntity entity = jobVariantEntity();
            Page<JobVariantEntity> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 10), 1);

            when(jobVariantRepository.findAllPaged(any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(300L, priceDto(300L, new BigDecimal("1.80"))));

            mockMvc.perform(get("/admin/materials/job-variants"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(30))
                    .andExpect(jsonPath("$.content[0].variantCode").value("CUTTING_18"))
                    .andExpect(jsonPath("$.content[0].currentPrice").value(1.80));
        }

        @Test
        @DisplayName("Filtrowanie search — używa searchByCodeOrVariant")
        void filterBySearch_usesSearchRepo() throws Exception {
            Page<JobVariantEntity> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
            when(jobVariantRepository.searchByCodeOrVariant(eq("CUTTING"), any(Pageable.class))).thenReturn(page);
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            mockMvc.perform(get("/admin/materials/job-variants").param("search", "CUTTING"))
                    .andExpect(status().isOk());

            verify(jobVariantRepository).searchByCodeOrVariant(eq("CUTTING"), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("POST /admin/materials/job-variants")
    class CreateJobVariantTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 201 Created")
        void validRequest_returns201() throws Exception {
            JobVariantCreateRequest request = JobVariantCreateRequest.builder()
                    .jobId(3L)
                    .variantCode("CUTTING_18")
                    .unit("m2")
                    .priceEntryId(300L)
                    .build();

            JobVariantEntity saved = jobVariantEntity();
            when(jobRepository.findById(3L)).thenReturn(Optional.of(jobEntity()));
            when(jobVariantRepository.save(any())).thenReturn(saved);
            when(priceCatalogService.getById(300L)).thenReturn(priceDto(300L, new BigDecimal("1.80")));

            mockMvc.perform(post("/admin/materials/job-variants")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(30))
                    .andExpect(jsonPath("$.variantCode").value("CUTTING_18"))
                    .andExpect(jsonPath("$.unit").value("m2"));
        }
    }

    @Nested
    @DisplayName("DELETE /admin/materials/job-variants/{id}")
    class DeleteJobVariantTests {

        @Test
        @DisplayName("Soft delete — zwraca 204 No Content")
        void softDelete_returns204() throws Exception {
            JobVariantEntity entity = jobVariantEntity();
            when(jobVariantRepository.findById(30L)).thenReturn(Optional.of(entity));
            when(jobVariantRepository.save(any())).thenReturn(entity);

            mockMvc.perform(delete("/admin/materials/job-variants/30"))
                    .andExpect(status().isNoContent());
        }
    }

    // ── BULK PRICE UPDATE ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("POST /admin/materials/bulk-price-update")
    class BulkPriceUpdateTests {

        private BulkPriceUpdateRequest requestWith(BigDecimal price1, long id2, BigDecimal price2) {
            return BulkPriceUpdateRequest.builder()
                    .updates(List.of(
                            BulkPriceUpdateRequest.PriceUpdate.builder()
                                    .priceEntryId(100L).newPrice(price1).build(),
                            BulkPriceUpdateRequest.PriceUpdate.builder()
                                    .priceEntryId(id2).newPrice(price2).build()
                    ))
                    .build();
        }

        @Test
        @DisplayName("Wszystkie ceny zaktualizowane — success=2, failed=0")
        void allSuccessful_returns200WithCounts() throws Exception {
            PriceEntryEntity p1 = PriceEntryEntity.builder().id(100L).name("P1").unit("m2")
                    .currentPrice(new BigDecimal("40.00")).build();
            PriceEntryEntity p2 = PriceEntryEntity.builder().id(200L).name("P2").unit("m2")
                    .currentPrice(new BigDecimal("45.00")).build();

            when(priceCatalogService.findEntity(100L)).thenReturn(Optional.of(p1));
            when(priceCatalogService.findEntity(200L)).thenReturn(Optional.of(p2));
            when(priceCatalogService.save(any())).thenAnswer(inv -> inv.getArgument(0));

            BulkPriceUpdateRequest request = requestWith(new BigDecimal("50.00"), 200L, new BigDecimal("55.00"));

            mockMvc.perform(post("/admin/materials/bulk-price-update")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalRequested").value(2))
                    .andExpect(jsonPath("$.successfulUpdates").value(2))
                    .andExpect(jsonPath("$.failedUpdates").value(0));
        }

        @Test
        @DisplayName("Jeden wpis nie istnieje — success=1, failed=1, errors nie null")
        void partialFailure_returnsErrorList() throws Exception {
            PriceEntryEntity p1 = PriceEntryEntity.builder().id(100L).name("P1").unit("m2")
                    .currentPrice(new BigDecimal("40.00")).build();

            when(priceCatalogService.findEntity(100L)).thenReturn(Optional.of(p1));
            when(priceCatalogService.findEntity(999L)).thenReturn(Optional.empty()); // nie istnieje
            when(priceCatalogService.save(any())).thenAnswer(inv -> inv.getArgument(0));

            BulkPriceUpdateRequest request = requestWith(new BigDecimal("50.00"), 999L, new BigDecimal("99.00"));

            mockMvc.perform(post("/admin/materials/bulk-price-update")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalRequested").value(2))
                    .andExpect(jsonPath("$.successfulUpdates").value(1))
                    .andExpect(jsonPath("$.failedUpdates").value(1))
                    .andExpect(jsonPath("$.errors[0].priceEntryId").value(999));
        }

        @Test
        @DisplayName("Zapisuje historię dla każdej zaktualizowanej ceny")
        void recordsPriceHistory() throws Exception {
            PriceEntryEntity p1 = PriceEntryEntity.builder().id(100L).name("P1").unit("m2")
                    .currentPrice(new BigDecimal("40.00")).build();

            when(priceCatalogService.findEntity(100L)).thenReturn(Optional.of(p1));
            when(priceCatalogService.save(any())).thenAnswer(inv -> inv.getArgument(0));

            BulkPriceUpdateRequest request = BulkPriceUpdateRequest.builder()
                    .updates(List.of(BulkPriceUpdateRequest.PriceUpdate.builder()
                            .priceEntryId(100L).newPrice(new BigDecimal("50.00")).build()))
                    .build();

            mockMvc.perform(post("/admin/materials/bulk-price-update")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(priceHistoryService).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
        }
    }
}
