package pl.lucki.furniture_api.api.cabinet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.support.TestCabinetRequestFactory;

/**
 * Unit tests for AloneCabinetController — pojedyncza kalkulacja szafki (standalone, poza projektem).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AloneCabinetController")
@AutoConfigureMockMvc(addFilters = false)
class AloneCabinetControllerTest {

    @Mock
    private AloneCabinetFacade facade;
    @InjectMocks
    private AloneCabinetController controller;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    private CabinetResponse sampleResponse() {
        return CabinetResponse.builder()
                .summaryCosts(new BigDecimal("450.00"))
                .boardTotalCost(new BigDecimal("350.00"))
                .componentTotalCost(new BigDecimal("80.00"))
                .jobTotalCost(new BigDecimal("20.00"))
                .build();
    }

    // ── POST /alone/calculate ─────────────────────────────────────────────────

    @Nested
    @DisplayName("POST /alone/calculate")
    class CalculateSingleTests {

        @Test
        @DisplayName("Poprawne żądanie — zwraca 200 OK z wynikiem kalkulacji")
        void validRequest_returns200() throws Exception {
            when(facade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse());

            CabinetRequest request = TestCabinetRequestFactory.baseOneDoor();

            mockMvc.perform(post("/alone/calculate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.summaryCosts").value(450.00));
        }

        @Test
        @DisplayName("Deleguje żądanie do fasady")
        void delegatesToFacade() throws Exception {
            when(facade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse());

            mockMvc.perform(post("/alone/calculate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(TestCabinetRequestFactory.baseOneDoor())))
                    .andExpect(status().isOk());

            verify(facade).calculate(any(CabinetRequest.class));
        }

        @Test
        @DisplayName("Deserializuje osobne osadzenie frontu INSET")
        void insetRequest_deserializesSeparateFrontMountingType() throws Exception {
            when(facade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse());
            CabinetRequest request = TestCabinetRequestFactory.baseOneDoor();
            request.setCabinetType(CabinetTypeEnum.STANDARD);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            mockMvc.perform(post("/alone/calculate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            verify(facade).calculate(argThat((CabinetRequest actual) ->
                    actual.getCabinetType() == CabinetTypeEnum.STANDARD
                            && actual.getFrontMountingType() == FrontMountingTypeEnum.INSET));
        }

        @Test
        @DisplayName("Odpowiedź zawiera koszty składowe (board, components, jobs)")
        void responseContainsCostBreakdown() throws Exception {
            when(facade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse());

            mockMvc.perform(post("/alone/calculate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(TestCabinetRequestFactory.baseOneDoor())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.boardTotalCost").value(350.00))
                    .andExpect(jsonPath("$.componentTotalCost").value(80.00))
                    .andExpect(jsonPath("$.jobTotalCost").value(20.00));
        }

        @Test
        @DisplayName("Kalkulacja słupka — 200 OK")
        void tallCabinet_returns200() throws Exception {
            when(facade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse());

            mockMvc.perform(post("/alone/calculate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(TestCabinetRequestFactory.tallCabinet())))
                    .andExpect(status().isOk());
        }
    }

    // ── POST /alone/calculate-many ────────────────────────────────────────────

    @Nested
    @DisplayName("POST /alone/calculate-many")
    class CalculateManyTests {

        @Test
        @DisplayName("Lista szafek — zwraca 200 OK z wynikiem")
        void listOfCabinets_returns200() throws Exception {
            when(facade.calculate(anyList())).thenReturn(sampleResponse());

            List<CabinetRequest> requests = List.of(
                    TestCabinetRequestFactory.baseOneDoor(),
                    TestCabinetRequestFactory.baseOneDoor(800, 720, 560)
            );

            mockMvc.perform(post("/alone/calculate-many")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requests)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.summaryCosts").exists());
        }

        @Test
        @DisplayName("Deleguje listę do fasady")
        void delegatesListToFacade() throws Exception {
            when(facade.calculate(anyList())).thenReturn(sampleResponse());

            List<CabinetRequest> requests = List.of(TestCabinetRequestFactory.baseOneDoor());

            mockMvc.perform(post("/alone/calculate-many")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requests)))
                    .andExpect(status().isOk());

            verify(facade).calculate(anyList());
        }

        @Test
        @DisplayName("Lista jednej szafki — 200 OK")
        void singleItemList_returns200() throws Exception {
            when(facade.calculate(anyList())).thenReturn(sampleResponse());

            List<CabinetRequest> requests = List.of(TestCabinetRequestFactory.tallCabinet());

            mockMvc.perform(post("/alone/calculate-many")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requests)))
                    .andExpect(status().isOk());
        }
    }
}
