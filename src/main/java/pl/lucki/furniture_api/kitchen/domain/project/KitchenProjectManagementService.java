package pl.lucki.furniture_api.kitchen.domain.project;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.CloneProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerGeometrySettings;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshotMapper;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import java.util.ArrayList;

/**
 * Service for managing kitchen projects (CRUD operations). Handles persistence and retrieval of kitchen projects with
 * walls and cabinet placements.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KitchenProjectManagementService {

    private static final String EX_PROJECT_NOT_FOUND = "ex.project.not.found";
    private static final String PROJECT_ACCESS_DENIED_PREFIX = "Project not found or access denied: projectId=";
    private static final String OWNER_ID_SEPARATOR = ", ownerId=";
    private final KitchenProjectRepository projectRepository;
    private final AppUserRepository userRepository;
    private final KitchenProjectService calculationService;
    private final PlacementValidator placementValidator;
    private final ObjectMapper objectMapper;
    private final ProjectResponseMapper responseMapper;
    private final ProjectHistoryService historyService;
    private final UserSettingsService userSettingsService;
    private final CrossWallPlacementValidator crossWallPlacementValidator;

    /**
     * Creates a new kitchen project with calculation.
     */
    @Transactional
    public KitchenProjectDetailResponse createProject(CreateKitchenProjectRequest request, Long ownerId) {
        log.info("Creating kitchen project '{}' for user {}", request.getName(), ownerId);

        AppUserEntity owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new KitchenLayoutException("ex.user.not.found", "User not found: " + ownerId));

        // Validate all walls
        validateAllWalls(request.getWalls());

        // Create project entity with global settings
        KitchenProjectEntity project = KitchenProjectEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .status(ProjectStatusEnum.DRAFT)
                .clientName(request.getClientName())
                .clientPhone(request.getClientPhone())
                .clientEmail(request.getClientEmail())
                .plinthHeightMm(request.getPlinthHeightMm() != null ? request.getPlinthHeightMm() : 100)
                .countertopThicknessMm(
                        request.getCountertopThicknessMm() != null ? request.getCountertopThicknessMm() : 38)
                .upperFillerHeightMm(request.getUpperFillerHeightMm() != null ? request.getUpperFillerHeightMm() : 100)
                .roomWidthMm(request.getRoomWidthMm())
                .roomDepthMm(request.getRoomDepthMm())
                .build();
        applyGrainDirections(project, request.getGrainDirections());

        applyCalculatedWalls(project, request.getWalls(), request.getGrainDirections(),
                request.getRoomWidthMm(), request.getRoomDepthMm());

        // Save
        KitchenProjectEntity saved = projectRepository.save(project);
        historyService.recordCreated(saved, ownerId);
        log.info("Created kitchen project with ID {} and {} walls", saved.getId(), saved.getWalls().size());

        return responseMapper.toDetailResponse(saved);
    }

    /**
     * Retrieves all projects for a user.
     */
    @Transactional(readOnly = true)
    public List<KitchenProjectListResponse> getProjectsForUser(Long ownerId) {
        log.debug("Fetching projects for user {}", ownerId);
        List<KitchenProjectEntity> projects = projectRepository.findByOwnerIdAndIsActiveTrueOrderByCreatedAtDesc(
                ownerId);
        return projects.stream()
                .map(responseMapper::toListResponse)
                .toList();
    }

    /**
     * Retrieves a single project with full details.
     */
    @Transactional(readOnly = true)
    public KitchenProjectDetailResponse getProjectById(Long projectId, Long ownerId) {
        log.debug("Fetching project {} for user {}", projectId, ownerId);
        KitchenProjectEntity project = projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        EX_PROJECT_NOT_FOUND,
                        PROJECT_ACCESS_DENIED_PREFIX + projectId + OWNER_ID_SEPARATOR + ownerId));
        return responseMapper.toDetailResponse(project);
    }

    /**
     * Updates an existing project.
     */
    @Transactional
    public KitchenProjectDetailResponse updateProject(Long projectId, UpdateKitchenProjectRequest request,
            Long ownerId) {
        log.info("Updating kitchen project {} for user {}", projectId, ownerId);

        KitchenProjectEntity project = projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(projectId,
                        ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        EX_PROJECT_NOT_FOUND,
                        PROJECT_ACCESS_DENIED_PREFIX + projectId + OWNER_ID_SEPARATOR + ownerId));

        // Validate all walls
        validateAllWalls(request.getWalls());

        // Stan sprzed zapisu do historii (podsumowanie zmian i wersja bazowa projektów sprzed historii)
        ProjectSnapshot before = ProjectSnapshotMapper.toSnapshot(project);
        int previousVersion = project.getVersion();
        ProjectStatusEnum previousStatus = project.getStatus();

        // Update basic info
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setClientName(request.getClientName());
        project.setClientPhone(request.getClientPhone());
        project.setClientEmail(request.getClientEmail());
        if (request.getStatus() != null) {
            project.changeStatus(request.getStatus());
        }
        project.setVersion(project.getVersion() + 1);

        // Update global project settings
        if (request.getPlinthHeightMm() != null) {
            project.setPlinthHeightMm(request.getPlinthHeightMm());
        }
        if (request.getCountertopThicknessMm() != null) {
            project.setCountertopThicknessMm(request.getCountertopThicknessMm());
        }
        if (request.getUpperFillerHeightMm() != null) {
            project.setUpperFillerHeightMm(request.getUpperFillerHeightMm());
        }
        // Wymiary pomieszczenia są opcjonalne — null = wyczyszczenie wartości w DB.
        // Brak nullskipu, żeby user mógł wykasować wymiary w UI i to się propagowało.
        project.setRoomWidthMm(request.getRoomWidthMm());
        project.setRoomDepthMm(request.getRoomDepthMm());
        // Jak wymiary pomieszczenia: brak pola = powrót do ustawień użytkownika.
        applyGrainDirections(project, request.getGrainDirections());

        // Clear existing walls
        project.getWalls().clear();

        applyCalculatedWalls(project, request.getWalls(), request.getGrainDirections(),
                request.getRoomWidthMm(), request.getRoomDepthMm());

        KitchenProjectEntity saved = projectRepository.save(project);
        historyService.recordSaved(saved, before, previousVersion, ownerId, null);
        historyService.recordStatusChanged(saved, previousStatus, saved.getStatus(), ownerId);
        log.info("Updated kitchen project {} to version {}", saved.getId(), saved.getVersion());

        return responseMapper.toDetailResponse(saved);
    }

    /**
     * Soft deletes a project.
     */
    @Transactional
    public void deleteProject(Long projectId, Long ownerId) {
        log.info("Deleting kitchen project {} for user {}", projectId, ownerId);

        KitchenProjectEntity project = projectRepository.findByIdAndOwnerIdAndIsActiveTrue(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        EX_PROJECT_NOT_FOUND,
                        PROJECT_ACCESS_DENIED_PREFIX + projectId + OWNER_ID_SEPARATOR + ownerId));

        project.setIsActive(false);
        project.setStatus(ProjectStatusEnum.CANCELLED);
        projectRepository.save(project);

        log.info("Soft deleted kitchen project {}", projectId);
    }

    /**
     * Changes the status of a project using the state machine.
     */
    @Transactional
    public KitchenProjectDetailResponse changeProjectStatus(Long projectId, ProjectStatusEnum newStatus, Long ownerId) {
        log.info("Changing status of project {} to {} for user {}", projectId, newStatus, ownerId);

        KitchenProjectEntity project = projectRepository.findActiveByIdWithWallsAndCabinetsAndOwnerId(projectId,
                        ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        EX_PROJECT_NOT_FOUND,
                        PROJECT_ACCESS_DENIED_PREFIX + projectId + OWNER_ID_SEPARATOR + ownerId));

        // Delegate to domain method (validates transition + sets timestamp)
        ProjectStatusEnum previousStatus = project.getStatus();
        project.changeStatus(newStatus);

        KitchenProjectEntity saved = projectRepository.save(project);
        historyService.recordStatusChanged(saved, previousStatus, newStatus, ownerId);
        log.info("Changed status of project {} from {} to {}", projectId, previousStatus, newStatus);

        return responseMapper.toDetailResponse(saved);
    }

    /**
     * Klonuje istniejący projekt — tworzy nowy DRAFT z kopią wszystkich ścian i szafek. Koszty są kopiowane
     * bezpośrednio (bez ponownej kalkulacji). Workflow timestamps, status i manualPriceOverride są resetowane.
     * discountPct i offerNotes są dziedziczone.
     */
    @Transactional
    public KitchenProjectDetailResponse cloneProject(Long sourceProjectId, Long ownerId,
            CloneProjectRequest request) {
        log.info("Cloning project {} for user {}", sourceProjectId, ownerId);

        KitchenProjectEntity source = projectRepository
                .findActiveByIdWithWallsAndCabinetsAndOwnerId(sourceProjectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        EX_PROJECT_NOT_FOUND,
                        PROJECT_ACCESS_DENIED_PREFIX + sourceProjectId + OWNER_ID_SEPARATOR + ownerId));

        String newName;
        if (request != null && request.getName() != null && !request.getName().isBlank()) {
            newName = request.getName();
        } else {
            String candidate = "Kopia — " + source.getName();
            newName = candidate.length() > 255 ? candidate.substring(0, 255) : candidate;
        }

        KitchenProjectEntity clone = KitchenProjectEntity.builder()
                .name(newName)
                .description(source.getDescription())
                .owner(source.getOwner())
                .status(ProjectStatusEnum.DRAFT)
                .clientName(source.getClientName())
                .clientPhone(source.getClientPhone())
                .clientEmail(source.getClientEmail())
                .plinthHeightMm(source.getPlinthHeightMm())
                .countertopThicknessMm(source.getCountertopThicknessMm())
                .upperFillerHeightMm(source.getUpperFillerHeightMm())
                .roomWidthMm(source.getRoomWidthMm())
                .roomDepthMm(source.getRoomDepthMm())
                .frontGrainDirection(source.getFrontGrainDirection())
                .sideGrainDirection(source.getSideGrainDirection())
                .panelGrainDirection(source.getPanelGrainDirection())
                .extraCostItems(new ArrayList<>(source.getExtraCostItems()))
                .discountPct(source.getDiscountPct())
                .offerNotes(source.getOfferNotes())
                .totalBoardsCost(source.getTotalBoardsCost())
                .totalComponentsCost(source.getTotalComponentsCost())
                .totalJobsCost(source.getTotalJobsCost())
                .totalCost(source.getTotalCost())
                .build();

        for (KitchenWallEntity sourceWall : source.getWalls()) {
            clone.addWall(cloneWall(sourceWall));
        }

        KitchenProjectEntity saved = projectRepository.save(clone);
        historyService.recordCloned(saved, ownerId, sourceProjectId, source.getVersion());
        log.info("Cloned project {} -> new project {} for user {}", sourceProjectId, saved.getId(), ownerId);

        return responseMapper.toDetailResponse(saved);
    }

    // ============ Private helpers ============

    private KitchenWallEntity cloneWall(KitchenWallEntity source) {
        KitchenWallEntity clone = KitchenWallEntity.builder()
                .wallType(source.getWallType())
                .widthMm(source.getWidthMm())
                .heightMm(source.getHeightMm())
                .wallCost(source.getWallCost())
                .islandDepthMm(source.getIslandDepthMm())
                .adjacentToWall(source.getAdjacentToWall())
                .leftSidePanelEnabled(Boolean.TRUE.equals(source.getLeftSidePanelEnabled()))
                .rightSidePanelEnabled(Boolean.TRUE.equals(source.getRightSidePanelEnabled()))
                .backBlendaEnabled(Boolean.TRUE.equals(source.getBackBlendaEnabled()))
                .plinthConfigJson(source.getPlinthConfigJson())
                .countertopConfigJson(source.getCountertopConfigJson())
                .build();

        for (KitchenCabinetPlacementEntity sourceCabinet : source.getCabinetPlacements()) {
            clone.addCabinetPlacement(cloneCabinet(sourceCabinet));
        }

        return clone;
    }

    private KitchenCabinetPlacementEntity cloneCabinet(KitchenCabinetPlacementEntity source) {
        return KitchenCabinetPlacementEntity.builder()
                .positionX(source.getPositionX())
                .positionY(source.getPositionY())
                .positioningMode(source.getPositioningMode())
                .gapFromCountertopMm(source.getGapFromCountertopMm())
                .gapFromAnchorMm(source.getGapFromAnchorMm())
                .blockUpperAbove(Boolean.TRUE.equals(source.getBlockUpperAbove()))
                .gapBeforeMm(source.getGapBeforeMm() != null ? source.getGapBeforeMm() : 0)
                .cabinetSide(source.getCabinetSide() != null ? source.getCabinetSide() : CabinetSideEnum.FRONT)
                .cabinetType(source.getCabinetType())
                .widthMm(source.getWidthMm())
                .heightMm(source.getHeightMm())
                .depthMm(source.getDepthMm())
                .boxMaterialCode(source.getBoxMaterialCode())
                .boxThicknessMm(source.getBoxThicknessMm())
                .boxColorCode(source.getBoxColorCode())
                .frontMaterialCode(source.getFrontMaterialCode())
                .frontThicknessMm(source.getFrontThicknessMm())
                .frontColorCode(source.getFrontColorCode())
                .openingType(source.getOpeningType())
                .configurationJson(source.getConfigurationJson())
                .boardsCost(source.getBoardsCost())
                .componentsCost(source.getComponentsCost())
                .jobsCost(source.getJobsCost())
                .totalCost(source.getTotalCost())
                .displayOrder(source.getDisplayOrder())
                .build();
    }

    private void validateAllWalls(List<ProjectWallRequest> walls) {
        for (ProjectWallRequest wall : walls) {
            // Pełna walidacja na poziomie ściany: wymiary wyspy, cabinetSide invalid na non-ISLAND,
            // UPPER forbidden on ISLAND, geometria szafek (overlap, wymiary).
            // Walidacja jest wywoływana ZAWSZE — empty cabinets to no-op dla placement, ale wymiary
            // wyspy (validateIslandLayout) muszą zostać sprawdzone już przy zapisie pustej ISLAND,
            // żeby nie odkładać błędów wymiarów na "kiedyś, gdy ktoś doda pierwszą szafkę".
            placementValidator.validateForWall(wall);
        }
        // Kolizje szafek w narożnikach blokują zapis tak samo jak nakładanie na jednej ścianie.
        // Ostrzeżenia narożników nie blokują zapisu — użytkownik widzi je przy kalkulacji.
        crossWallPlacementValidator.validate(
                walls, null, CornerGeometrySettings.from(userSettingsService.getSettings()));
    }

    private static void applyGrainDirections(KitchenProjectEntity project, GrainDirections grainDirections) {
        project.setFrontGrainDirection(grainDirections != null ? grainDirections.front() : null);
        project.setSideGrainDirection(grainDirections != null ? grainDirections.side() : null);
        project.setPanelGrainDirection(grainDirections != null ? grainDirections.panel() : null);
    }

    /**
     * Ściany i cena projektu z kalkulacji projektu — tej samej co {@code calculate-all}. Koszty szafek pochodzą
     * z kalkulacji projektu (rozkrój i odpad liczone dla całego projektu), a sumy projektu obejmują też dodatki ścian
     * i łączenia blatów ({@link ProjectCostBreakdown}); pozycje poza szafkami trafiają do oferty.
     */
    private void applyCalculatedWalls(
            KitchenProjectEntity project,
            List<ProjectWallRequest> walls,
            GrainDirections grainDirections,
            Integer roomWidthMm,
            Integer roomDepthMm) {
        MultiWallCalculateResponse calculation = calculationService.calculateMultiWall(
                MultiWallCalculateRequest.builder()
                        .walls(walls)
                        .grainDirections(grainDirections)
                        .roomWidthMm(roomWidthMm)
                        .roomDepthMm(roomDepthMm)
                        .build());
        for (int index = 0; index < walls.size(); index++) {
            project.addWall(createWallWithCabinets(walls.get(index), calculation.getWalls().get(index)));
        }

        ProjectCostBreakdown costs = ProjectCostBreakdown.from(calculation);
        project.setTotalBoardsCost(costs.materials());
        project.setTotalComponentsCost(costs.components());
        project.setTotalJobsCost(costs.jobs());
        project.setTotalCost(costs.total());
        project.setExtraCostItems(new ArrayList<>(costs.extraItems()));
    }

    private KitchenWallEntity createWallWithCabinets(ProjectWallRequest wallRequest, WallCalculationSummary wallSummary) {
        KitchenWallEntity wall = KitchenWallEntity.builder()
                .wallType(wallRequest.getWallType())
                .widthMm(wallRequest.getWidthMm())
                .heightMm(wallRequest.getHeightMm())
                .islandDepthMm(wallRequest.getIslandDepthMm())
                .adjacentToWall(wallRequest.getAdjacentToWall())
                .leftSidePanelEnabled(Boolean.TRUE.equals(wallRequest.getLeftSidePanelEnabled()))
                .rightSidePanelEnabled(Boolean.TRUE.equals(wallRequest.getRightSidePanelEnabled()))
                .backBlendaEnabled(Boolean.TRUE.equals(wallRequest.getBackBlendaEnabled()))
                .plinthConfigJson(serializeWallAddon(wallRequest.getPlinth()))
                .countertopConfigJson(serializeWallAddon(wallRequest.getCountertop()))
                .build();

        List<ProjectCabinetRequest> cabinets = wallRequest.getCabinets() != null ? wallRequest.getCabinets() : List.of();
        List<CabinetSummary> summaries = wallSummary.getCabinets() != null ? wallSummary.getCabinets() : List.of();
        if (cabinets.size() != summaries.size()) {
            throw new IllegalStateException("Project calculation returned " + summaries.size()
                    + " cabinet summaries for " + cabinets.size() + " cabinets on wall " + wallRequest.getWallType());
        }
        for (int index = 0; index < cabinets.size(); index++) {
            wall.addCabinetPlacement(mapToPlacementEntity(cabinets.get(index), summaries.get(index), index));
        }

        // Koszt ściany jak w kalkulacji projektu: szafki i dodatki ściany (blat, cokół, blendy, obudowy).
        wall.setWallCost(nullSafe(wallSummary.getWallTotalCost()));
        return wall;
    }

    private KitchenCabinetPlacementEntity mapToPlacementEntity(
            ProjectCabinetRequest request, CabinetSummary summary, int displayOrder) {

        return KitchenCabinetPlacementEntity.builder()
                .positionX(request.getPositionX())
                .positionY(request.getPositionY())
                .positioningMode(request.getPositioningMode())
                .gapFromCountertopMm(request.getGapFromCountertopMm())
                .gapFromAnchorMm(request.getGapFromAnchorMm())
                .blockUpperAbove(Boolean.TRUE.equals(request.getBlockUpperAbove()))
                .gapBeforeMm(request.getGapBeforeMm() != null ? request.getGapBeforeMm() : 0)
                .cabinetSide(request.getCabinetSide() != null ? request.getCabinetSide() : CabinetSideEnum.FRONT)
                .cabinetType(request.getKitchenCabinetType())
                .widthMm(request.getWidth())
                .heightMm(request.getHeight())
                .depthMm(request.getDepth())
                .boxMaterialCode(request.getMaterialRequest().getBoxMaterial())
                .boxThicknessMm(request.getMaterialRequest().getBoxBoardThickness())
                .boxColorCode(request.getMaterialRequest().getBoxColor())
                .frontMaterialCode(request.getMaterialRequest().getFrontMaterial() != null
                        ? request.getMaterialRequest().getFrontMaterial() : null)
                .frontThicknessMm(request.getMaterialRequest().getFrontBoardThickness())
                .frontColorCode(request.getMaterialRequest().getFrontColor())
                .openingType(request.getOpeningType() != null ? request.getOpeningType().name() : null)
                .configurationJson(serializeConfig(request))
                .boardsCost(summary.getBoardCost())
                .componentsCost(summary.getComponentCost())
                .jobsCost(summary.getJobCost())
                .totalCost(summary.getTotalCost())
                .displayOrder(displayOrder)
                .build();
    }

    private String serializeConfig(ProjectCabinetRequest request) {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize cabinet config", e);
            return null;
        }
    }

    /**
     * Serializuje konfigurację dodatku ściany (cokół / blat) do JSON. Trzyma decyzję użytkownika (m.in. panel cokołu
     * wyłączony przy zachowanych nóżkach: enabled=false + realna wysokość), żeby przetrwała save/load. Null → null.
     */
    private String serializeWallAddon(Object request) {
        if (request == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize wall addon config", e);
            return null;
        }
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
