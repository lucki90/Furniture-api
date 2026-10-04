package pl.lucki.furniture_api.kitchen.domain.project;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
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
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

/**
 * Odpowiedzi API z utrwalonego projektu: projekt, ściany (z dodatkami w JSON) i szafki (konfiguracja w
 * {@code configuration_json}). Jedno miejsce zgodności starszych zapisów — korzystają z niego zarządzanie
 * projektami, a w Fazie 19 także wersje projektu i presety szafek.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProjectResponseMapper {

    private static final int DEFAULT_FILLER_WIDTH_MM = 50;
    private static final int DEFAULT_COUNTERTOP_DEPTH_MM = 600;
    private final ObjectMapper objectMapper;
    private final EnclosureCalculationService enclosureCalculationService;
    private final UserSettingsService userSettingsService;

    public KitchenProjectListResponse toListResponse(KitchenProjectEntity entity) {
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

    /**
     * Szafki spoza projektu (presety) w kształcie szafki projektu — ten sam odczyt {@code configuration_json} co dla
     * zapisanych projektów.
     */
    public List<CabinetPlacementResponse> toCabinetResponses(List<KitchenCabinetPlacementEntity> cabinets) {
        int defaultFillerWidthMm = defaultFillerWidthMm(userSettingsService.getSettings());
        return cabinets.stream()
                .map(cabinet -> mapToCabinetResponse(cabinet, defaultFillerWidthMm))
                .toList();
    }

    public KitchenProjectDetailResponse toDetailResponse(KitchenProjectEntity entity) {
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

    /** Nadpisanie słoja zapisane w projekcie; puste pola oznaczają ustawienia użytkownika. */
    private static GrainDirections projectGrainDirections(KitchenProjectEntity project) {
        return new GrainDirections(
                project.getFrontGrainDirection(),
                project.getSideGrainDirection(),
                project.getPanelGrainDirection());
    }
}
