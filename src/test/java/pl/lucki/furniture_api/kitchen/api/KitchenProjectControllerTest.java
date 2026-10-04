package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.exception.ResourceConflictException;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallDetailResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Unit tests for KitchenController project management endpoints. Uses standalone MockMvc setup with mocked
 * dependencies.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProject Controller Tests")
@AutoConfigureMockMvc(addFilters = false)
class KitchenProjectControllerTest {

    private static final String BASE_URL = "/kitchen/projects";
    private static final Long USER_ID = 1L;
    private static final Long PROJECT_ID = 100L;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    @Mock
    private KitchenService kitchenService;
    @Mock
    private KitchenProjectService kitchenProjectService;
    @Mock
    private KitchenProjectManagementService projectManagementService;
    @Mock
    private ProjectPricingService projectPricingService;
    @Mock
    private ProjectOfferPdfArchiveService offerPdfArchiveService;
    @Mock
    private CurrentUserProvider currentUserProvider;
    // Test data
    private CreateKitchenProjectRequest validCreateRequest;
    private KitchenProjectDetailResponse detailResponse;
    private KitchenProjectListResponse listResponse;

    @BeforeEach
    void setUp() {
        org.mockito.Mockito.lenient().when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);

        KitchenController kitchenController = new KitchenController(
                kitchenService,
                kitchenProjectService,
                projectManagementService,
                projectPricingService,
                offerPdfArchiveService,
                currentUserProvider
        );

        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules(); // For Java 8 date/time support

        mockMvc = MockMvcBuilders.standaloneSetup(kitchenController)
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();

