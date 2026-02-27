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
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallDetailResponse;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Service for managing kitchen projects (CRUD operations). Handles persistence and retrieval of kitchen projects with
 * walls and cabinet placements.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KitchenProjectManagementService {

    private static final String PROJECT_NOT_FOUND_MSG = "Project not found: ";
    private final KitchenProjectRepository projectRepository;
    private final AppUserRepository userRepository;
    private final KitchenProjectService calculationService;
    private final PlacementValidator placementValidator;
    private final ObjectMapper objectMapper;

    /**
     * Creates a new kitchen project with calculation.
     */
    @Transactional
    public KitchenProjectDetailResponse createProject(CreateKitchenProjectRequest request, Long ownerId) {
        log.info("Creating kitchen project '{}' for user {}", request.getName(), ownerId);

        AppUserEntity owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new KitchenLayoutException("User not found: " + ownerId));

        // Validate all walls
        validateAllWalls(request.getWalls());

        // Create project entity with global settings
        KitchenProjectEntity project = KitchenProjectEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .status(ProjectStatusEnum.DRAFT)
                .plinthHeightMm(request.getPlinthHeightMm() != null ? request.getPlinthHeightMm() : 100)
                .countertopThicknessMm(request.getCountertopThicknessMm() != null ? request.getCountertopThicknessMm() : 38)
                .upperFillerHeightMm(request.getUpperFillerHeightMm() != null ? request.getUpperFillerHeightMm() : 100)
                .build();

        // Calculate and add walls
        BigDecimal totalBoardsCost = BigDecimal.ZERO;
        BigDecimal totalComponentsCost = BigDecimal.ZERO;
        BigDecimal totalJobsCost = BigDecimal.ZERO;

        for (ProjectWallRequest wallRequest : request.getWalls()) {
            KitchenWallEntity wall = createWallWithCabinets(wallRequest, project);
            project.addWall(wall);

            // Sum costs from all cabinets on this wall
            for (KitchenCabinetPlacementEntity cabinet : wall.getCabinetPlacements()) {
                totalBoardsCost = totalBoardsCost.add(nullSafe(cabinet.getBoardsCost()));
                totalComponentsCost = totalComponentsCost.add(nullSafe(cabinet.getComponentsCost()));
                totalJobsCost = totalJobsCost.add(nullSafe(cabinet.getJobsCost()));
            }
        }

        // Set aggregated costs
        project.setTotalBoardsCost(totalBoardsCost);
        project.setTotalComponentsCost(totalComponentsCost);
        project.setTotalJobsCost(totalJobsCost);
        project.setTotalCost(totalBoardsCost.add(totalComponentsCost).add(totalJobsCost));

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
    public KitchenProjectDetailResponse getProjectById(Long projectId) {
        log.debug("Fetching project {}", projectId);
        KitchenProjectEntity project = projectRepository.findByIdWithWallsAndCabinets(projectId)
                .orElseThrow(() -> new KitchenLayoutException(PROJECT_NOT_FOUND_MSG + projectId));
        return mapToDetailResponse(project);
    }

    /**
     * Updates an existing project.
     */
    @Transactional
    public KitchenProjectDetailResponse updateProject(Long projectId, UpdateKitchenProjectRequest request,
            Long ownerId) {
        log.info("Updating kitchen project {} for user {}", projectId, ownerId);

        KitchenProjectEntity project = projectRepository.findByIdWithWallsAndCabinets(projectId)
                .orElseThrow(() -> new KitchenLayoutException(PROJECT_NOT_FOUND_MSG + projectId));

        // Verify ownership
        if (!project.getOwner().getId().equals(ownerId)) {
            throw new KitchenLayoutException("Access denied: you don't own this project");
        }

        // Validate all walls
        validateAllWalls(request.getWalls());

        // Update basic info
        project.setName(request.getName());
        project.setDescription(request.getDescription());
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

        // Clear existing walls
        project.getWalls().clear();

        // Recalculate and add new walls
        BigDecimal totalBoardsCost = BigDecimal.ZERO;
        BigDecimal totalComponentsCost = BigDecimal.ZERO;
        BigDecimal totalJobsCost = BigDecimal.ZERO;

        for (ProjectWallRequest wallRequest : request.getWalls()) {
            KitchenWallEntity wall = createWallWithCabinets(wallRequest, project);
            project.addWall(wall);

            for (KitchenCabinetPlacementEntity cabinet : wall.getCabinetPlacements()) {
                totalBoardsCost = totalBoardsCost.add(nullSafe(cabinet.getBoardsCost()));
                totalComponentsCost = totalComponentsCost.add(nullSafe(cabinet.getComponentsCost()));
                totalJobsCost = totalJobsCost.add(nullSafe(cabinet.getJobsCost()));
            }
        }

        // Update costs
        project.setTotalBoardsCost(totalBoardsCost);
        project.setTotalComponentsCost(totalComponentsCost);
        project.setTotalJobsCost(totalJobsCost);
        project.setTotalCost(totalBoardsCost.add(totalComponentsCost).add(totalJobsCost));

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

        KitchenProjectEntity project = projectRepository.findById(projectId)
                .orElseThrow(() -> new KitchenLayoutException(PROJECT_NOT_FOUND_MSG + projectId));

        if (!project.getOwner().getId().equals(ownerId)) {
            throw new KitchenLayoutException("Access denied: you don't own this project");
        }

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

        KitchenProjectEntity project = projectRepository.findByIdWithWallsAndCabinets(projectId)
                .orElseThrow(() -> new KitchenLayoutException(PROJECT_NOT_FOUND_MSG + projectId));

        // Verify ownership
        if (!project.getOwner().getId().equals(ownerId)) {
            throw new KitchenLayoutException("Access denied: you don't own this project");
        }

        // Delegate to domain method (validates transition + sets timestamp)
        project.changeStatus(newStatus);

        KitchenProjectEntity saved = projectRepository.save(project);
        log.info("Changed status of project {} from {} to {}", projectId, project.getStatus(), newStatus);

        return mapToDetailResponse(saved);
    }

    // ============ Private helpers ============

    private void validateAllWalls(List<ProjectWallRequest> walls) {
        for (ProjectWallRequest wall : walls) {
            if (wall.getCabinets() != null && !wall.getCabinets().isEmpty()) {
                // Validate placements on this wall
                placementValidator.validateForWall(
                        wall.getWallType(),
                        wall.getWidthMm(),
                        wall.getHeightMm(),
                        wall.getCabinets()
                );
            }
        }
    }

    private KitchenWallEntity createWallWithCabinets(ProjectWallRequest wallRequest, KitchenProjectEntity project) {
        KitchenWallEntity wall = KitchenWallEntity.builder()
                .wallType(wallRequest.getWallType())
                .widthMm(wallRequest.getWidthMm())
                .heightMm(wallRequest.getHeightMm())
                .build();

        BigDecimal wallCost = BigDecimal.ZERO;

        if (wallRequest.getCabinets() != null) {
            int displayOrder = 0;
            for (ProjectCabinetRequest cabinetRequest : wallRequest.getCabinets()) {
                // Calculate cabinet costs
                CabinetSummary summary = calculationService.calculateSingleCabinetPublic(cabinetRequest);

                // Create placement entity
                KitchenCabinetPlacementEntity placement = mapToPlacementEntity(cabinetRequest, summary, displayOrder++);
                wall.addCabinetPlacement(placement);

                wallCost = wallCost.add(nullSafe(summary.getTotalCost()));
            }
        }

        wall.setWallCost(wallCost);
        return wall;
    }

    private KitchenCabinetPlacementEntity mapToPlacementEntity(
            ProjectCabinetRequest request, CabinetSummary summary, int displayOrder) {

        return KitchenCabinetPlacementEntity.builder()
                .positionX(request.getPositionX())
                .positionY(request.getPositionY())
                .positioningMode(request.getPositioningMode())
                .gapFromCountertopMm(request.getGapFromCountertopMm())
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
        List<WallDetailResponse> walls = entity.getWalls().stream()
                .map(this::mapToWallResponse)
                .toList();

        return KitchenProjectDetailResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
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

    private WallDetailResponse mapToWallResponse(KitchenWallEntity entity) {
        List<CabinetPlacementResponse> cabinets = entity.getCabinetPlacements().stream()
                .map(this::mapToCabinetResponse)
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
                .cabinets(cabinets)
                .cabinetCount(cabinets.size())
                .usedWidthMm(usedWidth)
                .remainingWidthMm(entity.getWidthMm() - usedWidth)
                .build();
    }

    private CabinetPlacementResponse mapToCabinetResponse(KitchenCabinetPlacementEntity entity) {
        // Deserialize configuration JSON to extract additional fields
        Integer drawerQuantity = null;
        String drawerModel = null;
        Integer shelfQuantity = null;
        Integer cornerWidthA = null;
        Integer cornerWidthB = null;
        String cornerMechanism = null;
        Integer cornerShelfQuantity = null;
        Boolean isUpperCorner = null;
        List<pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest> segments = null;

        if (entity.getConfigurationJson() != null) {
            try {
                ProjectCabinetRequest config = objectMapper.readValue(
                        entity.getConfigurationJson(), ProjectCabinetRequest.class);

                // Drawer configuration
                if (config.getDrawerRequest() != null) {
                    drawerQuantity = config.getDrawerRequest().getDrawerQuantity();
                    drawerModel = config.getDrawerRequest().getDrawerModel() != null
                            ? config.getDrawerRequest().getDrawerModel().name() : null;
                }
                shelfQuantity = config.getShelfQuantity();

                // Corner cabinet configuration
                if (config.getCornerRequest() != null) {
                    cornerWidthA = config.getCornerRequest().getWidthA();
                    cornerWidthB = config.getCornerRequest().getWidthB();
                    cornerMechanism = config.getCornerRequest().getMechanism() != null
                            ? config.getCornerRequest().getMechanism().name() : null;
                    cornerShelfQuantity = config.getCornerRequest().getShelfQuantity();
                    isUpperCorner = config.getCornerRequest().isUpperCabinet();
                }

                // Tall cabinet segments
                if (config.getSegments() != null && !config.getSegments().isEmpty()) {
                    segments = config.getSegments();
                }
            } catch (JsonProcessingException e) {
                log.warn("Failed to deserialize cabinet config for entity {}", entity.getId(), e);
            }
        }

        return CabinetPlacementResponse.builder()
                .id(entity.getId())
                .cabinetType(entity.getCabinetType())
                .positionX(entity.getPositionX())
                .positionY(entity.getPositionY())
                .widthMm(entity.getWidthMm())
                .heightMm(entity.getHeightMm())
                .depthMm(entity.getDepthMm())
                .boxMaterialCode(entity.getBoxMaterialCode())
                .boxThicknessMm(entity.getBoxThicknessMm())
                .boxColorCode(entity.getBoxColorCode())
                .frontMaterialCode(entity.getFrontMaterialCode())
                .frontThicknessMm(entity.getFrontThicknessMm())
                .frontColorCode(entity.getFrontColorCode())
                .openingType(entity.getOpeningType())
                .drawerQuantity(drawerQuantity)
                .drawerModel(drawerModel)
                .shelfQuantity(shelfQuantity)
                .cornerWidthA(cornerWidthA)
                .cornerWidthB(cornerWidthB)
                .cornerMechanism(cornerMechanism)
                .cornerShelfQuantity(cornerShelfQuantity)
                .isUpperCorner(isUpperCorner)
                .segments(segments)
                .boardsCost(entity.getBoardsCost())
                .componentsCost(entity.getComponentsCost())
                .jobsCost(entity.getJobsCost())
                .totalCost(entity.getTotalCost())
                .displayOrder(entity.getDisplayOrder())
                .build();
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
