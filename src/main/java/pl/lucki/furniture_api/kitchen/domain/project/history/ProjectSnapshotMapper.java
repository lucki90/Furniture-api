package pl.lucki.furniture_api.kitchen.domain.project.history;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot.CabinetSnapshot;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectSnapshot.WallSnapshot;

/**
 * Migawka projektu z utrwalonych encji. Szafki w kolejności {@code displayOrder}, żeby porównanie wersji nie zależało
 * od kolejności odczytu z bazy.
 */
public final class ProjectSnapshotMapper {

    private ProjectSnapshotMapper() {
    }

    public static ProjectSnapshot toSnapshot(KitchenProjectEntity project) {
        List<WallSnapshot> walls = project.getWalls().stream()
                .map(ProjectSnapshotMapper::toWallSnapshot)
                .toList();
        return new ProjectSnapshot(
                ProjectSnapshot.SCHEMA_VERSION,
                project.getName(),
                project.getDescription(),
                project.getClientName(),
                project.getClientPhone(),
                project.getClientEmail(),
                project.getPlinthHeightMm(),
                project.getCountertopThicknessMm(),
                project.getUpperFillerHeightMm(),
                project.getRoomWidthMm(),
                project.getRoomDepthMm(),
                project.getFrontGrainDirection(),
                project.getSideGrainDirection(),
                project.getPanelGrainDirection(),
                project.getTotalCost(),
                project.getTotalBoardsCost(),
                project.getTotalComponentsCost(),
                project.getTotalJobsCost(),
                project.getExtraCostItems() != null ? new ArrayList<>(project.getExtraCostItems()) : List.of(),
                walls);
    }

    /**
     * Encje projektu (bez identyfikatora, właściciela, statusu i wersji) z migawki — do odczytu wersji przez mapper
     * odpowiedzi i do klonowania.
     */
    public static KitchenProjectEntity toEntity(ProjectSnapshot snapshot) {
        KitchenProjectEntity project = KitchenProjectEntity.builder()
                .name(snapshot.name())
                .description(snapshot.description())
                .clientName(snapshot.clientName())
                .clientPhone(snapshot.clientPhone())
                .clientEmail(snapshot.clientEmail())
                .plinthHeightMm(snapshot.plinthHeightMm())
                .countertopThicknessMm(snapshot.countertopThicknessMm())
                .upperFillerHeightMm(snapshot.upperFillerHeightMm())
                .roomWidthMm(snapshot.roomWidthMm())
                .roomDepthMm(snapshot.roomDepthMm())
                .frontGrainDirection(snapshot.frontGrainDirection())
                .sideGrainDirection(snapshot.sideGrainDirection())
                .panelGrainDirection(snapshot.panelGrainDirection())
                .totalCost(snapshot.totalCost())
                .totalBoardsCost(snapshot.totalBoardsCost())
                .totalComponentsCost(snapshot.totalComponentsCost())
                .totalJobsCost(snapshot.totalJobsCost())
                .extraCostItems(snapshot.extraCostItems() != null
                        ? new ArrayList<>(snapshot.extraCostItems()) : new ArrayList<>())
                .build();
        if (snapshot.walls() != null) {
            snapshot.walls().forEach(wall -> project.addWall(toWallEntity(wall)));
        }
        return project;
    }

    private static KitchenWallEntity toWallEntity(WallSnapshot snapshot) {
        KitchenWallEntity wall = KitchenWallEntity.builder()
                .wallType(snapshot.wallType())
                .widthMm(snapshot.widthMm())
                .heightMm(snapshot.heightMm())
                .wallCost(snapshot.wallCost())
                .islandDepthMm(snapshot.islandDepthMm())
                .adjacentToWall(snapshot.adjacentToWall())
                .leftSidePanelEnabled(Boolean.TRUE.equals(snapshot.leftSidePanelEnabled()))
                .rightSidePanelEnabled(Boolean.TRUE.equals(snapshot.rightSidePanelEnabled()))
                .backBlendaEnabled(Boolean.TRUE.equals(snapshot.backBlendaEnabled()))
                .plinthConfigJson(snapshot.plinthConfigJson())
                .countertopConfigJson(snapshot.countertopConfigJson())
                .build();
        snapshot.cabinets().forEach(cabinet -> wall.addCabinetPlacement(toCabinetEntity(cabinet)));
        return wall;
    }

