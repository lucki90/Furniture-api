package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.CloneProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopEdgeType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.plinth.FeetType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFootprintFactory;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerIssueDetector;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerOwnershipResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopologyResolver;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import java.util.Set;
import pl.lucki.furniture_api.domain.job.cutting.CuttingDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;

@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProjectManagementService Tests")
class KitchenProjectManagementServiceTest {

    private static final Long USER_ID = 1L;
    private static final Long PROJECT_ID = 100L;
    @Mock
    private KitchenProjectRepository projectRepository;
    @Mock
    private AppUserRepository userRepository;
    @Mock
    private KitchenProjectService calculationService;
    @Mock
    private PlacementValidator placementValidator;
    @Mock
    private EnclosureCalculationService enclosureCalculationService;
    @Mock
    private UserSettingsService userSettingsService;
    @Mock
    private ProjectHistoryService historyService;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();
    @Spy
    private CrossWallPlacementValidator crossWallPlacementValidator = new CrossWallPlacementValidator(
            new WallTopologyResolver(),
            new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver()));
    private KitchenProjectManagementService managementService;
    @Captor
    private ArgumentCaptor<KitchenProjectEntity> projectCaptor;
    private AppUserEntity testUser;
    private CreateKitchenProjectRequest createRequest;
    private CabinetSummary cabinetSummary;

    @BeforeEach
    void setUp() {
        managementService = new KitchenProjectManagementService(projectRepository, userRepository,
                calculationService, placementValidator, objectMapper,
                new ProjectResponseMapper(objectMapper, enclosureCalculationService, userSettingsService),
                historyService, userSettingsService, crossWallPlacementValidator);
        testUser = createTestUser(USER_ID);
        createRequest = createValidProjectRequest();
        cabinetSummary = createCabinetSummary();
        lenient().when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultFillerWidthMm(50)
                .build());
    }

    private AppUserEntity createTestUser(Long id) {
        AppUserEntity user = new AppUserEntity();
        user.setId(id);
        user.setEmail("test" + id + "@test.com");
        user.setPassword("password");
        user.setRole("USER");
        user.setIsActive(true);
        return user;
    }

    private CreateKitchenProjectRequest createValidProjectRequest() {
        return CreateKitchenProjectRequest.builder()
                .name("Test Kitchen")
                .description("Test kitchen project")
                .walls(List.of(createWallRequest(WallTypeEnum.MAIN, 3000)))
                .build();
    }

    private ProjectWallRequest createWallRequest(WallTypeEnum wallType, int widthMm) {
        return ProjectWallRequest.builder()
                .wallType(wallType)
                .widthMm(widthMm)
                .heightMm(2400)
                .cabinets(List.of(createCabinetRequest("cab1", 0)))
                .build();
    }

    private ProjectCabinetRequest createCabinetRequest(String cabinetId, int positionX) {
        return ProjectCabinetRequest.builder()
                .cabinetId(cabinetId)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(600)
                .depth(560)
                .positionX(positionX)
                .positionY(0)
                .shelfQuantity(1)
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD")
                        .boxBoardThickness(18)
                        .boxColor("WHITE")
                        .boxVeneerColor("WHITE")
                        .frontMaterial("MDF")
                        .frontBoardThickness(18)
                        .frontColor("WHITE")
                        .build())
                .build();
    }

    /** Kalkulacja projektu jak {@code calculate-all}: każda szafka dostaje {@link #cabinetSummary}, bez dodatków. */
    private MultiWallCalculateResponse calculatedProject(MultiWallCalculateRequest request) {
        List<WallCalculationSummary> walls = request.getWalls().stream()
                .map(wall -> {
                    List<CabinetSummary> cabinets = wall.getCabinets() == null ? List.of()
                            : wall.getCabinets().stream().map(cabinet -> cabinetSummary).toList();
                    return WallCalculationSummary.builder()
                            .wallType(wall.getWallType())
                            .cabinets(cabinets)
                            .wallTotalCost(cabinetSummary.getTotalCost().multiply(BigDecimal.valueOf(cabinets.size())))
                            .build();
                })
                .toList();
        return MultiWallCalculateResponse.builder()
                .walls(walls)
                .totalProjectCost(walls.stream()
                        .map(WallCalculationSummary::getWallTotalCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
    }

    private CabinetSummary createCabinetSummary() {
        return CabinetSummary.builder()
                .cabinetId("cab1")
                .kitchenCabinetType("BASE_ONE_DOOR")
                .positionX(0)
                .positionY(0)
                .width(600)
                .height(720)
                .depth(560)
                .boardCost(BigDecimal.valueOf(400))
                .componentCost(BigDecimal.valueOf(200))
                .jobCost(BigDecimal.valueOf(150))
                .totalCost(BigDecimal.valueOf(750))
                .boards(new HashSet<>())
                .components(new HashSet<>())
                .jobs(new HashSet<>())
                .build();
    }

    private KitchenProjectEntity createProjectEntity(Long id, String name) {
        KitchenProjectEntity project = KitchenProjectEntity.builder()
                .id(id)
                .name(name)
                .status(ProjectStatusEnum.DRAFT)
                .totalCost(BigDecimal.valueOf(1500))
                .totalBoardsCost(BigDecimal.valueOf(800))
                .totalComponentsCost(BigDecimal.valueOf(400))
                .totalJobsCost(BigDecimal.valueOf(300))
                .version(1)
                .isActive(true)
                .owner(testUser)
                .walls(new HashSet<>())
                .build();
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        return project;
    }

    // ============ Helper methods ============

    private KitchenProjectEntity createProjectEntityWithWallsAndCabinets() {
        KitchenProjectEntity project = createProjectEntity(PROJECT_ID, "Test Kitchen");

        KitchenWallEntity wall = KitchenWallEntity.builder()
                .id(1L)
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3000)
                .heightMm(2400)
                .wallCost(BigDecimal.valueOf(1500))
                .cabinetPlacements(new HashSet<>())
                .build();

        KitchenCabinetPlacementEntity cabinet1 = createCabinetPlacement(1L, 0);
        KitchenCabinetPlacementEntity cabinet2 = createCabinetPlacement(2L, 600);

        wall.addCabinetPlacement(cabinet1);
        wall.addCabinetPlacement(cabinet2);
        project.addWall(wall);

        return project;
    }

    private KitchenCabinetPlacementEntity createCabinetPlacement(Long id, int positionX) {
        return KitchenCabinetPlacementEntity.builder()
                .id(id)
                .positionX(positionX)
                .positionY(0)
                .cabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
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
    }

    @Nested
    @DisplayName("Create Project Tests")
    class CreateProjectTests {

        @Test
        @DisplayName("Should create project with single wall and cabinet")
        void shouldCreateProjectWithSingleWallAndCabinet() {
            // given
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            // when
            KitchenProjectDetailResponse response = managementService.createProject(createRequest, USER_ID);

            // then
            assertThat(response).isNotNull();
            assertThat(response.getId()).isEqualTo(PROJECT_ID);
            assertThat(response.getName()).isEqualTo("Test Kitchen");
            assertThat(response.getStatus()).isEqualTo(ProjectStatusEnum.DRAFT);
            assertThat(response.getWalls()).hasSize(1);
            assertThat(response.getWalls().get(0).getCabinets()).hasSize(1);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity savedProject = projectCaptor.getValue();
            assertThat(savedProject.getOwner()).isEqualTo(testUser);
            assertThat(savedProject.getTotalBoardsCost()).isEqualTo(BigDecimal.valueOf(400));
            assertThat(savedProject.getTotalComponentsCost()).isEqualTo(BigDecimal.valueOf(200));
            assertThat(savedProject.getTotalJobsCost()).isEqualTo(BigDecimal.valueOf(150));
            assertThat(savedProject.getTotalCost()).isEqualTo(BigDecimal.valueOf(750));
        }

        @Test
        @DisplayName("Should persist and return inset front mounting")
        void shouldPersistAndReturnInsetFrontMounting() throws Exception {
            createRequest.getWalls().get(0).getCabinets().get(0)
                    .setFrontMountingType(FrontMountingTypeEnum.INSET);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            KitchenProjectDetailResponse response = managementService.createProject(createRequest, USER_ID);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenCabinetPlacementEntity savedCabinet = projectCaptor.getValue().getWalls().iterator().next()
                    .getCabinetPlacements().iterator().next();
            ProjectCabinetRequest savedConfig = objectMapper.readValue(
                    savedCabinet.getConfigurationJson(), ProjectCabinetRequest.class);
            assertThat(savedConfig.getFrontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
            assertThat(response.getWalls().get(0).getCabinets().get(0).getFrontMountingType())
                    .isEqualTo(FrontMountingTypeEnum.INSET);
        }

        @Test
        @DisplayName("Should create project with multiple walls")
        void shouldCreateProjectWithMultipleWalls() {
            // given
            CreateKitchenProjectRequest multiWallRequest = CreateKitchenProjectRequest.builder()
                    .name("Multi Wall Kitchen")
                    .walls(List.of(
                            createWallRequest(WallTypeEnum.MAIN, 3000),
                            createWallRequest(WallTypeEnum.LEFT, 2000),
                            createWallRequest(WallTypeEnum.RIGHT, 2000)
                    ))
                    .build();

            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            // when
            KitchenProjectDetailResponse response = managementService.createProject(multiWallRequest, USER_ID);

            // then
            assertThat(response.getWalls()).hasSize(3);
            // 3 walls x 1 cabinet each = 3 x 750 = 2250 total cost
            assertThat(response.getTotalCost()).isEqualTo(BigDecimal.valueOf(2250));
        }

        @Test
        @DisplayName("Should throw exception when user not found")
        void shouldThrowExceptionWhenUserNotFound() {
            // given
            when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.createProject(createRequest, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.user.not.found");
            assertThat(exception.getLogMessage()).isEqualTo("User not found: 1");

            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when cabinets overlap")
        void shouldThrowExceptionWhenCabinetsOverlap() {
            // given
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doThrow(new KitchenLayoutException("ex.cabinets.overlap", "Cabinets 'cab1' and 'cab2' overlap"))
                    .when(placementValidator).validateForWall(any(ProjectWallRequest.class));

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.createProject(createRequest, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.cabinets.overlap");
            assertThat(exception.getLogMessage()).isEqualTo("Cabinets 'cab1' and 'cab2' overlap");

            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject saving a project with cabinets colliding in the corner")
        void shouldRejectCrossWallCollisionOnSave() {
            // given — szafka MAIN przy START i szafka LEFT przy END stoją w tym samym kwadracie narożnym
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("L kitchen")
                    .walls(List.of(
                            ProjectWallRequest.builder().wallType(WallTypeEnum.MAIN).widthMm(3000).heightMm(2400)
                                    .cabinets(List.of(createCabinetRequest("main-1", 0))).build(),
                            ProjectWallRequest.builder().wallType(WallTypeEnum.LEFT).widthMm(2400).heightMm(2400)
                                    .cabinets(List.of(createCabinetRequest("left-1", 1800))).build()))
                    .build();

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.createProject(request, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.cabinets.overlap.cross.wall");
            assertThat(exception.getArguments())
                    .containsEntry("cabinetId1", "main-1")
                    .containsEntry("cabinetId2", "left-1");

            verify(projectRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should create project with empty walls (no cabinets)")
        void shouldCreateProjectWithEmptyWalls() {
            // given
            CreateKitchenProjectRequest emptyWallRequest = CreateKitchenProjectRequest.builder()
                    .name("Empty Wall Kitchen")
                    .walls(List.of(
                            ProjectWallRequest.builder()
                                    .wallType(WallTypeEnum.MAIN)
                                    .widthMm(3000)
                                    .heightMm(2400)
                                    .cabinets(Collections.emptyList())
                                    .build()
                    ))
                    .build();

            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            // when
            KitchenProjectDetailResponse response = managementService.createProject(emptyWallRequest, USER_ID);

            // then
            assertThat(response.getWalls()).hasSize(1);
            assertThat(response.getWalls().get(0).getCabinets()).isEmpty();
            assertThat(response.getTotalCost()).isEqualTo(BigDecimal.ZERO);

            // Walidator JEST wywoływany nawet dla pustej listy szafek — wymiary ściany / wyspy
            // muszą zostać sprawdzone już przy zapisie (no-op dla placement, ale dimensions check).
            verify(placementValidator).validateForWall(any(ProjectWallRequest.class));
        }
    }

    @Nested
    @DisplayName("Get Projects Tests")
    class GetProjectsTests {

        @Test
        @DisplayName("Should return all projects for user")
        void shouldReturnAllProjectsForUser() {
            // given
            KitchenProjectEntity project1 = createProjectEntity(100L, "Kitchen 1");
            KitchenProjectEntity project2 = createProjectEntity(101L, "Kitchen 2");

            when(projectRepository.findByOwnerIdAndIsActiveTrueOrderByCreatedAtDesc(USER_ID))
                    .thenReturn(List.of(project1, project2));

            // when
            List<KitchenProjectListResponse> projects = managementService.getProjectsForUser(USER_ID);

            // then
            assertThat(projects).hasSize(2);
            assertThat(projects.get(0).getName()).isEqualTo("Kitchen 1");
            assertThat(projects.get(1).getName()).isEqualTo("Kitchen 2");
        }

        @Test
        @DisplayName("Should return empty list when user has no projects")
        void shouldReturnEmptyListWhenNoProjects() {
            // given
            when(projectRepository.findByOwnerIdAndIsActiveTrueOrderByCreatedAtDesc(USER_ID))
                    .thenReturn(Collections.emptyList());

            // when
            List<KitchenProjectListResponse> projects = managementService.getProjectsForUser(USER_ID);

            // then
            assertThat(projects).isEmpty();
        }

        @Test
        @DisplayName("Should return project by ID with full details")
        void shouldReturnProjectByIdWithDetails() {
            // given
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            // when
            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            // then
            assertThat(response.getId()).isEqualTo(PROJECT_ID);
            assertThat(response.getName()).isEqualTo("Test Kitchen");
            assertThat(response.getWalls()).hasSize(1);
            assertThat(response.getWalls().get(0).getCabinets()).hasSize(2);
        }

        @Test
        @DisplayName("Should default a legacy project without front mounting to overlay")
        void shouldDefaultLegacyProjectWithoutFrontMountingToOverlay() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenCabinetPlacementEntity legacyCabinet = project.getWalls().iterator().next()
                    .getCabinetPlacements().iterator().next();
            ProjectCabinetRequest legacyConfig = createCabinetRequest("legacy-overlay", legacyCabinet.getPositionX());
            ObjectNode legacyJson = objectMapper.valueToTree(legacyConfig);
            legacyJson.remove("frontMountingType");
            legacyCabinet.setConfigurationJson(objectMapper.writeValueAsString(legacyJson));

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            var loaded = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "legacy-overlay".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            assertThat(loaded.getFrontMountingType()).isEqualTo(FrontMountingTypeEnum.OVERLAY);
        }

        @Test
        @DisplayName("Nazwa szafki wraca przy odczycie, a zapis bez nazwy (także sprzed pola) daje null")
        void shouldRestoreCabinetNameOnLoad() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            var placements = project.getWalls().iterator().next().getCabinetPlacements().iterator();
            KitchenCabinetPlacementEntity named = placements.next();
            KitchenCabinetPlacementEntity legacy = placements.next();
            ProjectCabinetRequest namedConfig = createCabinetRequest("cabinet-1", named.getPositionX());
            namedConfig.setName("Zlewozmywak");
            named.setConfigurationJson(objectMapper.writeValueAsString(namedConfig));
            ObjectNode legacyJson = objectMapper.valueToTree(createCabinetRequest("Szuflady", legacy.getPositionX()));
            legacyJson.remove("name");
            legacy.setConfigurationJson(objectMapper.writeValueAsString(legacyJson));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getWalls().get(0).getCabinets())
                    .extracting(CabinetPlacementResponse::getCabinetId, CabinetPlacementResponse::getName)
                    .containsExactlyInAnyOrder(tuple("cabinet-1", "Zlewozmywak"), tuple("Szuflady", null));
        }

        @Test
        @DisplayName("Nazwa szafki trafia do zapisanej konfiguracji szafki")
        void shouldPersistCabinetNameInConfiguration() throws Exception {
            ProjectCabinetRequest cabinet = createCabinetRequest("cabinet-1", 0);
            cabinet.setName("Zlewozmywak");
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Named Kitchen")
                    .walls(List.of(ProjectWallRequest.builder()
                            .wallType(WallTypeEnum.MAIN)
                            .widthMm(3000)
                            .heightMm(2400)
                            .cabinets(List.of(cabinet))
                            .build()))
                    .build();
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            managementService.createProject(request, USER_ID);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenCabinetPlacementEntity saved = projectCaptor.getValue().getWalls().iterator().next()
                    .getCabinetPlacements().iterator().next();
            ProjectCabinetRequest persisted = objectMapper.readValue(saved.getConfigurationJson(),
                    ProjectCabinetRequest.class);
            assertThat(persisted.getCabinetId()).isEqualTo("cabinet-1");
            assertThat(persisted.getName()).isEqualTo("Zlewozmywak");
        }

        @Test
        @DisplayName("Should round-trip drawer layout, custom heights and drainer front")
        void shouldRoundTripTypeSpecificCabinetSettings() throws Exception {
            ProjectCabinetRequest drawers = createCabinetRequest("drawers-custom", 0);
            drawers.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
            drawers.setDrawerLayoutType(DrawerLayoutTypeEnum.CUSTOM);
            drawers.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(3)
                    .drawerFrontDetails(List.of(
                            DrawerFrontDetail.builder().height(140).build(),
                            DrawerFrontDetail.builder().height(220).build(),
                            DrawerFrontDetail.builder().height(348).build()))
                    .build());
            ProjectCabinetRequest drainer = createCabinetRequest("drainer-doors", 600);
            drainer.setKitchenCabinetType(KitchenCabinetTypeEnum.UPPER_DRAINER);
            drainer.setPositionY(1500);
            drainer.setWidth(800);
            drainer.setDepth(320);
            drainer.setDrainerFrontType(DrainerFrontTypeEnum.TWO_DOORS);
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Type-specific settings")
                    .walls(List.of(ProjectWallRequest.builder()
                            .wallType(WallTypeEnum.MAIN)
                            .widthMm(3000)
                            .heightMm(2600)
                            .cabinets(List.of(drawers, drainer))
                            .build()))
                    .build();
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            KitchenProjectDetailResponse response = managementService.createProject(request, USER_ID);

            CabinetPlacementResponse loadedDrawers = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "drawers-custom".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            CabinetPlacementResponse loadedDrainer = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "drainer-doors".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            assertThat(loadedDrawers.getDrawerLayoutType()).isEqualTo(DrawerLayoutTypeEnum.CUSTOM);
            assertThat(loadedDrawers.getDrawerCustomHeightsMm()).containsExactly(140, 220, 348);
            assertThat(loadedDrainer.getDrainerFrontType()).isEqualTo(DrainerFrontTypeEnum.TWO_DOORS);

            verify(projectRepository).save(projectCaptor.capture());
            assertThat(projectCaptor.getValue().getWalls().iterator().next().getCabinetPlacements())
                    .allSatisfy(placement -> assertThat(placement.getConfigurationJson()).isNotBlank());
        }

        @Test
        @DisplayName("Should price project with wall extras, corner joint, project cutting and waste (BE-28)")
        void shouldPriceProjectWithWallExtras() {
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Kuchnia z blatem")
                    .walls(List.of(ProjectWallRequest.builder()
                            .wallType(WallTypeEnum.MAIN)
                            .widthMm(3000)
                            .heightMm(2600)
                            .cabinets(List.of(createCabinetRequest("cabinet-1", 0)))
                            .build()))
                    .build();
            CountertopResponse countertop = CountertopResponse.builder()
                    .enabled(true)
                    .totalMaterialCost(new BigDecimal("300.00"))
                    .totalComponentsCost(new BigDecimal("20.00"))
                    .totalCuttingCost(new BigDecimal("30.00"))
                    .totalEdgingCost(new BigDecimal("10.00"))
                    .totalCost(new BigDecimal("360.00"))
                    .build();
            MultiWallCalculateResponse calculation = MultiWallCalculateResponse.builder()
                    .walls(List.of(WallCalculationSummary.builder()
                            .wallType(WallTypeEnum.MAIN)
                            .cabinets(List.of(cabinetSummary))
                            .countertop(countertop)
                            .wallTotalCost(new BigDecimal("1110.00"))
                            .build()))
                    .cornerCountertops(List.of(CornerCountertopResponse.builder()
                            .jointCost(new BigDecimal("150.00"))
                            .totalCost(new BigDecimal("150.00"))
                            .build()))
                    .totalWasteCost(new BigDecimal("40.00"))
                    .globalCuttingJobs(Set.of(CuttingDto.builder()
                            .category("CUTTING")
                            .type("CUTTING")
                            .quantity(5.0)
                            .totalPrice(new BigDecimal("25.00"))
                            .build()))
                    .totalProjectCost(new BigDecimal("1325.00"))
                    .build();
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            when(calculationService.calculateMultiWall(any())).thenReturn(calculation);
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            managementService.createProject(request, USER_ID);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity saved = projectCaptor.getValue();
            // szafka 400/200/150 + blat 300/20/40 + łączenie 0/0/150 + odpad 40 + rozkrój 25
            assertThat(saved.getTotalBoardsCost()).isEqualByComparingTo("740.00");
            assertThat(saved.getTotalComponentsCost()).isEqualByComparingTo("220.00");
            assertThat(saved.getTotalJobsCost()).isEqualByComparingTo("365.00");
            assertThat(saved.getTotalCost()).isEqualByComparingTo("1325.00");
            assertThat(saved.getExtraCostItems())
                    .extracting(ProjectExtraCostItem::kind, ProjectExtraCostItem::wallType)
                    .containsExactly(
                            tuple(ExtraCostKind.COUNTERTOP, WallTypeEnum.MAIN),
                            tuple(ExtraCostKind.CORNER_COUNTERTOP_JOINT, null));
            assertThat(saved.getWalls().iterator().next().getWallCost()).isEqualByComparingTo("1110.00");
        }

        @Test
        @DisplayName("Should persist project grain directions and use them for cabinet calculation")
        void shouldPersistProjectGrainDirections() throws Exception {
            GrainDirections projectGrain = new GrainDirections(
                    FrontGrainDirectionEnum.ALONG_WIDTH, null, PanelGrainDirectionEnum.ANY);
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Grain directions")
                    .grainDirections(projectGrain)
                    .walls(List.of(ProjectWallRequest.builder()
                            .wallType(WallTypeEnum.MAIN)
                            .widthMm(3000)
                            .heightMm(2600)
                            .cabinets(List.of(createCabinetRequest("cabinet-1", 0)))
                            .build()))
                    .build();
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            KitchenProjectDetailResponse response = managementService.createProject(request, USER_ID);

            ArgumentCaptor<MultiWallCalculateRequest> calculationCaptor =
                    ArgumentCaptor.forClass(MultiWallCalculateRequest.class);
            verify(calculationService).calculateMultiWall(calculationCaptor.capture());
            assertThat(calculationCaptor.getValue().getGrainDirections()).isEqualTo(projectGrain);
            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity saved = projectCaptor.getValue();
            assertThat(saved.getFrontGrainDirection()).isEqualTo(FrontGrainDirectionEnum.ALONG_WIDTH);
            assertThat(saved.getSideGrainDirection()).isNull();
            assertThat(saved.getPanelGrainDirection()).isEqualTo(PanelGrainDirectionEnum.ANY);
            assertThat(response.getGrainDirections()).isEqualTo(projectGrain);
        }

        @Test
        @DisplayName("Should return empty grain override for legacy project without columns")
        void shouldReturnEmptyGrainOverrideForLegacyProject() {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getGrainDirections()).isEqualTo(new GrainDirections(null, null, null));
        }

        @Test
        @DisplayName("Should use stable defaults for legacy type-specific settings")
        void shouldUseDefaultsForLegacyTypeSpecificSettings() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            var placements = project.getWalls().iterator().next().getCabinetPlacements().iterator();
            KitchenCabinetPlacementEntity drawersPlacement = placements.next();
            KitchenCabinetPlacementEntity drainerPlacement = placements.next();

            drawersPlacement.setCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
            ProjectCabinetRequest drawersConfig = createCabinetRequest("legacy-drawers", 0);
            drawersConfig.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
            drawersConfig.setDrawerRequest(DrawerRequest.builder().drawerQuantity(3).build());
            ObjectNode drawersJson = objectMapper.valueToTree(drawersConfig);
            drawersJson.remove("drawerLayoutType");
            drawersPlacement.setConfigurationJson(objectMapper.writeValueAsString(drawersJson));

            drainerPlacement.setCabinetType(KitchenCabinetTypeEnum.UPPER_DRAINER);
            ProjectCabinetRequest drainerConfig = createCabinetRequest("legacy-drainer", 600);
            drainerConfig.setKitchenCabinetType(KitchenCabinetTypeEnum.UPPER_DRAINER);
            ObjectNode drainerJson = objectMapper.valueToTree(drainerConfig);
            drainerJson.remove("drainerFrontType");
            drainerPlacement.setConfigurationJson(objectMapper.writeValueAsString(drainerJson));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            CabinetPlacementResponse loadedDrawers = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "legacy-drawers".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            CabinetPlacementResponse loadedDrainer = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "legacy-drainer".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            assertThat(loadedDrawers.getDrawerLayoutType()).isEqualTo(DrawerLayoutTypeEnum.EQUAL);
            assertThat(loadedDrawers.getDrawerCustomHeightsMm()).isNull();
            assertThat(loadedDrainer.getDrainerFrontType()).isEqualTo(DrainerFrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should infer CUSTOM layout for legacy drawers saved with front heights")
        void shouldInferCustomLayoutForLegacyDrawersWithFrontHeights() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenCabinetPlacementEntity drawersPlacement =
                    project.getWalls().iterator().next().getCabinetPlacements().iterator().next();
            drawersPlacement.setCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
            ProjectCabinetRequest drawersConfig = createCabinetRequest("legacy-custom-drawers", 0);
            drawersConfig.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
            drawersConfig.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(2)
                    .drawerFrontDetails(List.of(
                            DrawerFrontDetail.builder().height(300).build(),
                            DrawerFrontDetail.builder().height(410).build()))
                    .build());
            ObjectNode drawersJson = objectMapper.valueToTree(drawersConfig);
            drawersJson.remove("drawerLayoutType");
            drawersPlacement.setConfigurationJson(objectMapper.writeValueAsString(drawersJson));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            CabinetPlacementResponse loadedDrawers = response.getWalls().get(0).getCabinets().stream()
                    .filter(cabinet -> "legacy-custom-drawers".equals(cabinet.getCabinetId()))
                    .findFirst()
                    .orElseThrow();
            assertThat(loadedDrawers.getDrawerLayoutType()).isEqualTo(DrawerLayoutTypeEnum.CUSTOM);
            assertThat(loadedDrawers.getDrawerCustomHeightsMm()).containsExactly(300, 410);
        }

        @Test
        @DisplayName("Should expose legacy upper one-door lift-up as dedicated upper lift-up type")
        void shouldExposeLegacyUpperOneDoorLiftUpAsDedicatedType() throws Exception {
            KitchenProjectEntity project = createProjectEntity(PROJECT_ID, "Lift-up legacy project");

            KitchenWallEntity wall = KitchenWallEntity.builder()
                    .id(1L)
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2400)
                    .wallCost(BigDecimal.ZERO)
                    .cabinetPlacements(new HashSet<>())
                    .build();

            ProjectCabinetRequest legacyConfig = ProjectCabinetRequest.builder()
                    .cabinetId("upper-lift-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(400)
                    .width(600)
                    .depth(340)
                    .positionX(0)
                    .positionY(1200)
                    .shelfQuantity(1)
                    .materialRequest(MaterialRequest.builder().build())
                    .liftUp(true)
                    .frontExtended(false)
                    .build();

            KitchenCabinetPlacementEntity cabinet = KitchenCabinetPlacementEntity.builder()
                    .id(1L)
                    .positionX(0)
                    .positionY(1200)
                    .cabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .widthMm(600)
                    .heightMm(400)
                    .depthMm(340)
                    .boxMaterialCode("CHIPBOARD")
                    .boxThicknessMm(18)
                    .boxColorCode("WHITE")
                    .frontMaterialCode("MDF")
                    .frontThicknessMm(18)
                    .frontColorCode("WHITE")
                    .configurationJson(objectMapper.writeValueAsString(legacyConfig))
                    .boardsCost(BigDecimal.valueOf(100))
                    .componentsCost(BigDecimal.valueOf(80))
                    .jobsCost(BigDecimal.valueOf(20))
                    .totalCost(BigDecimal.valueOf(200))
                    .displayOrder(0)
                    .build();

            wall.addCabinetPlacement(cabinet);
            project.addWall(wall);

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getWalls()).hasSize(1);
            assertThat(response.getWalls().get(0).getCabinets()).hasSize(1);
            assertThat(response.getWalls().get(0).getCabinets().get(0).getCabinetType())
                    .isEqualTo(KitchenCabinetTypeEnum.UPPER_LIFT_UP);
            assertThat(response.getWalls().get(0).getCabinets().get(0).getLiftUp()).isTrue();
        }

        @Test
        @DisplayName("Should round-trip lift mechanism type and third-mechanism opt-in on load")
        void shouldRoundTripLiftMechanismTypeAndThirdMechanismOptInOnLoad() throws Exception {
            KitchenProjectEntity project = createProjectEntity(PROJECT_ID, "Aventos HK-S project");

            KitchenWallEntity wall = KitchenWallEntity.builder()
                    .id(1L)
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2400)
                    .wallCost(BigDecimal.ZERO)
                    .cabinetPlacements(new HashSet<>())
                    .build();

            ProjectCabinetRequest liftConfig = ProjectCabinetRequest.builder()
                    .cabinetId("upper-lift-hks")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                    .openingType(OpeningModelEnum.NONE)
                    .height(500)
                    .width(900)
                    .depth(340)
                    .positionX(0)
                    .positionY(1200)
                    .shelfQuantity(1)
                    .materialRequest(MaterialRequest.builder().build())
                    .liftUp(true)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                    .allowThirdLiftMechanism(true)
                    .frontExtended(false)
                    .build();

            KitchenCabinetPlacementEntity cabinet = KitchenCabinetPlacementEntity.builder()
                    .id(1L)
                    .positionX(0)
                    .positionY(1200)
                    .cabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                    .widthMm(900)
                    .heightMm(500)
                    .depthMm(340)
                    .boxMaterialCode("CHIPBOARD")
                    .boxThicknessMm(18)
                    .boxColorCode("WHITE")
                    .frontMaterialCode("MDF")
                    .frontThicknessMm(18)
                    .frontColorCode("WHITE")
                    .configurationJson(objectMapper.writeValueAsString(liftConfig))
                    .boardsCost(BigDecimal.valueOf(100))
                    .componentsCost(BigDecimal.valueOf(80))
                    .jobsCost(BigDecimal.valueOf(20))
                    .totalCost(BigDecimal.valueOf(200))
                    .displayOrder(0)
                    .build();

            wall.addCabinetPlacement(cabinet);
            project.addWall(wall);

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            var loaded = response.getWalls().get(0).getCabinets().get(0);
            assertThat(loaded.getCabinetType()).isEqualTo(KitchenCabinetTypeEnum.UPPER_LIFT_UP);
            assertThat(loaded.getLiftUp()).isTrue();
            assertThat(loaded.getLiftMechanismType()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HK_S);
            assertThat(loaded.getAllowThirdLiftMechanism()).isTrue();
        }

        @Test
        @DisplayName("Should round-trip asymmetric HF upper front height on load")
        void shouldRoundTripHfUpperFrontHeightOnLoad() throws Exception {
            KitchenProjectEntity project = createProjectEntity(PROJECT_ID, "Aventos HF top asym project");

            KitchenWallEntity wall = KitchenWallEntity.builder()
                    .id(1L)
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2400)
                    .wallCost(BigDecimal.ZERO)
                    .cabinetPlacements(new HashSet<>())
                    .build();

            ProjectCabinetRequest hfConfig = ProjectCabinetRequest.builder()
                    .cabinetId("upper-lift-hf-asym")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                    .openingType(OpeningModelEnum.NONE)
                    .height(700)
                    .width(600)
                    .depth(340)
                    .positionX(0)
                    .positionY(1200)
                    .shelfQuantity(1)
                    .materialRequest(MaterialRequest.builder().build())
                    .liftUp(true)
                    .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HF_TOP)
                    .hfUpperFrontHeightMm(550)
                    .frontExtended(false)
                    .build();

            KitchenCabinetPlacementEntity cabinet = KitchenCabinetPlacementEntity.builder()
                    .id(1L)
                    .positionX(0)
                    .positionY(1200)
                    .cabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                    .widthMm(600)
                    .heightMm(700)
                    .depthMm(340)
                    .boxMaterialCode("CHIPBOARD")
                    .boxThicknessMm(18)
                    .boxColorCode("WHITE")
                    .frontMaterialCode("MDF")
                    .frontThicknessMm(18)
                    .frontColorCode("WHITE")
                    .configurationJson(objectMapper.writeValueAsString(hfConfig))
                    .boardsCost(BigDecimal.valueOf(100))
                    .componentsCost(BigDecimal.valueOf(80))
                    .jobsCost(BigDecimal.valueOf(20))
                    .totalCost(BigDecimal.valueOf(200))
                    .displayOrder(0)
                    .build();

            wall.addCabinetPlacement(cabinet);
            project.addWall(wall);

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            var loaded = response.getWalls().get(0).getCabinets().get(0);
            assertThat(loaded.getCabinetType()).isEqualTo(KitchenCabinetTypeEnum.UPPER_LIFT_UP);
            assertThat(loaded.getLiftMechanismType()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HF_TOP);
            assertThat(loaded.getHfUpperFrontHeightMm()).isEqualTo(550);
        }

        @Test
        @DisplayName("Should preserve blind-panel split when persisted FS1 equals 0")
        void shouldPreserveBlindPanelSplitWhenFs1IsZero() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenCabinetPlacementEntity cornerCabinet = project.getWalls().iterator().next()
                    .getCabinetPlacements().iterator().next();
            cornerCabinet.setCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET);
            cornerCabinet.setWidthMm(1000);
            cornerCabinet.setHeightMm(720);
            cornerCabinet.setDepthMm(510);
            cornerCabinet.setConfigurationJson(objectMapper.writeValueAsString(ProjectCabinetRequest.builder()
                    .cabinetId("corner-zero-fs1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .openingType(OpeningModelEnum.CLICK)
                    .height(720)
                    .width(1000)
                    .depth(510)
                    .positionX(0)
                    .positionY(0)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(1000)
                            .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                            .frontUchylnyWidthMm(500)
                            .cornerHandleType(CornerHandleTypeEnum.PUSH_TO_OPEN)
                            .blindPanelVisibleWidthMm(0)
                            .upperCabinet(false)
                            .build())
                    .build()));

            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getWalls().get(0).getCabinets().get(0).getBlindPanelVisibleWidthMm()).isZero();
            assertThat(response.getWalls().get(0).getCabinets().get(0).getBlindPanelSplitEnabled()).isTrue();
        }

        @Test
        @DisplayName("Should read user settings once when mapping project details")
        void shouldReadUserSettingsOnceWhenMappingProjectDetails() {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            managementService.getProjectById(PROJECT_ID, USER_ID);

            verify(userSettingsService, times(1)).getSettings();
        }

        @Test
        @DisplayName("Should throw exception when project not found by ID")
        void shouldThrowExceptionWhenProjectNotFound() {
            // given
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(999L, USER_ID))
                    .thenReturn(Optional.empty());

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.getProjectById(999L, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=999, ownerId=1");
        }
    }

    @Nested
    @DisplayName("Per-wall plinth/countertop config persistence")
    class WallAddonConfigPersistenceTests {

        @Test
        @DisplayName("Should serialize per-wall plinth config when creating a project")
        void shouldSerializePlinthConfigOnCreate() throws Exception {
            ProjectWallRequest wall = ProjectWallRequest.builder()
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2400)
                    .cabinets(List.of(createCabinetRequest("cab1", 0)))
                    .plinth(PlinthRequest.builder()
                            .enabled(false)
                            .heightMm(150)
                            .materialType(PlinthMaterialType.PVC)
                            .setbackMm(40)
                            .colorCode("RAL9016")
                            .build())
                    .build();
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Plinth Kitchen")
                    .walls(List.of(wall))
                    .build();

            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            managementService.createProject(request, USER_ID);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenWallEntity savedWall = projectCaptor.getValue().getWalls().iterator().next();
            assertThat(savedWall.getPlinthConfigJson()).isNotNull();
            PlinthRequest persisted = objectMapper.readValue(savedWall.getPlinthConfigJson(), PlinthRequest.class);
            assertThat(persisted.isEnabled()).isFalse();
            assertThat(persisted.getHeightMm()).isEqualTo(150);
        }

        @Test
        @DisplayName("Should serialize per-wall countertop config when creating a project")
        void shouldSerializeCountertopConfigOnCreate() throws Exception {
            ProjectWallRequest wall = ProjectWallRequest.builder()
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2400)
                    .cabinets(List.of(createCabinetRequest("cab1", 0)))
                    .countertop(CountertopRequest.builder()
                            .enabled(false)
                            .materialType(CountertopMaterialType.LAMINATE)
                            .thicknessMm(28)
                            .manualDepthMm(650)
                            .build())
                    .build();
            CreateKitchenProjectRequest request = CreateKitchenProjectRequest.builder()
                    .name("Countertop Kitchen")
                    .walls(List.of(wall))
                    .build();

            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setId(PROJECT_ID);
                project.setCreatedAt(LocalDateTime.now());
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            managementService.createProject(request, USER_ID);

            verify(projectRepository).save(projectCaptor.capture());
            KitchenWallEntity savedWall = projectCaptor.getValue().getWalls().iterator().next();
            assertThat(savedWall.getCountertopConfigJson()).isNotNull();
            CountertopRequest persisted = objectMapper.readValue(savedWall.getCountertopConfigJson(),
                    CountertopRequest.class);
            assertThat(persisted.isEnabled()).isFalse();
            assertThat(persisted.getManualDepthMm()).isEqualTo(650);
        }

        @Test
        @DisplayName("Should restore disabled plinth with real feet height/model when loading a project")
        void shouldDeserializePlinthConfigOnLoad() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenWallEntity wall = project.getWalls().iterator().next();
            wall.setPlinthConfigJson(objectMapper.writeValueAsString(PlinthRequest.builder()
                    .enabled(false)
                    .heightMm(135)
                    .materialType(PlinthMaterialType.MDF_LAMINATED)
                    .setbackMm(50)
                    .colorCode("RAL9005")
                    .build()));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            PlinthResponse plinth = response.getWalls().get(0).getPlinth();
            assertThat(plinth).isNotNull();
            assertThat(plinth.isEnabled()).isFalse();
            assertThat(plinth.getPlinthHeightMm()).isEqualTo(135);
            assertThat(plinth.getFeetHeightMm()).isEqualTo(135);
            assertThat(plinth.getFeetType()).isEqualTo(FeetType.pickForHeight(135));
            assertThat(plinth.getMaterialType()).isEqualTo(PlinthMaterialType.MDF_LAMINATED);
            assertThat(plinth.getSetbackMm()).isEqualTo(50);
            assertThat(plinth.getColorCode()).isEqualTo("RAL9005");
        }

        @Test
        @DisplayName("Should restore countertop config (depth from manualDepth) when loading a project")
        void shouldDeserializeCountertopConfigOnLoad() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenWallEntity wall = project.getWalls().iterator().next();
            wall.setCountertopConfigJson(objectMapper.writeValueAsString(CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(28)
                    .manualLengthMm(2100)
                    .manualDepthMm(650)
                    .frontOverhangMm(20)
                    .backOverhangMm(15)
                    .leftOverhangMm(12)
                    .rightOverhangMm(18)
                    .jointType(CountertopJointType.MITER_JOINT)
                    .frontEdgeType(CountertopEdgeType.POSTFORMED)
                    .leftEdgeType(CountertopEdgeType.ABS_EDGE)
                    .rightEdgeType(CountertopEdgeType.WOOD_EDGE)
                    .backEdgeType(CountertopEdgeType.NONE)
                    .build()));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            CountertopResponse countertop = response.getWalls().get(0).getCountertop();
            assertThat(countertop).isNotNull();
            assertThat(countertop.isEnabled()).isTrue();
            assertThat(countertop.getThicknessMm()).isEqualTo(28);
            assertThat(countertop.getManualLengthMm()).isEqualTo(2100);
            assertThat(countertop.getDepthMm()).isEqualTo(650);
            assertThat(countertop.getFrontOverhangMm()).isEqualTo(20);
            assertThat(countertop.getBackOverhangMm()).isEqualTo(15);
            assertThat(countertop.getLeftOverhangMm()).isEqualTo(12);
            assertThat(countertop.getRightOverhangMm()).isEqualTo(18);
            assertThat(countertop.getJointType()).isEqualTo(CountertopJointType.MITER_JOINT);
            assertThat(countertop.getFrontEdgeType()).isEqualTo(CountertopEdgeType.POSTFORMED);
            assertThat(countertop.getLeftEdgeType()).isEqualTo(CountertopEdgeType.ABS_EDGE);
            assertThat(countertop.getRightEdgeType()).isEqualTo(CountertopEdgeType.WOOD_EDGE);
            assertThat(countertop.getBackEdgeType()).isEqualTo(CountertopEdgeType.NONE);
        }

        @Test
        @DisplayName("Should fall back countertop depth to 600 when manualDepth is null")
        void shouldDefaultCountertopDepthWhenManualDepthNull() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenWallEntity wall = project.getWalls().iterator().next();
            wall.setCountertopConfigJson(objectMapper.writeValueAsString(CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .build()));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getWalls().get(0).getCountertop().getDepthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Połączenie blatów w narożniku przechodzi przez zapis i odczyt projektu")
        void shouldRoundTripCornerJointConfig() throws Exception {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenWallEntity wall = project.getWalls().iterator().next();
            wall.setCountertopConfigJson(objectMapper.writeValueAsString(CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .cornerJoint(CornerJointRequest.builder()
                            .type(CornerJointType.MITER_45)
                            .passThrough(CornerPassThrough.NEIGHBOR)
                            .build())
                    .build()));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            CountertopResponse countertop = response.getWalls().get(0).getCountertop();
            assertThat(countertop.getCornerJoint()).isNotNull();
            assertThat(countertop.getCornerJoint().getType()).isEqualTo(CornerJointType.MITER_45);
            assertThat(countertop.getCornerJoint().getPassThrough()).isEqualTo(CornerPassThrough.NEIGHBOR);
        }

        @Test
        @DisplayName("Stary zapis blatu bez połączenia narożnego odczytuje się bez ustawienia (domyślne)")
        void shouldReadLegacyCountertopConfigWithoutCornerJoint() {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            KitchenWallEntity wall = project.getWalls().iterator().next();
            wall.setCountertopConfigJson("{\"enabled\":true,\"materialType\":\"LAMINATE\",\"thicknessMm\":38,"
                    + "\"jointType\":\"MITER_JOINT\"}");
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            CountertopResponse countertop = response.getWalls().get(0).getCountertop();
            assertThat(countertop).isNotNull();
            assertThat(countertop.getThicknessMm()).isEqualTo(38);
            assertThat(countertop.getCornerJoint()).isNull();
        }

        @Test
        @DisplayName("Should leave plinth/countertop null when wall has no persisted config")
        void shouldReturnNullWhenNoConfigPersisted() {
            KitchenProjectEntity project = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(project));

            KitchenProjectDetailResponse response = managementService.getProjectById(PROJECT_ID, USER_ID);

            assertThat(response.getWalls().get(0).getPlinth()).isNull();
            assertThat(response.getWalls().get(0).getCountertop()).isNull();
        }
    }

    @Nested
    @DisplayName("Update Project Tests")
    class UpdateProjectTests {

        @Test
        @DisplayName("Should update project successfully")
        void shouldUpdateProjectSuccessfully() {
            // given
            KitchenProjectEntity existingProject = createProjectEntityWithWallsAndCabinets();
            existingProject.setOwner(testUser);

            UpdateKitchenProjectRequest updateRequest = UpdateKitchenProjectRequest.builder()
                    .name("Updated Kitchen")
                    .description("Updated description")
                    .status(ProjectStatusEnum.OFFER_SENT)
                    .walls(List.of(createWallRequest(WallTypeEnum.MAIN, 3000)))
                    .build();

            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(existingProject));
            doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
            when(calculationService.calculateMultiWall(any())).thenAnswer(invocation -> calculatedProject(invocation.getArgument(0)));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity project = invocation.getArgument(0);
                project.setUpdatedAt(LocalDateTime.now());
                return project;
            });

            // when
            KitchenProjectDetailResponse response = managementService.updateProject(PROJECT_ID, updateRequest, USER_ID);

            // then
            assertThat(response.getName()).isEqualTo("Updated Kitchen");
            assertThat(response.getStatus()).isEqualTo(ProjectStatusEnum.OFFER_SENT);
            assertThat(response.getVersion()).isEqualTo(2); // Incremented version

            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity savedProject = projectCaptor.getValue();
            assertThat(savedProject.getVersion()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should throw exception when project not found for update")
        void shouldThrowExceptionWhenProjectNotFoundForUpdate() {
            // given
            UpdateKitchenProjectRequest updateRequest = UpdateKitchenProjectRequest.builder()
                    .name("Updated Kitchen")
                    .walls(List.of(createWallRequest(WallTypeEnum.MAIN, 3000)))
                    .build();

            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(999L, USER_ID))
                    .thenReturn(Optional.empty());

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.updateProject(999L, updateRequest, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=999, ownerId=1");
        }
    }

    @Nested
    @DisplayName("Delete Project Tests")
    class DeleteProjectTests {

        @Test
        @DisplayName("Should soft delete project successfully")
        void shouldSoftDeleteProjectSuccessfully() {
            // given
            KitchenProjectEntity existingProject = createProjectEntity(PROJECT_ID, "Test Kitchen");
            existingProject.setOwner(testUser);

            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(existingProject));
            when(projectRepository.save(any())).thenReturn(existingProject);

            // when
            managementService.deleteProject(PROJECT_ID, USER_ID);

            // then
            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity deletedProject = projectCaptor.getValue();
            assertThat(deletedProject.getIsActive()).isFalse();
            assertThat(deletedProject.getStatus()).isEqualTo(ProjectStatusEnum.CANCELLED);
        }

        @Test
        @DisplayName("Should throw exception when project not found for deletion")
        void shouldThrowExceptionWhenProjectNotFoundForDelete() {
            // given
            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(999L, USER_ID))
                    .thenReturn(Optional.empty());

            // when/then
            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.deleteProject(999L, USER_ID));
            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=999, ownerId=1");
        }
    }

    @Nested
    @DisplayName("Change Status Tests")
    class ChangeStatusTests {

        @Test
        @DisplayName("Should change status for owned project")
        void shouldChangeStatusForOwnedProject() {
            KitchenProjectEntity existingProject = createProjectEntityWithWallsAndCabinets();

            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(existingProject));
            when(projectRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            KitchenProjectDetailResponse response = managementService.changeProjectStatus(
                    PROJECT_ID, ProjectStatusEnum.OFFER_SENT, USER_ID);

            assertThat(response.getStatus()).isEqualTo(ProjectStatusEnum.OFFER_SENT);
        }

        @Test
        @DisplayName("Should throw exception when project not found for status change")
        void shouldThrowExceptionWhenProjectNotFoundForStatusChange() {
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(999L, USER_ID))
                    .thenReturn(Optional.empty());

            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.changeProjectStatus(999L, ProjectStatusEnum.OFFER_SENT, USER_ID));

            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=999, ownerId=1");
        }
    }

    @Nested
    @DisplayName("Clone Project Tests")
    class CloneProjectTests {

        @Test
        @DisplayName("Should clone project with all data copied and status reset to DRAFT")
        void shouldCloneProjectWithAllDataAndResetStatus() {
            // given
            KitchenProjectEntity source = createProjectEntityWithWallsAndCabinets();
            source.setClientName("Jan Kowalski");
            source.setClientEmail("jan@example.com");
            source.setDiscountPct(BigDecimal.TEN);
            source.setOfferNotes("Uwagi do oferty");
            source.setManualPriceOverride(BigDecimal.valueOf(5000));
            source.setStatus(ProjectStatusEnum.OFFER_SENT);

            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(200L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            KitchenProjectDetailResponse response = managementService.cloneProject(
                    PROJECT_ID, USER_ID, new CloneProjectRequest("Wariant B"));

            // then
            assertThat(response.getName()).isEqualTo("Wariant B");
            assertThat(response.getStatus()).isEqualTo(ProjectStatusEnum.DRAFT);
            assertThat(response.getClientName()).isEqualTo("Jan Kowalski");
            assertThat(response.getClientEmail()).isEqualTo("jan@example.com");

            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity saved = projectCaptor.getValue();
            assertThat(saved.getStatus()).isEqualTo(ProjectStatusEnum.DRAFT);
            assertThat(saved.getVersion()).isEqualTo(1);
            assertThat(saved.getDiscountPct()).isEqualTo(BigDecimal.TEN);
            assertThat(saved.getOfferNotes()).isEqualTo("Uwagi do oferty");
            // manualPriceOverride nie jest kopiowany
            assertThat(saved.getManualPriceOverride()).isNull();
            // workflow timestamps nie są kopiowane
            assertThat(saved.getOfferSentAt()).isNull();
            assertThat(saved.getAcceptedAt()).isNull();
        }

        @Test
        @DisplayName("Should use prefix 'Kopia — ' when request name is null")
        void shouldUsePrefixedNameWhenRequestIsNull() {
            // given
            KitchenProjectEntity source = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(201L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            KitchenProjectDetailResponse response = managementService.cloneProject(PROJECT_ID, USER_ID, null);

            // then
            assertThat(response.getName()).isEqualTo("Kopia — Test Kitchen");
        }

        @Test
        @DisplayName("Should use prefix 'Kopia — ' when request name is blank")
        void shouldUsePrefixedNameWhenRequestNameIsBlank() {
            // given
            KitchenProjectEntity source = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(202L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            KitchenProjectDetailResponse response = managementService.cloneProject(
                    PROJECT_ID, USER_ID, new CloneProjectRequest("  "));

            // then
            assertThat(response.getName()).isEqualTo("Kopia — Test Kitchen");
        }

        @Test
        @DisplayName("Should copy walls and cabinets to the cloned project")
        void shouldCopyWallsAndCabinets() {
            // given
            KitchenProjectEntity source = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(203L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            KitchenProjectDetailResponse response = managementService.cloneProject(PROJECT_ID, USER_ID, null);

            // then — 1 ściana z 2 szafkami skopiowana
            verify(projectRepository).save(projectCaptor.capture());
            KitchenProjectEntity saved = projectCaptor.getValue();
            assertThat(saved.getWalls()).hasSize(1);
            KitchenWallEntity clonedWall = saved.getWalls().iterator().next();
            assertThat(clonedWall.getId()).isNull();       // nowe ID — nie skopiowane ze źródła
            assertThat(clonedWall.getWidthMm()).isEqualTo(3000);
            assertThat(clonedWall.getCabinetPlacements()).hasSize(2);
            // każda szafka ma nowe ID (null przed persist)
            clonedWall.getCabinetPlacements().forEach(cab -> assertThat(cab.getId()).isNull());
        }

        @Test
        @DisplayName("Should copy costs directly without recalculation")
        void shouldCopyCostsDirectlyWithoutRecalculation() {
            // given
            KitchenProjectEntity source = createProjectEntityWithWallsAndCabinets();
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(204L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            managementService.cloneProject(PROJECT_ID, USER_ID, null);

            // then — klon nie liczy projektu ponownie (koszty i pozycje dodatkowe kopiowane)
            verify(calculationService, never()).calculateMultiWall(any());
        }

        @Test
        @DisplayName("Should truncate generated name when source name is at max length (255)")
        void shouldTruncateGeneratedNameWhenSourceNameIsMaxLength() {
            // given — nazwa źródłowa 255 znaków → "Kopia — " + 255 = 263 > 255
            String longName = "A".repeat(255);
            KitchenProjectEntity source = createProjectEntity(PROJECT_ID, longName);
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.of(source));
            when(projectRepository.save(any())).thenAnswer(invocation -> {
                KitchenProjectEntity p = invocation.getArgument(0);
                p.setId(205L);
                p.setCreatedAt(LocalDateTime.now());
                p.setUpdatedAt(LocalDateTime.now());
                return p;
            });

            // when
            KitchenProjectDetailResponse response = managementService.cloneProject(PROJECT_ID, USER_ID, null);

            // then
            assertThat(response.getName()).hasSize(255);
            assertThat(response.getName()).startsWith("Kopia — ");
        }

        @Test
        @DisplayName("Should throw exception when source project not found")
        void shouldThrowWhenSourceProjectNotFound() {
            // given
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(999L, USER_ID))
                    .thenReturn(Optional.empty());

            // when/then
            KitchenLayoutException ex = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.cloneProject(999L, USER_ID, null));

            assertThat(ex.getCode()).isEqualTo("ex.project.not.found");
            verify(projectRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Ownership fallback tests")
    class OwnershipFallbackTests {

        @Test
        @DisplayName("Should return not found when owned update lookup fails")
        void shouldReturnNotFoundWhenOwnedUpdateLookupFails() {
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.empty());

            UpdateKitchenProjectRequest updateRequest = UpdateKitchenProjectRequest.builder()
                    .name("Updated Kitchen")
                    .walls(List.of(createWallRequest(WallTypeEnum.MAIN, 3000)))
                    .build();

            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.updateProject(PROJECT_ID, updateRequest, USER_ID));

            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=100, ownerId=1");
        }

        @Test
        @DisplayName("Should return not found when owned delete lookup fails")
        void shouldReturnNotFoundWhenOwnedDeleteLookupFails() {
            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.empty());

            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.deleteProject(PROJECT_ID, USER_ID));

            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=100, ownerId=1");
        }

        @Test
        @DisplayName("Should return not found when owned status lookup fails")
        void shouldReturnNotFoundWhenOwnedStatusLookupFails() {
            when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                    .thenReturn(Optional.empty());

            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> managementService.changeProjectStatus(PROJECT_ID, ProjectStatusEnum.OFFER_SENT, USER_ID));

            assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
            assertThat(exception.getLogMessage()).isEqualTo(
                    "Project not found or access denied: projectId=100, ownerId=1");
        }
    }
}
