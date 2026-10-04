package pl.lucki.furniture_api.kitchen.domain.project.history;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEventEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectSnapshotEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectEventRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectSnapshotRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.ProjectEventResponse;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectResponseMapper;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Historia projektu: oś czasu zdarzeń i wersje (migawki) zapisywane w tej samej transakcji co zmiana projektu.
 * Projekt sprzed historii dostaje przy pierwszym zapisie migawkę wersji sprzed zapisu, więc także do niej można wrócić.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectHistoryService {

    private final KitchenProjectEventRepository eventRepository;
    private final KitchenProjectSnapshotRepository snapshotRepository;
    private final KitchenProjectRepository projectRepository;
    private final AppUserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final ProjectResponseMapper responseMapper;

    @Transactional
    public void recordCreated(KitchenProjectEntity project, Long actorId) {
        ProjectSnapshot snapshot = ProjectSnapshotMapper.toSnapshot(project);
        saveSnapshot(project, project.getVersion(), snapshot);
        saveEvent(project, actorId, ProjectEventType.CREATED, ProjectChangeSummary.created(snapshot));
    }

    @Transactional
    public void recordCloned(KitchenProjectEntity clone, Long actorId, Long sourceProjectId, Integer sourceVersion) {
        ProjectSnapshot snapshot = ProjectSnapshotMapper.toSnapshot(clone);
        saveSnapshot(clone, clone.getVersion(), snapshot);
        saveEvent(clone, actorId, ProjectEventType.CREATED, ProjectChangeSummary.created(snapshot).toBuilder()
                .sourceProjectId(sourceProjectId)
                .sourceVersion(sourceVersion)
                .build());
    }

    /**
     * Zapis treści projektu.
     *
     * @param before              migawka sprzed zapisu (stan encji przed zmianą)
     * @param previousVersion     numer wersji sprzed zapisu
     * @param restoredFromVersion wersja, z której otwarto zapisywaną treść; {@code null} dla zwykłego zapisu
     */
    @Transactional
    public void recordSaved(KitchenProjectEntity project, ProjectSnapshot before, int previousVersion, Long actorId,
            Integer restoredFromVersion) {
        if (!snapshotRepository.existsByProjectIdAndProjectVersion(project.getId(), previousVersion)) {
            saveSnapshot(project, previousVersion, before);
        }
        ProjectSnapshot after = ProjectSnapshotMapper.toSnapshot(project);
        saveSnapshot(project, project.getVersion(), after);
        ProjectEventSummary summary = ProjectChangeSummary.between(before, after).toBuilder()
                .restoredFromVersion(restoredFromVersion)
                .build();
        ProjectEventType type = restoredFromVersion != null ? ProjectEventType.RESTORED : ProjectEventType.SAVED;
        saveEvent(project, actorId, type, summary);
    }

    @Transactional
    public void recordStatusChanged(KitchenProjectEntity project, ProjectStatusEnum from, ProjectStatusEnum to,
            Long actorId) {
        if (from == to) {
            return;
        }
        saveEvent(project, actorId, ProjectEventType.STATUS_CHANGED, ProjectEventSummary.builder()
                .statusFrom(String.valueOf(from))
                .statusTo(String.valueOf(to))
                .build());
    }

    @Transactional
    public void recordPricingChanged(KitchenProjectEntity project, List<String> changedFields, Long actorId) {
        if (changedFields.isEmpty()) {
            return;
        }
        saveEvent(project, actorId, ProjectEventType.PRICING_CHANGED, ProjectEventSummary.builder()
                .changedFields(List.copyOf(changedFields))
                .build());
    }

    @Transactional
    public void recordOfferGenerated(KitchenProjectEntity project, BigDecimal offerPrice, Long actorId) {
        saveEvent(project, actorId, ProjectEventType.OFFER_GENERATED, ProjectEventSummary.builder()
                .offerPrice(offerPrice)
                .build());
    }

    @Transactional(readOnly = true)
    public List<ProjectEventResponse> getHistory(Long projectId, Long ownerId) {
        loadOwnedProject(projectId, ownerId);
        Set<Integer> versions = snapshotRepository.findVersions(projectId);
        return eventRepository.findHistory(projectId).stream()
                .map(event -> toResponse(event, versions))
                .toList();
    }

    /**
     * Wersja projektu jako odpowiedź projektu: treść i koszty z migawki, identyfikator, status i właściciel bieżącego
     * projektu, {@code version} — numer otwartej wersji.
     */
    @Transactional(readOnly = true)
    public KitchenProjectDetailResponse getVersion(Long projectId, int version, Long ownerId) {
        KitchenProjectEntity project = loadOwnedProject(projectId, ownerId);
        KitchenProjectEntity versionEntity = ProjectSnapshotMapper.toEntity(loadSnapshot(projectId, version));
        versionEntity.setId(project.getId());
        versionEntity.setOwner(project.getOwner());
        versionEntity.setStatus(project.getStatus());
        versionEntity.setVersion(version);
        versionEntity.setCreatedAt(project.getCreatedAt());
        return responseMapper.toDetailResponse(versionEntity);
    }

    /** Migawka wersji projektu; brak wersji — {@code ex.project.version.not.found}. */
    @Transactional(readOnly = true)
    public ProjectSnapshot loadSnapshot(Long projectId, int version) {
        KitchenProjectSnapshotEntity entity = snapshotRepository.findByProjectIdAndProjectVersion(projectId, version)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.version.not.found",
                        "Project version not found: projectId=" + projectId + ", version=" + version,
                        Map.of("version", String.valueOf(version))));
        try {
            return objectMapper.readerFor(ProjectSnapshot.class)
                    .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(entity.getSnapshotJson());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot read project " + projectId + " version " + version, e);
        }
    }

    private KitchenProjectEntity loadOwnedProject(Long projectId, Long ownerId) {
        return projectRepository.findByIdAndOwnerIdAndIsActiveTrue(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.not.found",
                        "Project not found or access denied: projectId=" + projectId + ", ownerId=" + ownerId));
    }

    private ProjectEventResponse toResponse(KitchenProjectEventEntity event, Set<Integer> versions) {
        return ProjectEventResponse.builder()
                .id(event.getId())
                .type(event.getEventType())
                .version(event.getProjectVersion())
                .actorName(actorName(event.getActor()))
                .createdAt(event.getCreatedAt())
                .summary(readSummary(event))
                .restorable(event.getEventType().createsVersion() && versions.contains(event.getProjectVersion()))
                .build();
    }

    private void saveSnapshot(KitchenProjectEntity project, int version, ProjectSnapshot snapshot) {
        KitchenProjectSnapshotEntity entity = snapshotRepository
                .findByProjectIdAndProjectVersion(project.getId(), version)
                .orElseGet(() -> KitchenProjectSnapshotEntity.builder()
                        .project(project)
                        .projectVersion(version)
                        .build());
        entity.setSnapshotJson(write(snapshot));
        snapshotRepository.save(entity);
    }

    private void saveEvent(KitchenProjectEntity project, Long actorId, ProjectEventType type,
            ProjectEventSummary summary) {
        eventRepository.save(KitchenProjectEventEntity.builder()
                .project(project)
                .actor(actorId != null ? userRepository.getReferenceById(actorId) : null)
                .eventType(type)
                .projectVersion(project.getVersion())
                .summaryJson(write(summary))
                .build());
        log.debug("Project {} history: {} at version {}", project.getId(), type, project.getVersion());
    }

    private ProjectEventSummary readSummary(KitchenProjectEventEntity event) {
        if (event.getSummaryJson() == null) {
            return null;
        }
        try {
            return objectMapper.readerFor(ProjectEventSummary.class)
                    .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(event.getSummaryJson());
        } catch (JsonProcessingException e) {
            log.warn("Failed to read summary of project event {}", event.getId(), e);
            return null;
        }
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize project history value", e);
        }
    }

    private static String actorName(AppUserEntity actor) {
        if (actor == null) {
            return null;
        }
        String fullName = ((actor.getFirstName() != null ? actor.getFirstName() : "") + " "
                + (actor.getLastName() != null ? actor.getLastName() : "")).trim();
        return fullName.isEmpty() ? actor.getEmail() : fullName;
    }
}
