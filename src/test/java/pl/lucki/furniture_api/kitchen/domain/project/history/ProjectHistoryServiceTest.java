package pl.lucki.furniture_api.kitchen.domain.project.history;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.assertj.core.groups.Tuple.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.BASE_ONE_DOOR;
import static pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum.BASE_WITH_DRAWERS;
import static pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryFixtures.PROJECT_ID;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEventEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectSnapshotEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectEventRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectSnapshotRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.response.ProjectEventResponse;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectResponseMapper;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Historia projektu (przypadki H1–H5, H9 planu Fazy 19): wersje i zdarzenia zapisywane przy zmianach projektu.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectHistoryService")
class ProjectHistoryServiceTest {

    private static final long USER_ID = 1L;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private KitchenProjectEventRepository eventRepository;
    @Mock
    private KitchenProjectSnapshotRepository snapshotRepository;
    @Mock
    private KitchenProjectRepository projectRepository;
    @Mock
    private AppUserRepository userRepository;
    @Mock
    private ProjectResponseMapper responseMapper;

    private ProjectHistoryService service;
    private AppUserEntity user;

    @BeforeEach
    void setUp() {
        service = new ProjectHistoryService(eventRepository, snapshotRepository, projectRepository, userRepository,
                objectMapper, responseMapper);
        user = new AppUserEntity();
        user.setId(USER_ID);
        user.setEmail("stolarz@furnitio.pl");
        user.setFirstName("Jan");
        user.setLastName("Stolarz");
        lenient().when(userRepository.getReferenceById(USER_ID)).thenReturn(user);
    }

    private KitchenProjectEventEntity savedEvent() {
        ArgumentCaptor<KitchenProjectEventEntity> captor = ArgumentCaptor.forClass(KitchenProjectEventEntity.class);
        verify(eventRepository).save(captor.capture());
        return captor.getValue();
    }

    private ProjectEventSummary summaryOf(KitchenProjectEventEntity event) throws Exception {
        return objectMapper.readValue(event.getSummaryJson(), ProjectEventSummary.class);
    }

    @Test
    @DisplayName("H1: utworzenie — wersja 1 i zdarzenie CREATED")
    void created() throws Exception {
        KitchenProjectEntity project = ProjectHistoryFixtures.project(1, null, BASE_ONE_DOOR);

        service.recordCreated(project, USER_ID);

        ArgumentCaptor<KitchenProjectSnapshotEntity> snapshot = ArgumentCaptor.forClass(KitchenProjectSnapshotEntity.class);
        verify(snapshotRepository).save(snapshot.capture());
        assertThat(snapshot.getValue().getProjectVersion()).isEqualTo(1);
        assertThat(objectMapper.readValue(snapshot.getValue().getSnapshotJson(), ProjectSnapshot.class).cabinetCount())
                .isEqualTo(1);
        KitchenProjectEventEntity event = savedEvent();
        assertThat(event.getEventType()).isEqualTo(ProjectEventType.CREATED);
        assertThat(event.getProjectVersion()).isEqualTo(1);
        assertThat(summaryOf(event).cabinetsAfter()).isEqualTo(1);
    }

    @Test
    @DisplayName("H2: zapis projektu sprzed historii — wersja bazowa, nowa wersja i zdarzenie SAVED z podsumowaniem")
    void savedLegacyProject() throws Exception {
        ProjectSnapshot before = ProjectSnapshotMapper.toSnapshot(ProjectHistoryFixtures.project(3, null, BASE_ONE_DOOR));
        KitchenProjectEntity saved = ProjectHistoryFixtures.project(4, null, BASE_ONE_DOOR, BASE_WITH_DRAWERS);
        when(snapshotRepository.existsByProjectIdAndProjectVersion(PROJECT_ID, 3)).thenReturn(false);

        service.recordSaved(saved, before, 3, USER_ID, null);

        ArgumentCaptor<KitchenProjectSnapshotEntity> snapshots = ArgumentCaptor.forClass(KitchenProjectSnapshotEntity.class);
        verify(snapshotRepository, times(2)).save(snapshots.capture());
        assertThat(snapshots.getAllValues()).extracting(KitchenProjectSnapshotEntity::getProjectVersion)
                .containsExactly(3, 4);
        KitchenProjectEventEntity event = savedEvent();
        assertThat(event.getEventType()).isEqualTo(ProjectEventType.SAVED);
        assertThat(event.getProjectVersion()).isEqualTo(4);
        assertThat(summaryOf(event).addedByType()).containsEntry("BASE_WITH_DRAWERS", 1);
    }

