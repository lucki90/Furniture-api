package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Wspólne dane testów geometrii narożnika. Przypadki wzorcowe G1–G8 mają te same nazwy i wartości w specach frontendu
 * ({@code service/corner-layout/corner-golden-cases.spec.ts}) — patrz {@code _docs/plan-narozniki-cross-wall.md}.
 */
final class CornerFixtures {

    /**
     * Front 18 mm, luz narożny i blenda obudowy 50 mm.
     */
    static final CornerGeometrySettings SETTINGS = new CornerGeometrySettings(18, 50, 50, 30);

    private CornerFixtures() {
    }

    static ProjectWallRequest wall(WallTypeEnum type, int widthMm, ProjectCabinetRequest... cabinets) {
        return ProjectWallRequest.builder()
                .wallType(type)
                .widthMm(widthMm)
                .heightMm(2600)
                .cabinets(List.of(cabinets))
                .build();
    }

    static ProjectCabinetRequest base(String id, int positionX, int width) {
        return cabinet(id, KitchenCabinetTypeEnum.BASE_ONE_DOOR, positionX, 100, width, 720, 560);
    }

    static ProjectCabinetRequest upper(String id, int positionX, int width) {
        return cabinet(id, KitchenCabinetTypeEnum.UPPER_ONE_DOOR, positionX, 1800, width, 720, 320);
    }

    static ProjectCabinetRequest tall(String id, int positionX, int width) {
        return cabinet(id, KitchenCabinetTypeEnum.TALL_CABINET, positionX, 100, width, 2100, 560);
    }

    static ProjectCabinetRequest lCorner(String id, int positionX, int widthA, int widthB) {
        ProjectCabinetRequest corner = cabinet(id, KitchenCabinetTypeEnum.CORNER_CABINET, positionX, 100, widthA, 720, 510);
        corner.setCornerRequest(CornerCabinetRequest.builder()
                .widthA(widthA)
                .widthB(widthB)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .build());
        return corner;
    }

    static ProjectCabinetRequest blindCorner(String id, int positionX, int width, Integer openingFrontMm) {
        ProjectCabinetRequest corner = cabinet(id, KitchenCabinetTypeEnum.CORNER_CABINET, positionX, 100, width, 720, 510);
        corner.setCornerRequest(CornerCabinetRequest.builder()
                .widthA(width)
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .frontUchylnyWidthMm(openingFrontMm)
                .cornerHandleType(CornerHandleTypeEnum.SCREWED)
                .build());
        return corner;
    }

    static ProjectCabinetRequest upperBlindCorner(String id, int positionX, int width, Integer openingFrontMm) {
        ProjectCabinetRequest corner = cabinet(id, KitchenCabinetTypeEnum.CORNER_CABINET, positionX, 1800, width, 720, 320);
        corner.setCornerRequest(CornerCabinetRequest.builder()
                .widthA(width)
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .upperCabinet(true)
                .frontUchylnyWidthMm(openingFrontMm)
                .cornerHandleType(CornerHandleTypeEnum.SCREWED)
                .build());
        return corner;
    }

    static ProjectCabinetRequest cabinet(String id, KitchenCabinetTypeEnum type, int positionX, int positionY,
            int width, int height, int depth) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(type)
                .positionX(positionX)
                .positionY(positionY)
                .width(width)
                .height(height)
                .depth(depth)
                .build();
    }
}
