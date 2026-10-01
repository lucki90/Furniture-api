package pl.lucki.furniture_api.api.material;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialOptionsController")
class MaterialOptionsControllerTest {

    @Mock
    private BoardVariantRepository boardVariantRepository;
    @Mock
    private MaterialRepository materialRepository;
    @Mock
    private ComponentRepository componentRepository;
    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private MaterialOptionsController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /materials/options/materials returns active materials")
    void getMaterialOptionsReturnsList() throws Exception {
        when(materialRepository.findAllActive()).thenReturn(List.of(materialEntity()));

        mockMvc.perform(get("/materials/options/materials"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].code").value("CHIPBOARD"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    @DisplayName("GET /materials/options/materials returns an empty list")
    void getMaterialOptionsReturnsEmptyList() throws Exception {
        when(materialRepository.findAllActive()).thenReturn(List.of());

        mockMvc.perform(get("/materials/options/materials"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /materials/options/components returns active components")
    void getComponentOptionsReturnsList() throws Exception {
        when(componentRepository.findAllActive()).thenReturn(List.of(componentEntity()));

        mockMvc.perform(get("/materials/options/components"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].code").value("BLUM_HINGE"));
    }

    @Test
    @DisplayName("GET /materials/options/jobs returns active jobs")
    void getJobOptionsReturnsList() throws Exception {
        when(jobRepository.findAllActive()).thenReturn(List.of(jobEntity()));

        mockMvc.perform(get("/materials/options/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].code").value("CUTTING"));
    }

    @Test
    @DisplayName("GET /materials/options/board-colors returns distinct active colors")
    void getBoardColorOptionsReturnsDistinctActiveColors() throws Exception {
        BoardVariantEntity active = boardVariant("WHITE", "White", true);
        BoardVariantEntity duplicate = boardVariant("WHITE", "White", true);
        BoardVariantEntity inactive = boardVariant("BLACK", "Black", false);
        when(boardVariantRepository.searchByMaterialCode(eq("CHIPBOARD"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(inactive, active, duplicate)));

        mockMvc.perform(get("/materials/options/board-colors")
                        .param("materialCode", "CHIPBOARD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].colorCode").value("WHITE"))
                .andExpect(jsonPath("$[0].colorName").value("White"));

        verify(boardVariantRepository).searchByMaterialCode(eq("CHIPBOARD"), any(Pageable.class));
    }

    private MaterialEntity materialEntity() {
        return MaterialEntity.builder()
                .id(1L)
                .code("CHIPBOARD")
                .translationKey("material.chipboard")
                .densityKgDm3(new BigDecimal("0.72"))
                .build();
    }

    private ComponentEntity componentEntity() {
        ComponentEntity component = new ComponentEntity();
        component.setId(2L);
        component.setCode("BLUM_HINGE");
        component.setCategory("HINGE");
        component.setTranslationKey("component.blum_hinge");
        return component;
    }

    private JobEntity jobEntity() {
        JobEntity job = new JobEntity();
        job.setId(3L);
        job.setCode("CUTTING");
        job.setCategory("CUTTING");
        job.setTranslationKey("job.cutting");
        return job;
    }

    private BoardVariantEntity boardVariant(String colorCode, String colorName, boolean active) {
        return BoardVariantEntity.builder()
                .material(materialEntity())
                .thicknessMm(18)
                .colorCode(colorCode)
                .colorName(colorName)
                .colorHex("#FFFFFF")
                .priceEntryId(100L)
                .active(active)
                .build();
    }
}
