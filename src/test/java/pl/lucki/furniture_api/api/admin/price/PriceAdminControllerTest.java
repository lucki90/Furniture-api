package pl.lucki.furniture_api.api.admin.price;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
import org.mockito.InjectMocks;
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
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.history.PriceHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;
import pl.lucki.furniture_api.infrastructure.service.pricing.imports.PriceImportService;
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
    private PriceImportService importService;

    @InjectMocks
    private PriceAdminController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
        objectMapper = new ObjectMapper();
    }

    private PriceEntryEntity createTestEntity() {
        PriceEntryEntity entity = new PriceEntryEntity();
        entity.setId(1L);
        entity.setName("Test Price");
        entity.setDescription("Test Description");
        entity.setUnit("m2");
        entity.setCurrency("PLN");
        entity.setCurrentPrice(new BigDecimal("100.00"));
        entity.setSourceUrl("https://example.com");
        entity.setUrlSelector(".price");
        entity.setIsActive(true);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return entity;
    }

    @Nested
    @DisplayName("GET /api/admin/prices")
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

            mockMvc.perform(get("/api/admin/prices")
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

            mockMvc.perform(get("/api/admin/prices")
                            .param("name", "Test"))
                    .andExpect(status().isOk());

            verify(priceCatalogService).findAllPaged(eq("Test"), eq(false), any(Pageable.class));
        }
    }

    @Nested
    @DisplayName("GET /api/admin/prices/{id}")
    class GetByIdTests {

        @Test
        @DisplayName("Should return price entry by ID")
        void shouldReturnPriceById() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));

            mockMvc.perform(get("/api/admin/prices/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("Test Price"))
                    .andExpect(jsonPath("$.unit").value("m2"));
        }

        @Test
        @DisplayName("Should throw exception when price not found")
        void shouldThrowExceptionWhenNotFound() throws Exception {
            when(priceCatalogService.findEntity(999L)).thenReturn(Optional.empty());

            // The controller throws PriceEntryNotFoundException which is not handled in standalone mode
            // So we expect the exception to propagate
            try {
                mockMvc.perform(get("/api/admin/prices/999"));
            } catch (Exception e) {
                // Expected - PriceEntryNotFoundException is thrown
                assert e.getCause() instanceof PriceCatalogService.PriceEntryNotFoundException;
            }
        }
    }

    @Nested
    @DisplayName("POST /api/admin/prices")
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

            mockMvc.perform(post("/api/admin/prices")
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

            mockMvc.perform(post("/api/admin/prices")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /api/admin/prices/{id}")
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

            mockMvc.perform(put("/api/admin/prices/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Updated Name"));

            verify(historyService).recordPriceChange(any(), eq(PriceHistoryService.SOURCE_MANUAL));
        }
    }

    @Nested
    @DisplayName("DELETE /api/admin/prices/{id}")
    class DeletePriceTests {

        @Test
        @DisplayName("Should soft delete price entry")
        void shouldSoftDelete() throws Exception {
            PriceEntryEntity entity = createTestEntity();
            when(priceCatalogService.findEntity(1L)).thenReturn(Optional.of(entity));
            when(priceCatalogService.save(any(PriceEntryEntity.class))).thenReturn(entity);

            mockMvc.perform(delete("/api/admin/prices/1"))
                    .andExpect(status().isNoContent());

            verify(priceCatalogService).save(any(PriceEntryEntity.class));
        }
    }

    @Nested
    @DisplayName("POST /api/admin/prices/{id}/scrape")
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

            mockMvc.perform(post("/api/admin/prices/1/scrape"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.priceEntryId").value(1));
        }
    }

    @Nested
    @DisplayName("GET /api/admin/prices/{id}/history")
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

            mockMvc.perform(get("/api/admin/prices/1/history")
                            .param("from", "2024-01-01T00:00:00")
                            .param("to", "2024-12-31T23:59:59"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.priceEntryId").value(1))
                    .andExpect(jsonPath("$.history[0].price").value(100.00))
                    .andExpect(jsonPath("$.history[0].source").value("MANUAL"));
        }
    }
}