    private static KitchenCabinetPlacementEntity toCabinetEntity(CabinetSnapshot snapshot) {
        return KitchenCabinetPlacementEntity.builder()
                .positionX(snapshot.positionX())
                .positionY(snapshot.positionY())
                .cabinetType(snapshot.cabinetType())
                .widthMm(snapshot.widthMm())
                .heightMm(snapshot.heightMm())
                .depthMm(snapshot.depthMm())
                .boxMaterialCode(snapshot.boxMaterialCode())
                .boxThicknessMm(snapshot.boxThicknessMm())
                .boxColorCode(snapshot.boxColorCode())
                .frontMaterialCode(snapshot.frontMaterialCode())
                .frontThicknessMm(snapshot.frontThicknessMm())
                .frontColorCode(snapshot.frontColorCode())
                .configurationJson(snapshot.configurationJson())
                .openingType(snapshot.openingType())
                .boardsCost(snapshot.boardsCost())
                .componentsCost(snapshot.componentsCost())
                .jobsCost(snapshot.jobsCost())
                .totalCost(snapshot.totalCost())
                .positioningMode(snapshot.positioningMode())
                .gapFromCountertopMm(snapshot.gapFromCountertopMm())
                .gapFromAnchorMm(snapshot.gapFromAnchorMm())
                .blockUpperAbove(Boolean.TRUE.equals(snapshot.blockUpperAbove()))
                .gapBeforeMm(snapshot.gapBeforeMm() != null ? snapshot.gapBeforeMm() : 0)
                .cabinetSide(snapshot.cabinetSide() != null ? snapshot.cabinetSide() : CabinetSideEnum.FRONT)
                .displayOrder(snapshot.displayOrder() != null ? snapshot.displayOrder() : 0)
                .build();
    }

    private static WallSnapshot toWallSnapshot(KitchenWallEntity wall) {
        List<CabinetSnapshot> cabinets = wall.getCabinetPlacements().stream()
                .sorted(Comparator.comparing(cabinet -> cabinet.getDisplayOrder() != null ? cabinet.getDisplayOrder() : 0))
                .map(ProjectSnapshotMapper::toCabinetSnapshot)
                .toList();
        return new WallSnapshot(
                wall.getWallType(),
                wall.getWidthMm(),
                wall.getHeightMm(),
                wall.getWallCost(),
                wall.getIslandDepthMm(),
                wall.getAdjacentToWall(),
                wall.getLeftSidePanelEnabled(),
                wall.getRightSidePanelEnabled(),
                wall.getBackBlendaEnabled(),
                wall.getPlinthConfigJson(),
                wall.getCountertopConfigJson(),
                cabinets);
    }

    private static CabinetSnapshot toCabinetSnapshot(KitchenCabinetPlacementEntity cabinet) {
        return new CabinetSnapshot(
                cabinet.getPositionX(),
                cabinet.getPositionY(),
                cabinet.getCabinetType(),
                cabinet.getWidthMm(),
                cabinet.getHeightMm(),
                cabinet.getDepthMm(),
                cabinet.getBoxMaterialCode(),
                cabinet.getBoxThicknessMm(),
                cabinet.getBoxColorCode(),
                cabinet.getFrontMaterialCode(),
                cabinet.getFrontThicknessMm(),
                cabinet.getFrontColorCode(),
                cabinet.getConfigurationJson(),
                cabinet.getOpeningType(),
                cabinet.getBoardsCost(),
                cabinet.getComponentsCost(),
                cabinet.getJobsCost(),
                cabinet.getTotalCost(),
                cabinet.getPositioningMode(),
                cabinet.getGapFromCountertopMm(),
                cabinet.getGapFromAnchorMm(),
                cabinet.getBlockUpperAbove(),
                cabinet.getGapBeforeMm(),
                cabinet.getCabinetSide(),
                cabinet.getDisplayOrder());
    }
}
