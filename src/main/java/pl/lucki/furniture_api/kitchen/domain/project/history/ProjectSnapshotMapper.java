package pl.lucki.furniture_api.kitchen.domain.project.history;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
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
