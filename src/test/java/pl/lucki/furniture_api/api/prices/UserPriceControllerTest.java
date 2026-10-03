package pl.lucki.furniture_api.api.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.prices.dto.request.CreateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.BoardPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.api.prices.dto.response.JobPriceResponse;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;

/**
 * Unit tests for UserPriceController. Uses standalone MockMvc to test routing, HTTP status codes, serialization and
 * Bean Validation.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserPriceController")
class UserPriceControllerTest {

    @Mock
    private UserBoardPriceService boardPriceService;
    @Mock
    private UserComponentPriceService componentPriceService;
    @Mock
    private UserJobPriceService jobPriceService;
    @InjectMocks
    private UserPriceController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private BoardPriceResponse sampleResponse() {
        return BoardPriceResponse.builder()
                .id(1L)
                .materialCode("CHIPBOARD")
                .materialName("Płyta wiórowa")
                .thicknessMm(18)
                .colorCode("WHITE")
                .colorName("Biały")
                .colorHex("#FFFFFF")
                .varnished(false)
                .pricePerM2(new BigDecimal("45.00"))
                .priceConfigured(true)
                .source("OWN")
                .build();
    }

    private CreateBoardPriceRequest validCreateRequest() {
        return CreateBoardPriceRequest.builder()
                .materialCode("CHIPBOARD")
                .thicknessMm(18)
                .colorCode("WHITE")
                .colorName("Biały")
                .colorHex("#FFFFFF")
                .varnished(false)
                .pricePerM2(new BigDecimal("45.00"))
                .build();
    }

    // ── GET /prices/boards ────────────────────────────────────────────────────

    private ComponentPriceResponse sampleComponentResponse() {
        return ComponentPriceResponse.builder()
                .id(1L)
                .componentId(10L)
                .componentCode("HINGE")
                .componentName("COMPONENT.HINGE")
                .category("HINGE")
                .modelCode("GTV_STANDARD")
                .unit("pcs")
                .pricePerUnit(new BigDecimal("2.50"))
                .priceConfigured(true)
                .componentActive(true)
                .variantActive(true)
                .priceEntryId(100L)
                .build();
    }

    // ── POST /prices/boards ───────────────────────────────────────────────────

    private JobPriceResponse sampleJobResponse() {
        return JobPriceResponse.builder()
                .id(1L)
                .jobId(10L)
                .jobCode("BOARD_CUTTING")
                .jobName("JOB.BOARD_CUTTING")
                .jobCategory("CUTTING")
                .variantCode("NORMAL_LESS_THAN_20")
                .unit("m")
                .thicknessThresholdMm(20)
                .pricePerUnit(new BigDecimal("12.50"))
                .priceConfigured(true)
                .jobActive(true)
                .variantActive(true)
                .priceEntryId(100L)
                .build();
    }

    // ── PUT /prices/boards/{id} ───────────────────────────────────────────────

    @Nested
    @DisplayName("GET /prices/boards")
    class ListBoardPricesTests {

        @Test
        @DisplayName("Zwraca 200 OK z listą cen")
        void returnsListOfPrices() throws Exception {
            when(boardPriceService.listForUser()).thenReturn(List.of(sampleResponse()));

            mockMvc.perform(get("/prices/boards"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].materialCode").value("CHIPBOARD"))
                    .andExpect(jsonPath("$[0].thicknessMm").value(18))
                    .andExpect(jsonPath("$[0].pricePerM2").value(45.00))
                    .andExpect(jsonPath("$[0].priceConfigured").value(true))
                    .andExpect(jsonPath("$[0].source").value("OWN"));
        }

        @Test
        @DisplayName("Zwraca 200 OK z pustą tablicą gdy brak cen")
        void returnsEmptyList() throws Exception {
            when(boardPriceService.listForUser()).thenReturn(List.of());

            mockMvc.perform(get("/prices/boards"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());
        }

        @Test
        @DisplayName("Zwraca colorHex i varnished w odpowiedzi")
        void returnsColorHexAndVarnished() throws Exception {
            BoardPriceResponse varnished = sampleResponse();
            varnished.setColorHex("#F5F5F0");
            varnished.setVarnished(true);
            varnished.setSource("GLOBAL");
            when(boardPriceService.listForUser()).thenReturn(List.of(varnished));

            mockMvc.perform(get("/prices/boards"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].colorHex").value("#F5F5F0"))
                    .andExpect(jsonPath("$[0].varnished").value(true))
                    .andExpect(jsonPath("$[0].source").value("GLOBAL"));
        }
    }

    // ── GET /prices/boards/template ───────────────────────────────────────────

    @Nested
    @DisplayName("POST /prices/boards")
    class CreateBoardPriceTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 201 Created z nową ceną")
        void validRequest_returns201() throws Exception {
            when(boardPriceService.create(any())).thenReturn(sampleResponse());

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.materialCode").value("CHIPBOARD"))
                    .andExpect(jsonPath("$.source").value("OWN"));
        }

        @Test
        @DisplayName("Deleguje do serwisu z poprawnymi danymi")
        void delegatesToService() throws Exception {
            when(boardPriceService.create(any())).thenReturn(sampleResponse());

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest())))
                    .andExpect(status().isCreated());

            verify(boardPriceService).create(any(CreateBoardPriceRequest.class));
        }

        @Test
        @DisplayName("Brak materialCode — zwraca 400 Bad Request")
        void missingMaterialCode_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setMaterialCode(null);

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Pusty materialCode — zwraca 400 Bad Request")
        void blankMaterialCode_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setMaterialCode("   ");

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Brak colorCode — zwraca 400 Bad Request")
        void missingColorCode_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setColorCode(null);

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("pricePerM2 = 0 (poniżej min 0.01) — zwraca 400 Bad Request")
        void zeroPricePerM2_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setPricePerM2(BigDecimal.ZERO);

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("pricePerM2 null — zwraca 400 Bad Request")
        void nullPricePerM2_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setPricePerM2(null);

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Niepoprawny format colorHex (brak #) — zwraca 400 Bad Request")
        void invalidColorHexNoHash_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setColorHex("FFFFFF"); // brak #

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("thicknessMm = 0 — zwraca 400 Bad Request")
        void zeroThickness_returns400() throws Exception {
            CreateBoardPriceRequest invalid = validCreateRequest();
            invalid.setThicknessMm(0);

            mockMvc.perform(post("/prices/boards")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ── POST /prices/boards/import ────────────────────────────────────────────

    @Nested
    @DisplayName("PUT /prices/boards/{id}")
    class UpdateBoardPriceTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 200 OK ze zaktualizowaną ceną")
        void validRequest_returns200() throws Exception {
            BoardPriceResponse updated = sampleResponse();
            updated.setPricePerM2(new BigDecimal("60.00"));
            when(boardPriceService.update(eq(1L), any())).thenReturn(updated);

            UpdateBoardPriceRequest request = UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("60.00"))
                    .build();

            mockMvc.perform(put("/prices/boards/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pricePerM2").value(60.00));
        }

        @Test
        @DisplayName("Przekazuje id ścieżki do serwisu")
        void passesPathIdToService() throws Exception {
            when(boardPriceService.update(eq(42L), any())).thenReturn(sampleResponse());

            UpdateBoardPriceRequest request = UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("45.00"))
                    .build();

            mockMvc.perform(put("/prices/boards/42")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(boardPriceService).update(eq(42L), any());
        }

        @Test
        @DisplayName("pricePerM2 null — zwraca 400 Bad Request")
        void missingPricePerM2_returns400() throws Exception {
            UpdateBoardPriceRequest invalid = new UpdateBoardPriceRequest(); // pricePerM2 = null

            mockMvc.perform(put("/prices/boards/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("pricePerM2 = 0 — zwraca 400 Bad Request")
        void zeroPricePerM2_returns400() throws Exception {
            UpdateBoardPriceRequest invalid = UpdateBoardPriceRequest.builder()
                    .pricePerM2(BigDecimal.ZERO)
                    .build();

            mockMvc.perform(put("/prices/boards/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Niepoprawny colorHex — zwraca 400 Bad Request")
        void invalidColorHex_returns400() throws Exception {
            UpdateBoardPriceRequest invalid = UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("45.00"))
                    .colorHex("ZZZ") // nieprawidłowy format
                    .build();

            mockMvc.perform(put("/prices/boards/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("colorHex null — dozwolone (pole opcjonalne), zwraca 200")
        void nullColorHex_isAllowed() throws Exception {
            when(boardPriceService.update(eq(1L), any())).thenReturn(sampleResponse());

            UpdateBoardPriceRequest request = UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("45.00"))
                    .colorHex(null) // null jest OK — nie walidowany gdy null
                    .build();

            mockMvc.perform(put("/prices/boards/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }
    }

    // ── GET /prices/components ────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /prices/boards/template")
    class GetCsvTemplateTests {

        @Test
        @DisplayName("Zwraca 200 OK z nagłówkiem Content-Disposition")
        void returnsContentDispositionHeader() throws Exception {
            when(boardPriceService.getCsvTemplate()).thenReturn("header\n".getBytes());

            mockMvc.perform(get("/prices/boards/template"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(
                            HttpHeaders.CONTENT_DISPOSITION,
                            containsString("board_prices_template.csv")));
        }

        @Test
        @DisplayName("Content-Type = text/csv;charset=UTF-8")
        void returnsCsvContentType() throws Exception {
            when(boardPriceService.getCsvTemplate()).thenReturn("header\n".getBytes());

            mockMvc.perform(get("/prices/boards/template"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/csv"));
        }

        @Test
        @DisplayName("Zwraca niepuste bajty (szablon zawiera dane)")
        void returnsNonEmptyContent() throws Exception {
            byte[] csvBytes = "materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2\n".getBytes();
            when(boardPriceService.getCsvTemplate()).thenReturn(csvBytes);

            MvcResult result = mockMvc.perform(get("/prices/boards/template"))
                    .andExpect(status().isOk())
                    .andReturn();

            assertThat(result.getResponse().getContentAsByteArray()).isNotEmpty();
        }

        @Test
        @DisplayName("Content-Disposition zawiera attachment")
        void headerIsAttachment() throws Exception {
            when(boardPriceService.getCsvTemplate()).thenReturn("x".getBytes());

            mockMvc.perform(get("/prices/boards/template"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")));
        }
    }

    // ── PUT /prices/components/{id} ───────────────────────────────────────────

    @Nested
    @DisplayName("POST /prices/boards/import")
    class ImportCsvTests {

        @Test
        @DisplayName("Poprawny import — zwraca 200 OK z wynikami added/updated")
        void validImport_returns200WithCounts() throws Exception {
            CsvImportResultResponse importResult = CsvImportResultResponse.builder()
                    .added(3)
                    .updated(1)
                    .errors(List.of())
                    .build();
            when(boardPriceService.importCsv(any())).thenReturn(importResult);

            MockMultipartFile file = new MockMultipartFile(
                    "file", "prices.csv", "text/csv",
                    "materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2\n".getBytes());

            mockMvc.perform(multipart("/prices/boards/import").file(file))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.added").value(3))
                    .andExpect(jsonPath("$.updated").value(1))
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors").isEmpty());
        }

        @Test
        @DisplayName("Import z błędami — 200 OK z listą błędów per linia")
        void importWithErrors_returns200WithErrorList() throws Exception {
            CsvImportResultResponse importResult = CsvImportResultResponse.builder()
                    .added(0)
                    .updated(0)
                    .errors(List.of(
                            CsvImportResultResponse.CsvLineError.builder()
                                    .lineNumber(2)
                                    .line("NIEZNANY;18;WHITE;Biały;#FFF;false;45.00")
                                    .message("Nieznany materialCode: NIEZNANY")
                                    .build()
                    ))
                    .build();
            when(boardPriceService.importCsv(any())).thenReturn(importResult);

            MockMultipartFile file = new MockMultipartFile("file", "bad.csv", "text/csv", "data".getBytes());

            mockMvc.perform(multipart("/prices/boards/import").file(file))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.errors", hasSize(1)))
                    .andExpect(jsonPath("$.errors[0].lineNumber").value(2))
                    .andExpect(jsonPath("$.errors[0].message").value(containsString("Nieznany materialCode")));
        }

        @Test
        @DisplayName("Import zeruje import przy samych błędach — added=0, updated=0")
        void allErrors_addedAndUpdatedAreZero() throws Exception {
            CsvImportResultResponse importResult = CsvImportResultResponse.builder()
                    .added(0)
                    .updated(0)
                    .errors(List.of(
                            CsvImportResultResponse.CsvLineError.builder()
                                    .lineNumber(2).line("bad").message("Zła liczba kolumn: 1").build(),
                            CsvImportResultResponse.CsvLineError.builder()
                                    .lineNumber(3).line("bad2").message("Zła liczba kolumn: 1").build()
                    ))
                    .build();
            when(boardPriceService.importCsv(any())).thenReturn(importResult);

            MockMultipartFile file = new MockMultipartFile("file", "bad.csv", "text/csv", "data\ndata2\n".getBytes());

            mockMvc.perform(multipart("/prices/boards/import").file(file))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.added").value(0))
                    .andExpect(jsonPath("$.updated").value(0))
                    .andExpect(jsonPath("$.errors", hasSize(2)));
        }

        @Test
        @DisplayName("Deleguje do serwisu — wywołany dokładnie raz")
        void delegatesToService() throws Exception {
            when(boardPriceService.importCsv(any())).thenReturn(
                    CsvImportResultResponse.builder().added(0).updated(0).errors(List.of()).build());

            MockMultipartFile file = new MockMultipartFile("file", "prices.csv", "text/csv", "x".getBytes());

            mockMvc.perform(multipart("/prices/boards/import").file(file))
                    .andExpect(status().isOk());

            verify(boardPriceService).importCsv(any());
        }
    }

    // ── GET /prices/jobs ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /prices/components")
    class ListComponentPricesTests {

        @Test
        @DisplayName("Zwraca 200 OK z listą komponentów")
        void returnsListOfComponents() throws Exception {
            when(componentPriceService.listAll()).thenReturn(List.of(sampleComponentResponse()));

            mockMvc.perform(get("/prices/components"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].componentCode").value("HINGE"))
                    .andExpect(jsonPath("$[0].modelCode").value("GTV_STANDARD"))
                    .andExpect(jsonPath("$[0].pricePerUnit").value(2.50))
                    .andExpect(jsonPath("$[0].priceConfigured").value(true));
        }

        @Test
        @DisplayName("Deleguje do serwisu — wywołany dokładnie raz")
        void delegatesToService() throws Exception {
            when(componentPriceService.listAll()).thenReturn(List.of());

            mockMvc.perform(get("/prices/components"))
                    .andExpect(status().isOk());

            verify(componentPriceService).listAll();
        }
    }

    // ── PUT /prices/jobs/{id} ─────────────────────────────────────────────────

    @Nested
    @DisplayName("PUT /prices/components/{id}")
    class UpdateComponentPriceTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 200 OK ze zaktualizowaną ceną")
        void validRequest_returns200() throws Exception {
            ComponentPriceResponse updated = sampleComponentResponse();
            updated.setPricePerUnit(new BigDecimal("4.00"));
            when(componentPriceService.update(eq(1L), any())).thenReturn(updated);

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("4.00"))
                    .build();

            mockMvc.perform(put("/prices/components/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pricePerUnit").value(4.00));
        }

        @Test
        @DisplayName("Przekazuje id ścieżki do serwisu")
        void passesPathIdToService() throws Exception {
            when(componentPriceService.update(eq(7L), any())).thenReturn(sampleComponentResponse());

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("2.50"))
                    .build();

            mockMvc.perform(put("/prices/components/7")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(componentPriceService).update(eq(7L), any());
        }

        @Test
        @DisplayName("pricePerUnit null — zwraca 400 Bad Request")
        void nullPrice_returns400() throws Exception {
            UpdateComponentPriceRequest invalid = new UpdateComponentPriceRequest(); // null price

            mockMvc.perform(put("/prices/components/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("pricePerUnit = 0 — zwraca 400 Bad Request")
        void zeroPrice_returns400() throws Exception {
            UpdateComponentPriceRequest invalid = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(BigDecimal.ZERO)
                    .build();

            mockMvc.perform(put("/prices/components/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @ParameterizedTest(name = "[{index}] pricePerUnit = {0}")
        @ValueSource(strings = {"0.001", "100000", "99999.991"})
        @DisplayName("pricePerUnit spoza 0.01–99999.99 — zwraca 400, serwis nie jest wywoływany (kontrakt dla CSV)")
        void outOfRangePrice_returns400(String price) throws Exception {
            mockMvc.perform(put("/prices/components/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"pricePerUnit\":" + price + "}"))
                    .andExpect(status().isBadRequest());

            verify(componentPriceService, never()).update(any(), any());
        }

        @ParameterizedTest(name = "[{index}] pricePerUnit = {0}")
        @ValueSource(strings = {"0.01", "99999.99"})
        @DisplayName("pricePerUnit na granicy 0.01 / 99999.99 — zwraca 200 (kontrakt dla CSV)")
        void boundaryPrice_returns200(String price) throws Exception {
            when(componentPriceService.update(eq(1L), any())).thenReturn(sampleComponentResponse());

            mockMvc.perform(put("/prices/components/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"pricePerUnit\":" + price + "}"))
                    .andExpect(status().isOk());

            ArgumentCaptor<UpdateComponentPriceRequest> captor =
                    ArgumentCaptor.forClass(UpdateComponentPriceRequest.class);
            verify(componentPriceService).update(eq(1L), captor.capture());
            assertThat(captor.getValue().getPricePerUnit()).isEqualByComparingTo(price);
        }
    }

    // ── helpers (component) ───────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /prices/jobs")
    class ListJobPricesTests {

        @Test
        @DisplayName("Zwraca 200 OK z listą wariantów prac")
        void returnsListOfJobs() throws Exception {
            when(jobPriceService.listAll()).thenReturn(List.of(sampleJobResponse()));

            mockMvc.perform(get("/prices/jobs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].jobCode").value("BOARD_CUTTING"))
                    .andExpect(jsonPath("$[0].variantCode").value("NORMAL_LESS_THAN_20"))
                    .andExpect(jsonPath("$[0].pricePerUnit").value(12.50))
                    .andExpect(jsonPath("$[0].priceConfigured").value(true));
        }

        @Test
        @DisplayName("Deleguje do serwisu — wywołany dokładnie raz")
        void delegatesToService() throws Exception {
            when(jobPriceService.listAll()).thenReturn(List.of());

            mockMvc.perform(get("/prices/jobs"))
                    .andExpect(status().isOk());

            verify(jobPriceService).listAll();
        }

        @Test
        @DisplayName("Zwraca 200 OK z pustą tablicą gdy brak wariantów")
        void returnsEmptyList() throws Exception {
            when(jobPriceService.listAll()).thenReturn(List.of());

            mockMvc.perform(get("/prices/jobs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());
        }
    }

    @Nested
    @DisplayName("PUT /prices/jobs/{id}")
    class UpdateJobPriceTests {

        @Test
        @DisplayName("Poprawne dane — zwraca 200 OK ze zaktualizowaną ceną")
        void validRequest_returns200() throws Exception {
            JobPriceResponse updated = sampleJobResponse();
            updated.setPricePerUnit(new BigDecimal("18.00"));
            when(jobPriceService.update(eq(1L), any())).thenReturn(updated);

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("18.00"))
                    .build();

            mockMvc.perform(put("/prices/jobs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pricePerUnit").value(18.00));
        }

        @Test
        @DisplayName("Przekazuje id ścieżki do serwisu")
        void passesPathIdToService() throws Exception {
            when(jobPriceService.update(eq(5L), any())).thenReturn(sampleJobResponse());

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("12.50"))
                    .build();

            mockMvc.perform(put("/prices/jobs/5")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(jobPriceService).update(eq(5L), any());
        }

        @Test
        @DisplayName("pricePerUnit null — zwraca 400 Bad Request")
        void nullPrice_returns400() throws Exception {
            UpdateComponentPriceRequest invalid = new UpdateComponentPriceRequest(); // null price

            mockMvc.perform(put("/prices/jobs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("pricePerUnit = 0 — zwraca 400 Bad Request")
        void zeroPrice_returns400() throws Exception {
            UpdateComponentPriceRequest invalid = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(BigDecimal.ZERO)
                    .build();

            mockMvc.perform(put("/prices/jobs/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalid)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /prices/components/template")
    class GetComponentCsvTemplateTests {

        @Test
        @DisplayName("returns attachment response for component template")
        void returnsComponentTemplate() throws Exception {
            when(componentPriceService.getCsvTemplate()).thenReturn(
                    "componentCode;modelCode;pricePerUnit\n".getBytes());

            mockMvc.perform(get("/prices/components/template"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(
                            HttpHeaders.CONTENT_DISPOSITION,
                            containsString("component_prices_template.csv")))
                    .andExpect(content().contentTypeCompatibleWith("text/csv"));
        }
    }

    @Nested
    @DisplayName("POST /prices/components/import")
    class ImportComponentCsvTests {

        @Test
        @DisplayName("returns import summary from component service")
        void returnsImportSummary() throws Exception {
            CsvImportResultResponse importResult = CsvImportResultResponse.builder()
                    .added(0)
                    .updated(2)
                    .errors(List.of())
                    .build();
            when(componentPriceService.importCsv(any())).thenReturn(importResult);

            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "components.csv",
                    "text/csv",
                    "componentCode;modelCode;pricePerUnit\nHINGE;GTV_STANDARD;4.00\n".getBytes());

            mockMvc.perform(multipart("/prices/components/import").file(file))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.added").value(0))
                    .andExpect(jsonPath("$.updated").value(2))
                    .andExpect(jsonPath("$.errors").isArray())
                    .andExpect(jsonPath("$.errors").isEmpty());
        }

        @Test
        @DisplayName("delegates component import to service")
        void delegatesComponentImportToService() throws Exception {
            when(componentPriceService.importCsv(any())).thenReturn(
                    CsvImportResultResponse.builder().added(0).updated(0).errors(List.of()).build());

            MockMultipartFile file = new MockMultipartFile("file", "components.csv", "text/csv", "x".getBytes());

            mockMvc.perform(multipart("/prices/components/import").file(file))
                    .andExpect(status().isOk());

            verify(componentPriceService).importCsv(any());
        }
    }
}
