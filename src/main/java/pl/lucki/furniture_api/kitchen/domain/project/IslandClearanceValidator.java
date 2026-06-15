package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;

@Component
public class IslandClearanceValidator {

    static final int MIN_CLEARANCE_MM = 1067;
    private static final int DEFAULT_ONE_SIDED_DEPTH_MM = 600;
    private static final int DEFAULT_TWO_SIDED_DEPTH_MM = 900;

    public List<String> collectWarnings(Integer roomWidthMm, Integer roomDepthMm, ProjectWallRequest wallRequest) {
        if (roomWidthMm == null || roomDepthMm == null || wallRequest == null
                || wallRequest.getWallType() != WallTypeEnum.ISLAND) {
            return List.of();
        }

        int islandWidthMm = wallRequest.getWidthMm();
        int islandDepthMm = effectiveIslandDepth(wallRequest);
        IslandAdjacentSideEnum adjacent = wallRequest.getAdjacentToWall() != null
                ? wallRequest.getAdjacentToWall()
                : IslandAdjacentSideEnum.NONE;

        int clearanceX = switch (adjacent) {
            case LEFT, RIGHT -> roomWidthMm - islandWidthMm;
            default -> (roomWidthMm - islandWidthMm) / 2;
        };
        int clearanceY = adjacent == IslandAdjacentSideEnum.BACK
                ? roomDepthMm - islandDepthMm
                : (roomDepthMm - islandDepthMm) / 2;

        if (clearanceX < MIN_CLEARANCE_MM || clearanceY < MIN_CLEARANCE_MM) {
            return List.of("warning.island.clearance.insufficient");
        }
        return List.of();
    }

    private int effectiveIslandDepth(ProjectWallRequest wallRequest) {
        if (wallRequest.getIslandDepthMm() != null) {
            return wallRequest.getIslandDepthMm();
        }
        boolean hasBackCabinets = wallRequest.getCabinets() != null
                && wallRequest.getCabinets().stream()
                .anyMatch(c -> c.getCabinetSide() == CabinetSideEnum.BACK);
        return hasBackCabinets ? DEFAULT_TWO_SIDED_DEPTH_MM : DEFAULT_ONE_SIDED_DEPTH_MM;
    }
}
