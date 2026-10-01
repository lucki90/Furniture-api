package pl.lucki.furniture_api.kitchen.domain.project.corner;

import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Zasięg szafki w głąb pomieszczenia, liczony od ściany: głębokość korpusu i wystający front.
 *
 * <p>Front nie wystaje przed korpus dla frontu wpuszczanego ({@code INSET}), szafek otwartych i wolnostojącego AGD.
 * Spójne z frontendem: {@code cabinetReachMm()} w {@code service/corner-layout/corner-reach.ts}.</p>
 */
public final class CornerReachResolver {

    private CornerReachResolver() {
    }

    public static int reachMm(ProjectCabinetRequest cabinet, CornerGeometrySettings settings) {
        return cabinet.getDepth() + frontProtrusionMm(cabinet, settings);
    }

    public static int frontProtrusionMm(ProjectCabinetRequest cabinet, CornerGeometrySettings settings) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
        if (cabinet.getFrontMountingType() == FrontMountingTypeEnum.INSET || hasNoFront(type)) {
            return 0;
        }
        MaterialRequest material = cabinet.getMaterialRequest();
        if (material != null && material.getFrontBoardThickness() > 0) {
            return material.getFrontBoardThickness();
        }
        return settings.defaultFrontThicknessMm();
    }

    private static boolean hasNoFront(KitchenCabinetTypeEnum type) {
        return type == null
                || type == KitchenCabinetTypeEnum.BASE_OPEN
                || type == KitchenCabinetTypeEnum.UPPER_OPEN_SHELF
                || type.isFreestandingAppliance();
    }
}