        validCreateRequest = createValidProjectRequest();
        detailResponse = createDetailResponse();
        listResponse = createListResponse();
    }

    private CreateKitchenProjectRequest createValidProjectRequest() {
        return CreateKitchenProjectRequest.builder()
                .name("Test Kitchen")
                .description("Test kitchen project")
                .walls(List.of(createValidWallRequest()))
                .build();
    }

    private ProjectWallRequest createValidWallRequest() {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3000)
                .heightMm(2400)
                .cabinets(List.of(createValidCabinetRequest()))
                .build();
    }

    private ProjectCabinetRequest createValidCabinetRequest() {
        return ProjectCabinetRequest.builder()
                .cabinetId("cab1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(600)
                .depth(560)
                .positionX(0)
                .positionY(0)
                .shelfQuantity(1)
                .varnishedFront(false)
                .materialRequest(createMaterialRequest())
                .build();
    }

    private MaterialRequest createMaterialRequest() {
        return MaterialRequest.builder()
                .boxMaterial("CHIPBOARD")
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .boxVeneerColor("WHITE")
                .frontMaterial("MDF")
                .frontBoardThickness(18)
                .frontColor("WHITE")
                .frontVeneerColor(null)
                .build();
    }

    private KitchenProjectDetailResponse createDetailResponse() {
        CabinetPlacementResponse cabinet = CabinetPlacementResponse.builder()
                .id(1L)
                .cabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .positionX(0)
                .positionY(0)
                .widthMm(600)
                .heightMm(720)
                .depthMm(560)
                .boxMaterialCode("CHIPBOARD")
                .boxThicknessMm(18)
                .boxColorCode("WHITE")
                .frontMaterialCode("MDF")
                .frontThicknessMm(18)
                .frontColorCode("WHITE")
                .boardsCost(BigDecimal.valueOf(400))
                .componentsCost(BigDecimal.valueOf(200))
                .jobsCost(BigDecimal.valueOf(150))
                .totalCost(BigDecimal.valueOf(750))
                .displayOrder(0)
                .build();

        WallDetailResponse wall = WallDetailResponse.builder()
                .id(1L)
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3000)
                .heightMm(2400)
                .wallCost(BigDecimal.valueOf(1500))
                .cabinets(List.of(cabinet))
                .cabinetCount(1)
                .usedWidthMm(600)
                .remainingWidthMm(2400)
                .build();

        return KitchenProjectDetailResponse.builder()
                .id(PROJECT_ID)
                .name("Test Kitchen")
                .description("Test kitchen project")
                .status(ProjectStatusEnum.DRAFT)
                .version(1)
                .totalCost(BigDecimal.valueOf(1500))
                .totalBoardsCost(BigDecimal.valueOf(800))
                .totalComponentsCost(BigDecimal.valueOf(400))
                .totalJobsCost(BigDecimal.valueOf(300))
                .walls(List.of(wall))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ============ Helper methods ============

    private KitchenProjectListResponse createListResponse() {
        return KitchenProjectListResponse.builder()
                .id(PROJECT_ID)
                .name("Test Kitchen")
                .description("Test kitchen project")
                .status(ProjectStatusEnum.DRAFT)
                .totalCost(BigDecimal.valueOf(1500))
                .wallCount(1)
                .cabinetCount(2)
                .version(1)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("POST /kitchen/projects - Create Project")
    class CreateProjectTests {

        @Test
        @DisplayName("Should create project successfully with valid request")
        void shouldCreateProjectSuccessfully() throws Exception {
            // given
            when(projectManagementService.createProject(any(), eq(USER_ID)))
                    .thenReturn(detailResponse);

            // when/then
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-User-Id", USER_ID)
                            .content(objectMapper.writeValueAsString(validCreateRequest)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(PROJECT_ID))
                    .andExpect(jsonPath("$.name").value("Test Kitchen"))
                    .andExpect(jsonPath("$.status").value("DRAFT"))
                    .andExpect(jsonPath("$.totalCost").value(1500.00))
                    .andExpect(jsonPath("$.walls").isArray())
                    .andExpect(jsonPath("$.walls.length()").value(1));
        }

        @Test
        @DisplayName("Should use default userId when header not provided")
        void shouldUseDefaultUserId() throws Exception {
            // given
            when(projectManagementService.createProject(any(), eq(1L)))
                    .thenReturn(detailResponse);

            // when/then
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validCreateRequest)))
                    .andExpect(status().isCreated());
        }
    }

    @Nested
    @DisplayName("GET /kitchen/projects - List Projects")
    class ListProjectsTests {

        @Test
        @DisplayName("Should return list of projects for user")
        void shouldReturnProjectsList() throws Exception {
            // given
            when(projectManagementService.getProjectsForUser(USER_ID))
                    .thenReturn(List.of(listResponse));

            // when/then
            mockMvc.perform(get(BASE_URL)
                            .header("X-User-Id", USER_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(PROJECT_ID))
                    .andExpect(jsonPath("$[0].name").value("Test Kitchen"))
                    .andExpect(jsonPath("$[0].status").value("DRAFT"))
                    .andExpect(jsonPath("$[0].wallCount").value(1))
                    .andExpect(jsonPath("$[0].cabinetCount").value(2));
        }

        @Test
        @DisplayName("Should return empty list when no projects exist")
        void shouldReturnEmptyList() throws Exception {
            // given
            when(projectManagementService.getProjectsForUser(USER_ID))
                    .thenReturn(Collections.emptyList());

            // when/then
            mockMvc.perform(get(BASE_URL)
                            .header("X-User-Id", USER_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Nested
    @DisplayName("GET /kitchen/projects/{id} - Get Project by ID")
    class GetProjectByIdTests {

        @Test
        @DisplayName("Should return project details")
        void shouldReturnProjectDetails() throws Exception {
            // given
            when(projectManagementService.getProjectById(PROJECT_ID, USER_ID))
                    .thenReturn(detailResponse);

            // when/then
            mockMvc.perform(get(BASE_URL + "/{projectId}", PROJECT_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(PROJECT_ID))
                    .andExpect(jsonPath("$.name").value("Test Kitchen"))
                    .andExpect(jsonPath("$.status").value("DRAFT"))
                    .andExpect(jsonPath("$.totalCost").value(1500.00))
                    .andExpect(jsonPath("$.totalBoardsCost").value(800.00))
                    .andExpect(jsonPath("$.totalComponentsCost").value(400.00))
                    .andExpect(jsonPath("$.totalJobsCost").value(300.00))
                    .andExpect(jsonPath("$.walls").isArray())
                    .andExpect(jsonPath("$.walls[0].wallType").value("MAIN"))
                    .andExpect(jsonPath("$.walls[0].cabinets").isArray());
        }

        @Test
        @DisplayName("Should return validation error when project belongs to another user")
        void shouldReturnValidationErrorWhenProjectBelongsToAnotherUser() throws Exception {
            when(projectManagementService.getProjectById(PROJECT_ID, USER_ID))
                    .thenThrow(new KitchenLayoutException(
                            "ex.project.not.found",
                            "Project not found or access denied: projectId=100, ownerId=1"));

            mockMvc.perform(get(BASE_URL + "/{projectId}", PROJECT_ID))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.project.not.found"));
        }
    }

    @Nested
    @DisplayName("PUT /kitchen/projects/{id} - Update Project")
    class UpdateProjectTests {

        @Test
        @DisplayName("L1: zapis na nieaktualnej wersji — 409 z kodem ex.project.version.conflict")
        void shouldReturnConflictForStaleVersion() throws Exception {
            when(projectManagementService.updateProject(eq(PROJECT_ID), any(UpdateKitchenProjectRequest.class),
                    eq(USER_ID))).thenThrow(new ResourceConflictException("ex.project.version.conflict", "stale"));

            mockMvc.perform(put(BASE_URL + "/{projectId}", PROJECT_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(UpdateKitchenProjectRequest.builder()
                                    .name("Kuchnia").walls(List.of(createValidWallRequest()))
                                    .expectedVersion(3).build())))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("ex.project.version.conflict"));
        }

        @Test
        @DisplayName("Should update project successfully")
        void shouldUpdateProjectSuccessfully() throws Exception {
            // given
            UpdateKitchenProjectRequest updateRequest = UpdateKitchenProjectRequest.builder()
                    .name("Updated Kitchen")
                    .description("Updated description")
                    .status(ProjectStatusEnum.OFFER_SENT)
                    .walls(List.of(createValidWallRequest()))
                    .build();

            KitchenProjectDetailResponse updatedResponse = createDetailResponse();
            updatedResponse.setName("Updated Kitchen");
            updatedResponse.setVersion(2);

            when(projectManagementService.updateProject(eq(PROJECT_ID), any(), eq(USER_ID)))
                    .thenReturn(updatedResponse);

            // when/then
            mockMvc.perform(put(BASE_URL + "/{projectId}", PROJECT_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-User-Id", USER_ID)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Updated Kitchen"))
                    .andExpect(jsonPath("$.version").value(2));
        }
    }

    @Nested
    @DisplayName("DELETE /kitchen/projects/{id} - Delete Project")
    class DeleteProjectTests {

        @Test
        @DisplayName("Should delete project successfully")
        void shouldDeleteProjectSuccessfully() throws Exception {
            // given
            doNothing().when(projectManagementService).deleteProject(PROJECT_ID, USER_ID);

            // when/then
            mockMvc.perform(delete(BASE_URL + "/{projectId}", PROJECT_ID)
                            .header("X-User-Id", USER_ID))
                    .andExpect(status().isNoContent());
        }
    }
}
