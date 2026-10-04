package pl.lucki.furniture_api.api.admin.price;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.admin.price.dto.request.PriceEntryCreateRequest;
import pl.lucki.furniture_api.api.admin.price.dto.request.PriceEntryUpdateRequest;
import pl.lucki.furniture_api.api.prices.UserBoardPriceService;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.history.PriceHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;
import pl.lucki.furniture_api.infrastructure.service.pricing.scraping.PriceScrapingFacade;

@ExtendWith(MockitoExtension.class)
class PriceAdminControllerTest {

    @Mock
    private PriceCatalogService priceCatalogService;

    @Mock
    private PriceScrapingFacade scrapingFacade;

    @Mock
    private PriceHistoryService historyService;

    @Mock
    private UserBoardPriceService boardPriceService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        PriceAdminController controller = new PriceAdminController(priceCatalogService, scrapingFacade, historyService,
                boardPriceService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    private PriceEntryEntity createTestEntity() {
        LocalDateTime now = LocalDateTime.now();
        PriceEntryEntity entity = PriceEntryEntity.builder()
                .id(1L)
                .name("Test Price")
                .description("Test Description")
                .unit("m2")
                .currency("PLN")
                .currentPrice(new BigDecimal("100.00"))
                .sourceUrl("https://example.com")
                .urlSelector(".price")
                .isActive(true)
                .build();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    @Nested
    @DisplayName("GET /admin/prices")
    class ListPricesTests {

        @Test
        @DisplayName("Should return paginated list of prices")
        void shouldReturnPaginatedList() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            List<PriceEntryEntity> content = new java.util.ArrayList<>();
            content.add(entity);
            Page<PriceEntryEntity> page = new PageImpl<>(content, PageRequest.of(0, 10), 1);

            when(priceCatalogService.findAllPaged(any(), anyBoolean(), any(Pageable.class)))
                    .thenReturn(page);

            mockMvc.perform(get("/admin/prices")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(1))
                    .andExpect(jsonPath("$.content[0].name").value("Test Price"));
        }

        @Test
        @DisplayName("Should filter by name")
        void shouldFilterByName() throws Exception {
            Page<PriceEntryEntity> emptyPage = new PageImpl<>(new java.util.ArrayList<>(), PageRequest.of(0, 20), 0);

            when(priceCatalogService.findAllPaged(any(), anyBoolean(), any(Pageable.class)))
                    .thenReturn(emptyPage);

            mockMvc.perform(get("/admin/prices")
                            .param("name", "Test"))
                    .andExpect(status().isOk());

            verify(priceCatalogService).findAllPaged(eq("Test"), eq(false), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("GET /admin/prices/{id}")
    class GetByIdTests {

        @Test
        @DisplayName("Should return price entry by ID")
        void shouldReturnPriceById() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));

            mockMvc.perform(get("/admin/prices/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Test Price"))
                    .andExpect(jsonPath("$.unit").value("m2"));
        }

        @Test
        @DisplayName("Should return 404 when price not found")
        void shouldReturn404WhenNotFound() throws Exception {
            when(priceCatalogService.findEntity(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/admin/prices/999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ex.price.entry.not.found"));
        }
    }

    @Nested
    @DisplayName("POST /admin/prices")
    class CreatePriceTests {

        @Test
        @DisplayName("Should create new price entry")
        void shouldCreatePrice() throws Exception {
            PriceEntryCreateRequest request = PriceEntryCreateRequest.builder()
                    .name("New Price")
                    .unit("piece")
                    .currency("PLN")
                    .currentPrice(new BigDecimal("50.00"))
                    .build();

            PriceEntryEntity savedEntity = createTestEntity();
            savedEntity.setName("New Price");
            savedEntity.setUnit("piece");
            savedEntity.setCurrentPrice(new BigDecimal("50.00"));

            when(priceCatalogService.save(any(PriceEntryEntity.class))).thenReturn(savedEntity);
            when(historyService.recordPriceChange(any(), anyString())).thenReturn(null);

            mockMvc.perform(post("/admin/prices")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("New Price"));

            verify(priceCatalogService).save(any(PriceEntryEntity.class));
            verify(historyService).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
        }

        @Test
        @DisplayName("Should return 400 when unit is missing")
        void shouldReturn400WhenUnitMissing() throws Exception {
            PriceEntryCreateRequest request = PriceEntryCreateRequest.builder()
                    .name("New Price")
                    .currentPrice(new BigDecimal("50.00"))
                    .build();

            mockMvc.perform(post("/admin/prices")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /admin/prices/{id}")
    class UpdatePriceTests {

        @Test
        @DisplayName("Should update price entry")
        void shouldUpdatePrice() throws Exception {
            PriceEntryUpdateRequest request = PriceEntryUpdateRequest.builder()
                    .name("Updated Name")
                    .currentPrice(new BigDecimal("150.00"))
                    .build();

            PriceEntryEntity existingEntity = createTestEntity();
            PriceEntryEntity updatedEntity = createTestEntity();
            updatedEntity.setName("Updated Name");
            updatedEntity.setCurrentPrice(new BigDecimal("150.00"));

            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(existingEntity));
            when(priceCatalogService.save(any(PriceEntryEntity.class))).thenReturn(updatedEntity);
            when(historyService.recordPriceChange(any(), anyString())).thenReturn(null);

            mockMvc.perform(put("/admin/prices/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Updated Name"));

            verify(historyService).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
        }
    }

    @Nested
    @DisplayName("PUT /admin/prices/{id} - unit validation")
    class UpdatePriceUnitValidationTests {

        private PriceEntryEntity stubExisting() {
            PriceEntryEntity entity = createTestEntity();
            org.mockito.Mockito.lenient().when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));
            org.mockito.Mockito.lenient().when(priceCatalogService.save(any(PriceEntryEntity.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
            return entity;
        }

        private org.springframework.test.web.servlet.ResultActions putJson(String json) throws Exception {
            return mockMvc.perform(put("/admin/prices/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json));
        }

        @ParameterizedTest(name = "unit {0} is rejected")
        @CsvSource(delimiter = '|', value = {"empty|\"\"", "spaces|\"   \"", "tab-newline|\"\\t\\n\""})
        @DisplayName("Should return 400 for blank unit without touching data")
        void shouldRejectBlankUnit(String label, String jsonValue) throws Exception {
            PriceEntryEntity entity = stubExisting();

            putJson("{\"unit\":" + jsonValue + "}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[?(@.field=='unit')].code")
                            .value(org.hamcrest.Matchers.hasItem("ex.price.entry.unit.blank")));

            verify(priceCatalogService, never()).findEntity(any());
            verify(priceCatalogService, never()).save(any(PriceEntryEntity.class));
            verify(historyService, never()).recordPriceChange(any(), anyString());
            org.junit.jupiter.api.Assertions.assertEquals("m2", entity.getUnit());
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource(delimiter = '|', value = {"null unit|{\"unit\":null}", "omitted unit|{}"})
        @DisplayName("Should keep previous unit when unit is null or omitted")
        void shouldKeepUnitWhenNullOrOmitted(String label, String json) throws Exception {
            PriceEntryEntity entity = stubExisting();

            putJson(json).andExpect(status().isOk()).andExpect(jsonPath("$.unit").value("m2"));

            org.junit.jupiter.api.Assertions.assertEquals("m2", entity.getUnit());
        }

        @ParameterizedTest(name = "unit {0} is saved")
        @CsvSource({"m2", "piece", "mb/szt."})
        @DisplayName("Should save standard and custom non-blank units")
        void shouldSaveNonBlankUnit(String unit) throws Exception {
            PriceEntryEntity entity = stubExisting();

            putJson("{\"unit\":\"" + unit + "\"}").andExpect(status().isOk())
                    .andExpect(jsonPath("$.unit").value(unit));

            org.junit.jupiter.api.Assertions.assertEquals(unit, entity.getUnit());
        }

        @org.junit.jupiter.api.Test
        @DisplayName("Should accept 50 characters and reject 51")
        void shouldEnforceMaxLength() throws Exception {
            PriceEntryEntity entity = stubExisting();
            String fifty = "a".repeat(50);

            putJson("{\"unit\":\"" + fifty + "\"}").andExpect(status().isOk());
            org.junit.jupiter.api.Assertions.assertEquals(fifty, entity.getUnit());

            putJson("{\"unit\":\"" + "a".repeat(51) + "\"}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("unit"));
            org.junit.jupiter.api.Assertions.assertEquals(fifty, entity.getUnit());
        }

        @org.junit.jupiter.api.Test
        @DisplayName("Should update other fields without unit")
        void shouldUpdateOtherFieldWithoutUnit() throws Exception {
            PriceEntryEntity entity = stubExisting();

            putJson("{\"name\":\"Other\"}").andExpect(status().isOk());

            org.junit.jupiter.api.Assertions.assertEquals("Other", entity.getName());
            org.junit.jupiter.api.Assertions.assertEquals("m2", entity.getUnit());
        }
    }

    @Nested
    @DisplayName("PUT /admin/prices/{id} - price history numeric comparison")
    class UpdatePriceHistoryComparisonTests {

        private PriceEntryEntity entityWithPrice(String price) {
            PriceEntryEntity entity = createTestEntity();
            entity.setCurrentPrice(price == null ? null : new BigDecimal(price));
            return entity;
        }

        private void stubFindAndSave(PriceEntryEntity entity) {
            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));
            when(priceCatalogService.save(any(PriceEntryEntity.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));
        }

        private void putJson(String json) throws Exception {
            mockMvc.perform(put("/admin/prices/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk());
        }

        @ParameterizedTest(name = "{0} -> {1} is not a price change")
        @CsvSource({"100.00, 100.0", "100.00, 100", "0.00, 0", "100.00, 100.00"})
        @DisplayName("Should not record history when amount is equal regardless of scale")
        void shouldNotRecordHistoryForSameAmount(String stored, String json) throws Exception {
            PriceEntryEntity entity = entityWithPrice(stored);
            stubFindAndSave(entity);

            putJson("{\"currentPrice\":" + json + "}");

            verify(priceCatalogService).save(entity);
            verify(historyService, never()).recordPriceChange(any(), anyString());
        }

        @ParameterizedTest(name = "{0} -> {1} records one history entry")
        @CsvSource({"100.00, 100.01", "100.00, 99.99", "100.00, 150", "0.00, 0.01"})
        @DisplayName("Should record exactly one history entry when value changes")
        void shouldRecordHistoryForChangedAmount(String stored, String json) throws Exception {
            PriceEntryEntity entity = entityWithPrice(stored);
            stubFindAndSave(entity);

            mockMvc.perform(put("/admin/prices/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"currentPrice\":" + json + "}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentPrice").value(Double.parseDouble(json)));

            verify(priceCatalogService).save(entity);
            verify(historyService, times(1)).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
        }

        @org.junit.jupiter.api.Test
        @DisplayName("Should not record history when price is omitted or null")
        void shouldNotRecordHistoryWhenPriceMissing() throws Exception {
            PriceEntryEntity entity = entityWithPrice("100.00");
            stubFindAndSave(entity);

            putJson("{\"name\":\"Only name\"}");
            putJson("{\"currentPrice\":null}");

            verify(historyService, never()).recordPriceChange(any(), anyString());
            org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("100.00"), entity.getCurrentPrice());
        }

        @org.junit.jupiter.api.Test
        @DisplayName("Should record history when stored price was null")
        void shouldRecordHistoryWhenStoredPriceNull() throws Exception {
            PriceEntryEntity entity = entityWithPrice(null);
            stubFindAndSave(entity);

            putJson("{\"currentPrice\":10.0}");

            verify(historyService, times(1)).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
            org.junit.jupiter.api.Assertions.assertEquals(0, new BigDecimal("10.0").compareTo(entity.getCurrentPrice()));
        }

        @org.junit.jupiter.api.Test
        @DisplayName("Should save metadata but not history when only scale differs")
        void shouldSaveMetadataWithoutHistoryWhenScaleDiffers() throws Exception {
            PriceEntryEntity entity = entityWithPrice("100.00");
            stubFindAndSave(entity);

            mockMvc.perform(put("/admin/prices/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"New name\",\"description\":\"New desc\",\"currentPrice\":100.0}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("New name"))
                    .andExpect(jsonPath("$.description").value("New desc"));

            verify(priceCatalogService).save(entity);
            org.junit.jupiter.api.Assertions.assertEquals("New name", entity.getName());
            org.junit.jupiter.api.Assertions.assertEquals("New desc", entity.getDescription());
            verify(historyService, never()).recordPriceChange(any(), anyString());
        }
    }

    @Nested
    @DisplayName("DELETE /admin/prices/{id}")
    class DeletePriceTests {

        @Test
        @DisplayName("Should soft delete price entry")
        void shouldSoftDelete() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));
            when(priceCatalogService.save(any(PriceEntryEntity.class))).thenReturn(entity);

            mockMvc.perform(delete("/admin/prices/1"))
                    .andExpect(status().isNoContent());

            verify(priceCatalogService).save(any(PriceEntryEntity.class));
        }
    }

    @Nested
    @DisplayName("POST /admin/prices/{id}/scrape")
    class ScrapeSingleTests {

        @Test
        @DisplayName("Should scrape single price successfully")
        void shouldScrapeSinglePrice() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            PriceEntryEntity updatedEntity = createTestEntity();
            updatedEntity.setCurrentPrice(new BigDecimal("120.00"));

            when(priceCatalogService.findEntity(1L))
                    .thenReturn(Optional.of(entity))
                    .thenReturn(Optional.of(updatedEntity));
            when(scrapingFacade.updatePrice(1L)).thenReturn(true);

            mockMvc.perform(post("/admin/prices/1/scrape"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.priceEntryId").value(1));
        }
    }

    @Nested
    @DisplayName("GET /admin/prices/{id}/history")
    class GetHistoryTests {

        @Test
        @DisplayName("Should return price history in date range")
        void shouldReturnHistory() throws Exception {
            PriceEntryEntity entity = createTestEntity();

            PriceHistoryEntity historyEntity = PriceHistoryEntity.builder()
                    .id(1L)
                    .priceEntryId(1L)
                    .price(new BigDecimal("100.00"))
                    .source("MANUAL")
                    .recordedAt(LocalDateTime.of(2024, 1, 15, 10, 0))
                    .build();

            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));
            when(historyService.getHistoryInDateRange(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                    .thenReturn(List.of(historyEntity));

            mockMvc.perform(get("/admin/prices/1/history")
                            .param("from", "2024-01-01T00:00:00")
                            .param("to", "2024-12-31T23:59:59"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.priceEntryId").value(1))
                    .andExpect(jsonPath("$.history[0].price").value(100.00))
                    .andExpect(jsonPath("$.history[0].source").value("MANUAL"));
        }
    }
}
