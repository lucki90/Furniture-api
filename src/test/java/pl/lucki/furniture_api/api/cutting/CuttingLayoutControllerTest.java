package pl.lucki.furniture_api.api.cutting;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.CutDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.OffcutDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.PlacementDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.SheetDto;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingLayoutService;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.infrastructure.security.JwtService;

@WebMvcTest(CuttingLayoutController.class)
@AutoConfigureMockMvc(addFilters = false)
class CuttingLayoutControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CuttingLayoutService cuttingLayoutService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private JpaMetamodelMappingContext jpaMappingContext;

    @Test
    void shouldReturnLayoutForBomBoards() throws Exception {
        BoardDto board = BoardDto.builder()
                .boardName("SIDE_NAME")
                .sideX(400)
                .sideY(500)
                .quantity(2)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
        when(cuttingLayoutService.calculate(argThat(boards -> boards.size() == 1)))
                .thenReturn(response());

        mockMvc.perform(post("/cutting/layout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(board))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sheetCount").value(1))
                .andExpect(jsonPath("$.totalCutLengthMm").value(2000))
                .andExpect(jsonPath("$.sheets[0].material").value("CHIPBOARD"))
                .andExpect(jsonPath("$.sheets[0].placements[0].boardRef").value("SIDE_NAME"))
                .andExpect(jsonPath("$.sheets[0].cuts[0].axis").value("SPLIT_X"))
                .andExpect(jsonPath("$.sheets[0].offcuts[0].useful").value(true));

        verify(cuttingLayoutService).calculate(argThat(boards -> boards.size() == 1
                && boards.get(0).getQuantity() == 2));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mockMvc.perform(post("/cutting/layout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldExposeLayoutUnderApplicationContextPathExactlyOnce() throws Exception {
        when(cuttingLayoutService.calculate(argThat(List::isEmpty)))
                .thenReturn(new CuttingLayoutResponse(
                        List.of(), 0, 0, 0, 0, 0, 0, 0, 0.0));

        mockMvc.perform(post("/api/furniture/cutting/layout")
                        .contextPath("/api/furniture")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sheetCount").value(0));

        verify(cuttingLayoutService).calculate(argThat(List::isEmpty));
    }

    @Test
    void shouldReturnBadRequestWithDomainCodeForOversizedBoard() throws Exception {
        BoardDto oversized = BoardDto.builder()
                .boardName("SIDE_NAME")
                .sideX(3000)
                .sideY(1000)
                .quantity(1)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
        when(cuttingLayoutService.calculate(any()))
                .thenThrow(new JobServiceException(
                        "ex.calculation.job.rectangle.too.large",
                        "Board does not fit any available stock sheet"));

        mockMvc.perform(post("/cutting/layout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of(oversized))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                .andExpect(jsonPath("$.errors[0].code")
                        .value("ex.calculation.job.rectangle.too.large"));
    }

    private CuttingLayoutResponse response() {
        PlacementDto placement = new PlacementDto(0, 0, 400, 500, false, "SIDE_NAME", "Bok");
        CutDto cut = new CutDto("SPLIT_X", 400, 0, 2000, 2000, 0);
        OffcutDto offcut = new OffcutDto(403, 0, 597, 2000, 1_194_000, true);
        SheetDto sheet = new SheetDto(
                1, 1000, 2000, "CHIPBOARD", "WHITE", 18, "NEW_SHEET", 3,
                List.of(placement), List.of(cut), List.of(offcut),
                200_000, 1_194_000, 6_000, 2_000, 1, 0.1);
        return new CuttingLayoutResponse(
                List.of(sheet), 1, 2_000, 1, 2_000_000, 200_000, 1_194_000, 6_000, 0.1);
    }
}
