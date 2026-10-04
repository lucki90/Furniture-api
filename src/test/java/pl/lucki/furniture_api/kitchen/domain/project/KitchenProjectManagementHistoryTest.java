package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFootprintFactory;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerIssueDetector;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerOwnershipResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopologyResolver;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/**
 * Zdarzenia historii przy utworzeniu, zapisie, zmianie statusu i klonowaniu projektu (H1–H3, H7 planu Fazy 19).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProjectManagementService — historia projektu")
class KitchenProjectManagementHistoryTest {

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

    private KitchenProjectManagementService service;
    private AppUserEntity owner;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        service = new KitchenProjectManagementService(projectRepository, userRepository, calculationService,
                placementValidator, objectMapper,
                new ProjectResponseMapper(objectMapper, enclosureCalculationService, userSettingsService),
                historyService, userSettingsService,
                new CrossWallPlacementValidator(new WallTopologyResolver(),
                        new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver())));
        owner = new AppUserEntity();
        owner.setId(USER_ID);
        lenient().when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultFillerWidthMm(50)
                .build());
        lenient().when(calculationService.calculateMultiWall(any())).thenReturn(MultiWallCalculateResponse.builder()
                .walls(List.of(WallCalculationSummary.builder().cabinets(List.of())
                        .wallTotalCost(BigDecimal.ZERO).build()))
                .totalProjectCost(BigDecimal.ZERO)
                .build());
        lenient().when(projectRepository.save(any())).thenAnswer(invocation -> {
            KitchenProjectEntity project = invocation.getArgument(0);
            if (project.getId() == null) {
                project.setId(PROJECT_ID + 1);
            }
            project.setCreatedAt(LocalDateTime.now());
            return project;
        });
    }

    private static List<ProjectWallRequest> oneEmptyWall() {
        return List.of(ProjectWallRequest.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3000)
                .heightMm(2600)
                .cabinets(List.of())
                .build());
    }

    private KitchenProjectEntity existingProject(int version, String name) {
        return KitchenProjectEntity.builder()
                .id(PROJECT_ID)
                .name(name)
                .owner(owner)
                .version(version)
                .status(ProjectStatusEnum.DRAFT)
                .walls(new LinkedHashSet<>())
                .build();
    }

    @Test
    @DisplayName("H1: utworzenie projektu zapisuje wersję 1 w historii")
    void createRecordsHistory() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(owner));

        service.createProject(CreateKitchenProjectRequest.builder().name("Nowa").walls(oneEmptyWall()).build(),
                USER_ID);

        ArgumentCaptor<KitchenProjectEntity> saved = ArgumentCaptor.forClass(KitchenProjectEntity.class);
        verify(historyService).recordCreated(saved.capture(), eq(USER_ID));
        assertThat(saved.getValue().getVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("H2: zapis przekazuje stan sprzed zapisu i poprzedni numer wersji")
    void updateRecordsPreviousState() {
        KitchenProjectEntity project = existingProject(3, "Stara nazwa");
        when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                .thenReturn(Optional.of(project));

        service.updateProject(PROJECT_ID, UpdateKitchenProjectRequest.builder()
                .name("Nowa nazwa").walls(oneEmptyWall()).build(), USER_ID);

        ArgumentCaptor<ProjectSnapshot> before = ArgumentCaptor.forClass(ProjectSnapshot.class);
        verify(historyService).recordSaved(eq(project), before.capture(), eq(3), eq(USER_ID), isNull());
        assertThat(before.getValue().name()).isEqualTo("Stara nazwa");
        assertThat(project.getVersion()).isEqualTo(4);
    }

    @Test
    @DisplayName("H3: zmiana statusu zapisuje status poprzedni i nowy")
    void statusChangeRecorded() {
        KitchenProjectEntity project = existingProject(2, "Kuchnia");
        when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                .thenReturn(Optional.of(project));

        service.changeProjectStatus(PROJECT_ID, ProjectStatusEnum.OFFER_SENT, USER_ID);

        verify(historyService).recordStatusChanged(project, ProjectStatusEnum.DRAFT, ProjectStatusEnum.OFFER_SENT,
                USER_ID);
    }

    @Test
    @DisplayName("H7: klon zapisuje źródło i jego wersję")
    void cloneRecordsSource() {
        KitchenProjectEntity source = existingProject(5, "Źródło");
        when(projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(PROJECT_ID, USER_ID))
                .thenReturn(Optional.of(source));

        service.cloneProject(PROJECT_ID, USER_ID, null);

        verify(historyService).recordCloned(any(KitchenProjectEntity.class), eq(USER_ID), eq(PROJECT_ID), eq(5));
    }
}
