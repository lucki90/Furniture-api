package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.kitchen.api.dto.request.CalculateCabinetsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetCalculationResultResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetBatchCalculationService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CabinetBatchCalculationController")
class CabinetBatchCalculationControllerTest {

    @Mock
    private CabinetBatchCalculationService batchService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CabinetBatchCalculationController(batchService))
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /kitchen/cabinets/calculate — wynik albo błąd domenowy dla każdej szafki")
    void calculatesEachCabinet() throws Exception {
        when(batchService.calculate(anyList())).thenReturn(List.of(
                CabinetCalculationResultResponse.builder().cabinetId("cab-1").result(new CabinetResponse()).build(),
                CabinetCalculationResultResponse.builder().cabinetId("cab-2").errors(List.of(FieldErrorDetail.builder()
                        .code("ex.cabinet.front.mounting.inset.unsupported")
                        .arguments(Map.of("cabinetType", "BASE_SINK"))
                        .build())).build()));

        mockMvc.perform(post("/kitchen/cabinets/calculate").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(CalculateCabinetsRequest.builder()
                                .cabinets(List.of(cabinet("cab-1"), cabinet("cab-2"))).build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cabinetId").value("cab-1"))
                .andExpect(jsonPath("$[0].errors").doesNotExist())
                .andExpect(jsonPath("$[1].result").doesNotExist())
                .andExpect(jsonPath("$[1].errors[0].code").value("ex.cabinet.front.mounting.inset.unsupported"))
                .andExpect(jsonPath("$[1].errors[0].arguments.cabinetType").value("BASE_SINK"));
    }

    @Test
    @DisplayName("pusta lista — 400 bez kalkulacji")
    void rejectsEmptyList() throws Exception {
        mockMvc.perform(post("/kitchen/cabinets/calculate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cabinets\":[]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(batchService);
    }

    private static ProjectCabinetRequest cabinet(String id) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .width(600).height(720).depth(500)
                .build();
    }
}