    @Test
    @DisplayName("H8: zapis treści otwartej ze starszej wersji — RESTORED z numerem wersji źródłowej")
    void restored() throws Exception {
        ProjectSnapshot before = ProjectSnapshotMapper.toSnapshot(ProjectHistoryFixtures.project(2, null, BASE_ONE_DOOR));
        when(snapshotRepository.existsByProjectIdAndProjectVersion(PROJECT_ID, 2)).thenReturn(true);

        service.recordSaved(ProjectHistoryFixtures.project(3, null, BASE_ONE_DOOR), before, 2, USER_ID, 1);

        verify(snapshotRepository, times(1)).save(any());
        KitchenProjectEventEntity event = savedEvent();
        assertThat(event.getEventType()).isEqualTo(ProjectEventType.RESTORED);
        assertThat(summaryOf(event).restoredFromVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("H3–H5: status, wycena i oferta — zdarzenia bez wersji; status bez zmiany i wycena bez pól pomijane")
    void statusPricingAndOffer() throws Exception {
        KitchenProjectEntity project = ProjectHistoryFixtures.project(2, null, BASE_ONE_DOOR);

        service.recordStatusChanged(project, ProjectStatusEnum.DRAFT, ProjectStatusEnum.DRAFT, USER_ID);
        service.recordPricingChanged(project, List.of(), USER_ID);
        verify(eventRepository, never()).save(any());

        service.recordStatusChanged(project, ProjectStatusEnum.DRAFT, ProjectStatusEnum.OFFER_SENT, USER_ID);
        service.recordPricingChanged(project, List.of("discountPct"), USER_ID);
        service.recordOfferGenerated(project, new BigDecimal("12500.00"), USER_ID);

        ArgumentCaptor<KitchenProjectEventEntity> events = ArgumentCaptor.forClass(KitchenProjectEventEntity.class);
        verify(eventRepository, times(3)).save(events.capture());
        verify(snapshotRepository, never()).save(any());
        assertThat(events.getAllValues()).extracting(KitchenProjectEventEntity::getEventType).containsExactly(
                ProjectEventType.STATUS_CHANGED, ProjectEventType.PRICING_CHANGED, ProjectEventType.OFFER_GENERATED);
        assertThat(summaryOf(events.getAllValues().get(0)).statusTo()).isEqualTo("OFFER_SENT");
        assertThat(summaryOf(events.getAllValues().get(1)).changedFields()).containsExactly("discountPct");
        assertThat(summaryOf(events.getAllValues().get(2)).offerPrice()).isEqualByComparingTo("12500");
    }

    @Test
    @DisplayName("oś czasu: autor, podsumowanie i możliwość otwarcia tylko dla zapisanych wersji")
    void history() {
        KitchenProjectEntity project = ProjectHistoryFixtures.project(2, null, BASE_ONE_DOOR);
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(PROJECT_ID, USER_ID)).thenReturn(Optional.of(project));
        when(snapshotRepository.findVersions(PROJECT_ID)).thenReturn(Set.of(1, 2));
        when(eventRepository.findHistory(PROJECT_ID)).thenReturn(List.of(
                event(3L, ProjectEventType.STATUS_CHANGED, 2, "{\"statusFrom\":\"DRAFT\",\"statusTo\":\"OFFER_SENT\"}"),
                event(2L, ProjectEventType.SAVED, 2, "{\"cabinetsBefore\":1,\"cabinetsAfter\":1}"),
                event(1L, ProjectEventType.CREATED, 1, "{\"cabinetsAfter\":1,\"unknownLater\":true}")));

        List<ProjectEventResponse> history = service.getHistory(PROJECT_ID, USER_ID);

        assertThat(history).extracting(ProjectEventResponse::getType, ProjectEventResponse::isRestorable)
                .containsExactly(
                        tuple(ProjectEventType.STATUS_CHANGED, false),
                        tuple(ProjectEventType.SAVED, true),
                        tuple(ProjectEventType.CREATED, true));
        assertThat(history.get(0).getActorName()).isEqualTo("Jan Stolarz");
        assertThat(history.get(2).getSummary().cabinetsAfter()).isEqualTo(1);
    }

    @Test
    @DisplayName("H6: wersja 1 — treść i koszty z migawki, identyfikator i status bieżącego projektu")
    void versionFromSnapshot() throws Exception {
        KitchenProjectEntity live = ProjectHistoryFixtures.project(3, "Nowak", BASE_ONE_DOOR, BASE_WITH_DRAWERS);
        live.setStatus(ProjectStatusEnum.OFFER_SENT);
        ProjectSnapshot v1 = ProjectSnapshotMapper.toSnapshot(ProjectHistoryFixtures.project(1, "Kowalski", BASE_ONE_DOOR));
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(PROJECT_ID, USER_ID)).thenReturn(Optional.of(live));
        when(snapshotRepository.findByProjectIdAndProjectVersion(PROJECT_ID, 1)).thenReturn(Optional.of(
                KitchenProjectSnapshotEntity.builder().projectVersion(1)
                        .snapshotJson(objectMapper.writeValueAsString(v1)).build()));

        service.getVersion(PROJECT_ID, 1, USER_ID);

        ArgumentCaptor<KitchenProjectEntity> version = ArgumentCaptor.forClass(KitchenProjectEntity.class);
        verify(responseMapper).toDetailResponse(version.capture());
        assertThat(version.getValue().getId()).isEqualTo(PROJECT_ID);
        assertThat(version.getValue().getVersion()).isEqualTo(1);
        assertThat(version.getValue().getStatus()).isEqualTo(ProjectStatusEnum.OFFER_SENT);
        assertThat(version.getValue().getClientName()).isEqualTo("Kowalski");
        assertThat(ProjectSnapshotMapper.toSnapshot(version.getValue()).cabinetCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("brak wersji — ex.project.version.not.found z numerem wersji")
    void missingVersion() {
        when(snapshotRepository.findByProjectIdAndProjectVersion(PROJECT_ID, 9)).thenReturn(Optional.empty());

        KitchenLayoutException exception = catchThrowableOfType(
                () -> service.loadSnapshot(PROJECT_ID, 9), KitchenLayoutException.class);

        assertThat(exception.getCode()).isEqualTo("ex.project.version.not.found");
        assertThat(exception.getArguments()).containsEntry("version", "9");
    }

    @Test
    @DisplayName("H9: historia cudzego projektu — ex.project.not.found")
    void foreignProject() {
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(PROJECT_ID, 2L)).thenReturn(Optional.empty());

        KitchenLayoutException exception = catchThrowableOfType(
                () -> service.getHistory(PROJECT_ID, 2L), KitchenLayoutException.class);

        assertThat(exception.getCode()).isEqualTo("ex.project.not.found");
        verify(eventRepository, never()).findHistory(any());
    }

    private KitchenProjectEventEntity event(long id, ProjectEventType type, int version, String summaryJson) {
        KitchenProjectEventEntity event = KitchenProjectEventEntity.builder()
                .id(id)
                .actor(user)
                .eventType(type)
                .projectVersion(version)
                .summaryJson(summaryJson)
                .build();
        event.setCreatedAt(LocalDateTime.of(2026, 10, 4, 10, (int) id));
        return event;
    }
}
