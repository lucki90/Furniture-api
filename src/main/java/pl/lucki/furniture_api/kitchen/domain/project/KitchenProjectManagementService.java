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
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.CloneProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerJointResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallDetailResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.plinth.FeetType;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerGeometrySettings;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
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
    private static final int DEFAULT_FILLER_WIDTH_MM = 50;
    private static final int DEFAULT_COUNTERTOP_DEPTH_MM = 600;
    private final KitchenProjectRepository projectRepository;
    private final AppUserRepository userRepository;
    private final KitchenProjectService calculationService;
    private final PlacementValidator placementValidator;
    private final ObjectMapper objectMapper;
    private final EnclosureCalculationService enclosureCalculationService;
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
        log.info("Created kitchen project with ID {} and {} walls", saved.getId(), saved.getWalls().size());

        return mapToDetailResponse(saved);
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
                .map(this::mapToListResponse)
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
        return mapToDetailResponse(project);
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
        log.info("Updated kitchen project {} to version {}", saved.getId(), saved.getVersion());

        return mapToDetailResponse(saved);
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
        project.changeStatus(newStatus);

        KitchenProjectEntity saved = projectRepository.save(project);
        log.info("Changed status of project {} from {} to {}", projectId, project.getStatus(), newStatus);

        return mapToDetailResponse(saved);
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
        log.info("Cloned project {} -> new project {} for user {}", sourceProjectId, saved.getId(), ownerId);

        return mapToDetailResponse(saved);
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

    /** Nadpisanie słoja zapisane w projekcie; puste pola oznaczają ustawienia użytkownika. */
    private static GrainDirections projectGrainDirections(KitchenProjectEntity project) {
        return new GrainDirections(
                project.getFrontGrainDirection(),
                project.getSideGrainDirection(),
                project.getPanelGrainDirection());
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

    private KitchenProjectListResponse mapToListResponse(KitchenProjectEntity entity) {
        int cabinetCount = entity.getWalls().stream()
                .mapToInt(w -> w.getCabinetPlacements().size())
                .sum();

        return KitchenProjectListResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .totalCost(entity.getTotalCost())
                .wallCount(entity.getWalls().size())
                .cabinetCount(cabinetCount)
                .version(entity.getVersion())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private KitchenProjectDetailResponse mapToDetailResponse(KitchenProjectEntity entity) {
        UserSettingsResponse settings = userSettingsService.getSettings();
        int defaultFillerWidthMm = defaultFillerWidthMm(settings);
        List<WallDetailResponse> walls = entity.getWalls().stream()
                .map(wall -> mapToWallResponse(wall, defaultFillerWidthMm))
                .toList();

        return KitchenProjectDetailResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .clientName(entity.getClientName())
                .clientPhone(entity.getClientPhone())
                .clientEmail(entity.getClientEmail())
                .status(entity.getStatus())
                .version(entity.getVersion())
                .allowedTransitions(ProjectStateMachine.getAllowedTransitions(entity.getStatus()))
                .totalCost(entity.getTotalCost())
                .totalBoardsCost(entity.getTotalBoardsCost())
                .totalComponentsCost(entity.getTotalComponentsCost())
                .totalJobsCost(entity.getTotalJobsCost())
                .plinthHeightMm(entity.getPlinthHeightMm())
                .countertopThicknessMm(entity.getCountertopThicknessMm())
                .upperFillerHeightMm(entity.getUpperFillerHeightMm())
                .roomWidthMm(entity.getRoomWidthMm())
                .roomDepthMm(entity.getRoomDepthMm())
                .grainDirections(projectGrainDirections(entity))
                .walls(walls)
                .offerSentAt(entity.getOfferSentAt())
                .acceptedAt(entity.getAcceptedAt())
                .productionStartedAt(entity.getProductionStartedAt())
                .installationStartedAt(entity.getInstallationStartedAt())
                .completedAt(entity.getCompletedAt())
                .cancelledAt(entity.getCancelledAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private WallDetailResponse mapToWallResponse(KitchenWallEntity entity, int defaultFillerWidthMm) {
        List<CabinetPlacementResponse> cabinets = entity.getCabinetPlacements().stream()
                .map(cabinet -> mapToCabinetResponse(cabinet, defaultFillerWidthMm))
                .toList();

        int usedWidth = cabinets.stream()
                .mapToInt(CabinetPlacementResponse::getWidthMm)
                .sum();

        return WallDetailResponse.builder()
                .id(entity.getId())
                .wallType(entity.getWallType())
                .widthMm(entity.getWidthMm())
                .heightMm(entity.getHeightMm())
                .wallCost(entity.getWallCost())
                .islandDepthMm(entity.getIslandDepthMm())
                .adjacentToWall(entity.getAdjacentToWall())
                .leftSidePanelEnabled(entity.getLeftSidePanelEnabled())
                .rightSidePanelEnabled(entity.getRightSidePanelEnabled())
                .backBlendaEnabled(entity.getBackBlendaEnabled())
                .plinth(deserializePlinthConfig(entity.getPlinthConfigJson()))
                .countertop(deserializeCountertopConfig(entity.getCountertopConfigJson()))
                .cabinets(cabinets)
                .cabinetCount(cabinets.size())
                .usedWidthMm(usedWidth)
                .remainingWidthMm(entity.getWidthMm() - usedWidth)
                .build();
    }

    /**
     * Odtwarza minimalny {@link PlinthResponse} z zserializowanego {@link PlinthRequest}, tak by frontend zachował stan
     * cokołu po reloadzie — w szczególności wyłączony panel (enabled=false) wciąż z realną wysokością i modelem nóżek.
     * Model nóżek (feetType) jest dobierany heurystycznie z kanonicznej wysokości (backend = źródło prawdy).
     */
    private PlinthResponse deserializePlinthConfig(String json) {
        if (json == null) {
            return null;
        }
        try {
            PlinthRequest config = objectMapper.readValue(json, PlinthRequest.class);
            int heightMm = config.getHeightMm() != null ? config.getHeightMm() : 0;
            FeetType feetType = FeetType.pickForHeight(heightMm);
            return PlinthResponse.builder()
                    .enabled(config.isEnabled())
                    .plinthHeightMm(heightMm)
                    .feetHeightMm(heightMm)
                    .feetType(feetType)
                    .materialType(config.getMaterialType())
                    .colorCode(config.getColorCode())
                    .setbackMm(config.getSetbackMm())
                    .build();
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize wall plinth config", e);
            return null;
        }
    }

    /**
     * Odtwarza minimalny {@link CountertopResponse} z zserializowanego {@link CountertopRequest}, by stan blatu (w tym
     * "blat wyłączony" vs "nieskonfigurowany") przetrwał save/load. {@code depthMm} mapuje się z
     * {@code manualDepthMm}.
     */
    private CountertopResponse deserializeCountertopConfig(String json) {
        if (json == null) {
            return null;
        }
        try {
            CountertopRequest config = objectMapper.readValue(json, CountertopRequest.class);
            return CountertopResponse.builder()
                    .enabled(config.isEnabled())
                    .materialType(config.getMaterialType())
                    .colorCode(config.getColorCode())
                    .thicknessMm(config.getThicknessMm())
                    .manualLengthMm(config.getManualLengthMm())
                    .depthMm(config.getManualDepthMm() != null
                            ? config.getManualDepthMm() : DEFAULT_COUNTERTOP_DEPTH_MM)
                    .frontOverhangMm(config.getFrontOverhangMm())
                    .backOverhangMm(config.getBackOverhangMm())
                    .leftOverhangMm(config.getLeftOverhangMm())
                    .rightOverhangMm(config.getRightOverhangMm())
                    .jointType(config.getJointType())
                    .frontEdgeType(config.getFrontEdgeType())
                    .leftEdgeType(config.getLeftEdgeType())
                    .rightEdgeType(config.getRightEdgeType())
                    .backEdgeType(config.getBackEdgeType())
                    .cornerJoint(toCornerJointResponse(config.getCornerJoint()))
                    .build();
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize wall countertop config", e);
            return null;
        }
    }

    private static CornerJointResponse toCornerJointResponse(CornerJointRequest cornerJoint) {
        if (cornerJoint == null) {
            return null;
        }
        return CornerJointResponse.builder()
                .type(cornerJoint.getType())
                .passThrough(cornerJoint.getPassThrough())
                .build();
    }

    private CabinetPlacementResponse mapToCabinetResponse(
            KitchenCabinetPlacementEntity entity,
            int defaultFillerWidthMm) {
        CabinetPlacementResponse.CabinetPlacementResponseBuilder builder = CabinetPlacementResponse.builder()
                .id(entity.getId())
                .cabinetType(entity.getCabinetType())
                .positionX(entity.getPositionX())
                .positionY(entity.getPositionY())
                .positioningMode(entity.getPositioningMode())
                .gapFromCountertopMm(entity.getGapFromCountertopMm())
                .gapFromAnchorMm(entity.getGapFromAnchorMm())
                .blockUpperAbove(Boolean.TRUE.equals(entity.getBlockUpperAbove()))
                .gapBeforeMm(entity.getGapBeforeMm() != null ? entity.getGapBeforeMm() : 0)
                .cabinetSide(entity.getCabinetSide())
                .widthMm(entity.getWidthMm())
                .heightMm(entity.getHeightMm())
                .depthMm(entity.getDepthMm())
                .boxMaterialCode(entity.getBoxMaterialCode())
                .boxThicknessMm(entity.getBoxThicknessMm())
                .boxColorCode(entity.getBoxColorCode())
                .frontMaterialCode(entity.getFrontMaterialCode())
                .frontThicknessMm(entity.getFrontThicknessMm())
                .frontColorCode(entity.getFrontColorCode())
                .materialRequest(materialRequestFromEntity(entity))
                .materialPresetCode(null)
                .openingType(entity.getOpeningType())
                .frontMountingType(FrontMountingTypeEnum.OVERLAY)
                .boardsCost(entity.getBoardsCost())
                .componentsCost(entity.getComponentsCost())
                .jobsCost(entity.getJobsCost())
                .totalCost(entity.getTotalCost())
                .displayOrder(entity.getDisplayOrder());

        applySerializedConfiguration(builder, entity, defaultFillerWidthMm);

        return builder.build();
    }

    private void applySerializedConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            KitchenCabinetPlacementEntity entity,
            int defaultFillerWidthMm) {
        if (entity.getConfigurationJson() == null) {
            return;
        }
        try {
            ProjectCabinetRequest config = objectMapper.readValue(entity.getConfigurationJson(),
                    ProjectCabinetRequest.class);
            builder.cabinetType(resolveResponseCabinetType(entity.getCabinetType(), config));
            applyCommonConfiguration(builder, config, defaultFillerWidthMm);
            applyDrawerConfiguration(builder, config);
            applyCargoConfiguration(builder, config);
            applyPantryPassageConfiguration(builder, config);
            applyCornerConfiguration(builder, config);
            applySegmentsConfiguration(builder, config);
            applySinkConfiguration(builder, config);
            applyCooktopConfiguration(builder, config);
            applyHoodConfiguration(builder, config);
            applyDrainerConfiguration(builder, config);
            applyOvenConfiguration(builder, config);
            applyFridgeConfiguration(builder, config);
        } catch (JsonProcessingException e) {
            log.warn("Failed to deserialize cabinet config for entity {}", entity.getId(), e);
        }
    }

    /**
     * Legacy bridge for older saved projects that persisted lift-up as UPPER_ONE_DOOR + isLiftUp=true. Once loaded, the
     * frontend should now receive the dedicated UPPER_LIFT_UP type.
     */
    private KitchenCabinetTypeEnum resolveResponseCabinetType(
            KitchenCabinetTypeEnum persistedType,
            ProjectCabinetRequest config) {
        if (persistedType == KitchenCabinetTypeEnum.UPPER_ONE_DOOR && config.isLiftUp()) {
            return KitchenCabinetTypeEnum.UPPER_LIFT_UP;
        }
        return persistedType;
    }

    /**
     * Round-trip podnośnika klapy. Dla szafek lift-up brak zapisanego mechanizmu (starsze projekty, legacy
     * UPPER_ONE_DOOR + isLiftUp) traktujemy jak domyślny GAS_GTV. Dla pozostałych szafek null.
     */
    private LiftMechanismTypeEnum resolveResponseLiftMechanism(ProjectCabinetRequest config) {
        if (!config.isLiftUp()) {
            return null;
        }
        return config.getLiftMechanismType() != null
                ? config.getLiftMechanismType()
                : LiftMechanismTypeEnum.defaultMechanism();
    }

    private void applyCommonConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config,
            int defaultFillerWidthMm) {
        builder.cabinetId(config.getCabinetId());
        builder.name(config.getName());
        builder.shelfQuantity(config.getShelfQuantity());
        builder.bottomWreathOnFloor(config.isBottomWreathOnFloor());
        builder.frontMountingType(config.getFrontMountingType() != null
                ? config.getFrontMountingType()
                : FrontMountingTypeEnum.OVERLAY);
        builder.varnishedFront(config.isVarnishedFront());
        builder.materialRequest(config.getMaterialRequest());
        builder.materialPresetCode(config.getMaterialPresetCode());
        builder.liftUp(config.isLiftUp());
        builder.liftMechanismType(resolveResponseLiftMechanism(config));
        builder.allowThirdLiftMechanism(config.isAllowThirdLiftMechanism());
        builder.hfUpperFrontHeightMm(config.getHfUpperFrontHeightMm());
        builder.frontExtended(config.isFrontExtended());
        builder.distanceFromWallMm(config.getDistanceFromWallMm());
        builder.leftEnclosure(config.getLeftEnclosure());
        builder.rightEnclosure(config.getRightEnclosure());
        builder.enclosureLeftOuterWidthMm(enclosureCalculationService.calculateOuterWidthMm(
                config.getLeftEnclosure(), defaultFillerWidthMm));
        builder.enclosureRightOuterWidthMm(enclosureCalculationService.calculateOuterWidthMm(
                config.getRightEnclosure(), defaultFillerWidthMm));
    }

    private int defaultFillerWidthMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultFillerWidthMm() != null
                ? settings.getDefaultFillerWidthMm()
                : DEFAULT_FILLER_WIDTH_MM;
    }

    private MaterialRequest materialRequestFromEntity(KitchenCabinetPlacementEntity entity) {
        String frontMaterial = entity.getFrontMaterialCode() != null
                ? entity.getFrontMaterialCode()
                : entity.getBoxMaterialCode();
        Integer frontThickness = entity.getFrontThicknessMm() != null
                ? entity.getFrontThicknessMm()
                : entity.getBoxThicknessMm();
        String frontColor = entity.getFrontColorCode() != null
                ? entity.getFrontColorCode()
                : entity.getBoxColorCode();

        return MaterialRequest.builder()
                .boxMaterial(entity.getBoxMaterialCode())
                .boxBoardThickness(entity.getBoxThicknessMm())
                .boxColor(entity.getBoxColorCode())
                .boxVeneerColor(entity.getBoxColorCode())
                .frontMaterial(frontMaterial)
                .frontBoardThickness(frontThickness)
                .frontColor(frontColor)
                .frontVeneerColor(frontColor)
                .build();
    }

    private void applyDrawerConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        DrawerLayoutTypeEnum layout = null;
        if (config.getKitchenCabinetType() == KitchenCabinetTypeEnum.BASE_WITH_DRAWERS) {
            layout = resolveDrawerLayout(config);
            builder.drawerLayoutType(layout);
        }
        if (config.getDrawerRequest() == null) {
            return;
        }
        builder.drawerQuantity(config.getDrawerRequest().getDrawerQuantity());
        builder.drawerModel(config.getDrawerRequest().getDrawerModel() != null
                ? config.getDrawerRequest().getDrawerModel().name()
                : null);
        if (layout == DrawerLayoutTypeEnum.CUSTOM
                && config.getDrawerRequest().getDrawerFrontDetails() != null) {
            builder.drawerCustomHeightsMm(config.getDrawerRequest().getDrawerFrontDetails().stream()
                    .map(detail -> detail.getHeight())
                    .toList());
        }
    }

    /**
     * Starsze zapisy nie miały jawnego drawerLayoutType. Lista wysokości frontów oznaczała wtedy układ CUSTOM;
     * w przeciwnym razie zachowujemy historyczny układ EQUAL.
     */
    private DrawerLayoutTypeEnum resolveDrawerLayout(ProjectCabinetRequest config) {
        if (config.getDrawerLayoutType() != null) {
            return config.getDrawerLayoutType();
        }
        if (config.getDrawerRequest() != null
                && config.getDrawerRequest().getDrawerFrontDetails() != null
                && !config.getDrawerRequest().getDrawerFrontDetails().isEmpty()) {
            return DrawerLayoutTypeEnum.CUSTOM;
        }
        return DrawerLayoutTypeEnum.EQUAL;
    }

    private void applyCargoConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        CargoVariantEnum cargoVariant = config.getCargoVariant();
        if (cargoVariant != null) {
            builder.cargoVariant(cargoVariant.name());
        }
        if (config.getCargoBrand() != null) {
            builder.cargoBrand(config.getCargoBrand().name());
        } else if (cargoVariant == CargoVariantEnum.MECHANISM) {
            builder.cargoBrand(CargoBrandEnum.defaultBrand().name());
        }
        if (cargoVariant == CargoVariantEnum.MECHANISM && config.getDrawerRequest() == null) {
            builder.drawerQuantity(3);
        }
    }

    private void applyPantryPassageConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getPantryPassageFrontType() != null) {
            builder.pantryPassageFrontType(config.getPantryPassageFrontType().name());
        }
    }

    private void applyCornerConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getCornerRequest() == null) {
            return;
        }
        var corner = config.getCornerRequest();
        builder.cornerWidthA(corner.getWidthA());
        builder.cornerWidthB(corner.getWidthB());
        builder.cornerMechanism(corner.getMechanism() != null ? corner.getMechanism().name() : null);
        builder.cornerShelfQuantity(corner.getShelfQuantity());
        builder.isUpperCorner(corner.isUpperCabinet());
        builder.cornerOpeningType(corner.getCornerOpeningType() != null ? corner.getCornerOpeningType().name() : null);
        builder.cornerFrontUchylnyWidthMm(corner.getFrontUchylnyWidthMm());
        builder.magicCornerFrontOnHinges(corner.isMagicCornerFrontOnHinges());
        // Iter.1B [B11] — typ uchwytu (round-trip dla persystencji)
        builder.cornerHandleType(corner.getCornerHandleType() != null ? corner.getCornerHandleType().name() : null);
        // Iter.2 [B1] — split frontu ślepego (FS1+FS2)
        Integer fs1 = corner.getBlindPanelVisibleWidthMm();
        builder.blindPanelVisibleWidthMm(fs1);
        // FS1 = 0 is valid for PUSH_TO_OPEN, so split presence must round-trip without requiring a positive value.
        builder.blindPanelSplitEnabled(fs1 != null);
        // Iter.4 [A2 opcja C] — konstrukcja wieńca/półek (SPLIT_RECTANGLES / L_SHAPE_CNC)
        builder.wreathConstructionType(corner.getWreathConstructionType() != null
                ? corner.getWreathConstructionType().name() : null);
        // Faza 1 — parametry systemu Magic Corner / Le Mans (Type B) — round-trip dla persystencji
        builder.cornerHandedness(corner.getHandedness() != null ? corner.getHandedness().name() : null);
        builder.cornerOpeningAngleDeg(corner.getOpeningAngleDeg());
        builder.cornerFrontThicknessMm(corner.getFrontThicknessMm());
        builder.cornerSystemLine(corner.getSystemLine() != null ? corner.getSystemLine().name() : null);
    }

    private void applySegmentsConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getSegments() != null && !config.getSegments().isEmpty()) {
            builder.segments(config.getSegments());
        }
        if (config.getCascadeSegments() != null && !config.getCascadeSegments().isEmpty()) {
            builder.cascadeSegments(config.getCascadeSegments());
        }
    }

    private void applySinkConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getSinkFrontType() != null) {
            builder.sinkFrontType(config.getSinkFrontType().name());
        }
        builder.sinkApronEnabled(config.isSinkApronEnabled());
        builder.sinkApronHeightMm(config.getSinkApronHeightMm());
    }

    private void applyCooktopConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getCooktopType() != null) {
            builder.cooktopType(config.getCooktopType().name());
        }
        if (config.getCooktopFrontType() != null) {
            builder.cooktopFrontType(config.getCooktopFrontType().name());
        }
    }

    private void applyHoodConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getHoodFrontType() != null) {
            builder.hoodFrontType(config.getHoodFrontType().name());
        }
        builder.hoodScreenEnabled(config.isHoodScreenEnabled());
        builder.hoodScreenHeightMm(config.getHoodScreenHeightMm());
    }

    private void applyDrainerConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getKitchenCabinetType() != KitchenCabinetTypeEnum.UPPER_DRAINER) {
            return;
        }
        builder.drainerFrontType(config.getDrainerFrontType() != null
                ? config.getDrainerFrontType()
                : DrainerFrontTypeEnum.OPEN);
    }

    private void applyOvenConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getOvenHeightType() != null) {
            builder.ovenHeightType(config.getOvenHeightType().name());
        }
        if (config.getOvenLowerSectionType() != null) {
            builder.ovenLowerSectionType(config.getOvenLowerSectionType().name());
        }
        builder.ovenApronEnabled(config.isOvenApronEnabled());
        builder.ovenApronHeightMm(config.getOvenApronHeightMm());
    }

    private void applyFridgeConfiguration(
            CabinetPlacementResponse.CabinetPlacementResponseBuilder builder,
            ProjectCabinetRequest config) {
        if (config.getFridgeSectionType() != null) {
            builder.fridgeSectionType(config.getFridgeSectionType().name());
        }
        builder.lowerFrontHeightMm(config.getLowerFrontHeightMm());
        if (config.getFridgeFreestandingType() != null) {
            builder.fridgeFreestandingType(config.getFridgeFreestandingType().name());
        }
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
