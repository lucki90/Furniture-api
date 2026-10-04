package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.ProjectEventResponse;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectEventSummary;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectEventType;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectHistoryController")
class ProjectHistoryControllerTest {

    private static final Long USER_ID = 1L;
    private static final Long PROJECT_ID = 100L;

    @Mock
    private ProjectHistoryService historyService;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectHistoryController(historyService, currentUserProvider))
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /history — oś czasu z podsumowaniem i informacją o wersji")
    void history() throws Exception {
        when(historyService.getHistory(PROJECT_ID, USER_ID)).thenReturn(List.of(ProjectEventResponse.builder()
                .id(7L)
                .type(ProjectEventType.SAVED)
                .version(2)
                .actorName("Jan Stolarz")
                .createdAt(LocalDateTime.of(2026, 10, 4, 12, 30))
                .summary(ProjectEventSummary.builder()
                        .cabinetsBefore(3)
                        .cabinetsAfter(4)
                        .addedByType(Map.of("BASE_WITH_DRAWERS", 1))
                        .totalCostAfter(new BigDecimal("4200.00"))
                        .build())
                .restorable(true)
                .build()));

        mockMvc.perform(get("/kitchen/projects/{projectId}/history", PROJECT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("SAVED"))
                .andExpect(jsonPath("$[0].version").value(2))
                .andExpect(jsonPath("$[0].createdAt").value("2026-10-04 12:30:00"))
                .andExpect(jsonPath("$[0].restorable").value(true))
                .andExpect(jsonPath("$[0].summary.addedByType.BASE_WITH_DRAWERS").value(1))
                .andExpect(jsonPath("$[0].summary.statusFrom").doesNotExist());
    }

    @Test
    @DisplayName("GET /history/versions/{version} — projekt w wersji z historii")
    void version() throws Exception {
        when(historyService.getVersion(PROJECT_ID, 1, USER_ID)).thenReturn(KitchenProjectDetailResponse.builder()
                .id(PROJECT_ID)
                .name("Kuchnia")
                .version(1)
                .walls(List.of())
                .build());

        mockMvc.perform(get("/kitchen/projects/{projectId}/history/versions/{version}", PROJECT_ID, 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    @DisplayName("GET /history cudzego projektu — błąd ex.project.not.found")
    void foreignProject() throws Exception {
        when(historyService.getHistory(PROJECT_ID, USER_ID)).thenThrow(new KitchenLayoutException(
                "ex.project.not.found", "Project not found or access denied"));

        mockMvc.perform(get("/kitchen/projects/{projectId}/history", PROJECT_ID))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].code").value("ex.project.not.found"));
    }
}
