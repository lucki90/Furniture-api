package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureOuterWidth;

/**
 * Buduje rzuty szafek obu ścian narożnika w lokalnym układzie narożnika.
 *
 * <p>Szafka ściany A zajmuje {@code u ∈ [bliższa, dalsza krawędź]} i {@code v ∈ [0, zasięg]}; szafka ściany B —
 * odwrotnie. Odcinek wzdłuż ściany obejmuje obudowy boczne. Szafka L (typ A) stojąca w narożniku ma dodatkowe ramię
 * wzdłuż sąsiedniej ściany o długości {@code widthB}.</p>
 *
 * <p>Pozycje pochodzą z requestu ({@code positionX}); backend ich nie przelicza. Spójne z frontendem:
 * {@code buildCornerFootprints()} w {@code service/corner-layout/corner-footprint.builder.ts}.</p>
 */
@Component
public class CornerFootprintFactory {

    public List<CornerFootprint> footprints(
            WallCorner corner,
            List<ProjectWallRequest> walls,
            CornerLevel level,
            CornerGeometrySettings settings) {
        List<CornerFootprint> footprints = new ArrayList<>();
        footprints.addAll(wallFootprints(walls, corner.wallIndexA(), corner.endA(), true, level, settings));
        footprints.addAll(wallFootprints(walls, corner.wallIndexB(), corner.endB(), false, level, settings));
        return footprints;
    }

    private List<CornerFootprint> wallFootprints(
            List<ProjectWallRequest> walls,
            int wallIndex,
            WallEnd wallEnd,
            boolean alongU,
            CornerLevel level,
            CornerGeometrySettings settings) {
        ProjectWallRequest wall = walls.get(wallIndex);
        if (wall.getCabinets() == null) {
            return List.of();
        }
        return wall.getCabinets().stream()
                .filter(cabinet -> level.contains(KitchenCabinetZoneResolver.resolve(cabinet)))
                .map(cabinet -> footprint(wall, wallIndex, wallEnd, alongU, cabinet, level, settings))
                .toList();
    }

    private CornerFootprint footprint(
            ProjectWallRequest wall,
            int wallIndex,
            WallEnd wallEnd,
            boolean alongU,
            ProjectCabinetRequest cabinet,
            CornerLevel level,
            CornerGeometrySettings settings) {
        int startMm = startWithEnclosureMm(cabinet, settings);
        int endMm = endWithEnclosureMm(cabinet, settings);
        int nearEdgeMm = wallEnd == WallEnd.START ? startMm : wall.getWidthMm() - endMm;
        int farEdgeMm = wallEnd == WallEnd.START ? endMm : wall.getWidthMm() - startMm;
        int reachMm = CornerReachResolver.reachMm(cabinet, settings);

        List<CornerRect> rects = new ArrayList<>();
        rects.add(rect(alongU, nearEdgeMm, farEdgeMm, 0, reachMm));
        Integer armLengthMm = partnerWallArmLengthMm(cabinet);
        if (armLengthMm != null && nearEdgeMm < reachMm) {
            rects.add(rect(alongU, nearEdgeMm, nearEdgeMm + reachMm, 0, armLengthMm));
        }
        return new CornerFootprint(wallIndex, wall.getWallType(), wallEnd, cabinet, level,
                nearEdgeMm, farEdgeMm, reachMm, rects);
    }

    /**
     * Lewa krawędź szafki na jej ścianie razem z lewą obudową.
     */
    static int startWithEnclosureMm(ProjectCabinetRequest cabinet, CornerGeometrySettings settings) {
        return cabinet.getPositionX()
                - EnclosureOuterWidth.outerWidthMm(cabinet.getLeftEnclosure(), settings.enclosureFillerWidthMm());
    }

    /**
     * Prawa krawędź szafki na jej ścianie razem z prawą obudową.
     */
    static int endWithEnclosureMm(ProjectCabinetRequest cabinet, CornerGeometrySettings settings) {
        return cabinet.getPositionX() + cabinet.getWidth()
                + EnclosureOuterWidth.outerWidthMm(cabinet.getRightEnclosure(), settings.enclosureFillerWidthMm());
    }

    /**
     * Długość ramienia szafki L wzdłuż sąsiedniej ściany ({@code widthB}); {@code null} dla pozostałych szafek.
     */
    private static Integer partnerWallArmLengthMm(ProjectCabinetRequest cabinet) {
        CornerCabinetRequest cornerRequest = cabinet.getCornerRequest();
        if (cornerRequest == null || cornerRequest.getMechanism() == null
                || cornerRequest.getMechanism().isBlindType()
                || cornerRequest.getWidthB() == null || cornerRequest.getWidthB() <= 0) {
            return null;
        }
        return cornerRequest.getWidthB();
    }

    /**
     * Prostokąt z osi własnej ściany ({@code along}) i osi w głąb pomieszczenia ({@code depth}).
     */
    private static CornerRect rect(boolean alongU, int alongMin, int alongMax, int depthMin, int depthMax) {
        return alongU
                ? new CornerRect(alongMin, alongMax, depthMin, depthMax)
                : new CornerRect(depthMin, depthMax, alongMin, alongMax);
    }
}
