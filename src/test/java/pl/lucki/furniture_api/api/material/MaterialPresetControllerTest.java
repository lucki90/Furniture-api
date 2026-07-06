package pl.lucki.furniture_api.api.material;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.material.dto.response.MaterialPresetResponse;
import pl.lucki.furniture_api.domain.material.MaterialPresetService;

@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialPresetController")
class MaterialPresetControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MaterialPresetService materialPresetService;

    @InjectMocks
    private MaterialPresetController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /material-presets should return active presets")
    void shouldReturnActivePresets() throws Exception {
        when(materialPresetService.listActivePresets()).thenReturn(List.of(MaterialPresetResponse.builder()
                .code("WHITE_STANDARD")
                .translationKey("MATERIAL_PRESET.WHITE_STANDARD")
                .defaultPreset(true)
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD")
                        .boxBoardThickness(18)
                        .boxColor("WHITE")
                        .boxVeneerColor("WHITE")
                        .frontMaterial("CHIPBOARD")
                        .frontBoardThickness(18)
                        .frontColor("WHITE")
                        .frontVeneerColor("WHITE")
                        .build())
                .backMaterial("HDF")
                .backBoardThickness(3)
                .backColor("NATURAL")
                .build()));

        mockMvc.perform(get("/material-presets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("WHITE_STANDARD"))
                .andExpect(jsonPath("$[0].defaultPreset").value(true))
                .andExpect(jsonPath("$[0].materialRequest.boxMaterial").value("CHIPBOARD"))
                .andExpect(jsonPath("$[0].backMaterial").value("HDF"));
    }
}
