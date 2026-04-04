package pl.lucki.furniture_api.api.document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;
import pl.lucki.furniture_api.domain.document.excel.ExcelDocService;

/**
 * Unit tests for PrintDocController — generowanie pliku Excel z listą płyt.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PrintDocController")
@AutoConfigureMockMvc(addFilters = false)
class PrintDocControllerTest {

    @Mock
    private ExcelDocService docService;
    @InjectMocks
    private PrintDocController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    private ExcelRowRequest sampleRow() {
        return ExcelRowRequest.builder()
                .lp(1)
                .quantity(2)
                .symbol("RAL 9016")
                .thickness(18)
                .length(700)
                .lengthVeneer(1)
                .width(560)
                .widthVeneer(0)
                .veneerColor("Biały")
                .sticker("Bok L (Sz.1)")
                .remarks("")
                .build();
    }

    private static final byte[] FAKE_EXCEL_BYTES = new byte[]{0x50, 0x4B, 0x03, 0x04}; // PK ZIP header (xlsx)

    // ── POST /download/excel ──────────────────────────────────────────────────

    @Nested
    @DisplayName("POST /download/excel")
    class DownloadExcelTests {

        @Test
        @DisplayName("Zwraca 200 OK z danymi Excel")
        void returns200WithExcelBytes() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Content-Type = application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        void returnsExcelContentType() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        }

        @Test
        @DisplayName("Content-Disposition zawiera attachment i filename=szafka.xlsx")
        void hasCorrectContentDispositionHeader() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("szafka.xlsx")));
        }

        @Test
        @DisplayName("Zwraca niepuste bajty z serwisu")
        void returnsNonEmptyBytesFromService() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            MvcResult result = mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk())
                    .andReturn();

            assertThat(result.getResponse().getContentAsByteArray()).isNotEmpty();
        }

        @Test
        @DisplayName("Deleguje dane do serwisu")
        void delegatesToDocService() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow(), sampleRow()))))
                    .andExpect(status().isOk());

            verify(docService).generateExcel(anyList(), anyString());
        }

        @Test
        @DisplayName("Lista wielu wierszy — 200 OK")
        void multipleRows_returns200() throws Exception {
            when(docService.generateExcel(anyList(), anyString())).thenReturn(FAKE_EXCEL_BYTES);

            List<ExcelRowRequest> rows = List.of(
                    sampleRow(),
                    ExcelRowRequest.builder().lp(2).quantity(1).symbol("RAL 7016")
                            .thickness(18).length(598).width(18).sticker("Wieniec (Sz.1)").build(),
                    ExcelRowRequest.builder().lp(3).quantity(2).symbol("RAL 9016")
                            .thickness(18).length(564).width(18).sticker("Wieniec (Sz.1)").build()
            );

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(rows)))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Accept-Language header routing")
    class AcceptLanguageTests {

        @Test
        @DisplayName("Accept-Language: pl — przekazuje 'pl' do serwisu")
        void plLanguage_passedToService() throws Exception {
            when(docService.generateExcel(anyList(), eq("pl"))).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HttpHeaders.ACCEPT_LANGUAGE, "pl")
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk());

            verify(docService).generateExcel(anyList(), eq("pl"));
        }

        @Test
        @DisplayName("Accept-Language: en — przekazuje 'en' do serwisu")
        void enLanguage_passedToService() throws Exception {
            when(docService.generateExcel(anyList(), eq("en"))).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HttpHeaders.ACCEPT_LANGUAGE, "en")
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk());

            verify(docService).generateExcel(anyList(), eq("en"));
        }

        @Test
        @DisplayName("Brak Accept-Language — defaultuje do 'pl'")
        void missingLang_defaultsToPl() throws Exception {
            when(docService.generateExcel(anyList(), eq("pl"))).thenReturn(FAKE_EXCEL_BYTES);

            mockMvc.perform(post("/download/excel")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(List.of(sampleRow()))))
                    .andExpect(status().isOk());

            verify(docService).generateExcel(anyList(), eq("pl"));
        }
    }
}
