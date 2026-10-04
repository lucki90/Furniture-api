package pl.lucki.furniture_api.kitchen.domain.project;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

/**
 * Szafka z kontraktu projektu ({@link ProjectCabinetRequest}) jako request kalkulacji pojedynczej szafki.
 * Wspólne dla kalkulacji projektu, presetów szafek i przeliczania listy szafek.
 */
public final class ProjectCabinetRequestMapper {

    private ProjectCabinetRequestMapper() {
    }

    /**
     * @param attachedPlinthHeightMm  wysokość cokołu ściany (tylko przejście spiżarniowe ma cokół w szafce)
     * @param attachedPlinthSetbackMm cofnięcie cokołu ściany
     */
    public static CabinetRequest toCabinetRequest(
            ProjectCabinetRequest pcr,
            UserDimensionSettings dimensionSettings,
            int attachedPlinthHeightMm,
            int attachedPlinthSetbackMm) {
        return CabinetRequest.builder()
                .kitchenCabinetType(pcr.getKitchenCabinetType())
                .openingType(pcr.getOpeningType())
                .frontType(resolveProjectFrontType(pcr))
                .frontMountingType(pcr.getFrontMountingType())
                .height(pcr.getHeight())
                .width(pcr.getWidth())
                .depth(pcr.getDepth())
                .shelfQuantity(pcr.getShelfQuantity())
                .varnishedFront(pcr.isVarnishedFront())
                .materialRequest(pcr.getMaterialRequest())
                .drawerRequest(pcr.getDrawerRequest())
                .drawerLayoutType(pcr.getDrawerLayoutType())
                .cargoVariant(pcr.getCargoVariant())
                .cargoBrand(pcr.getCargoBrand())
                .segments(pcr.getSegments())
                .cornerRequest(pcr.getCornerRequest())
                .bottomWreathOnFloor(pcr.isBottomWreathOnFloor())
                .sinkFrontType(pcr.getSinkFrontType())
                .sinkApronEnabled(pcr.isSinkApronEnabled())
                .sinkApronHeightMm(pcr.getSinkApronHeightMm())
                .cooktopType(pcr.getCooktopType())
                .cooktopFrontType(pcr.getCooktopFrontType())
                .hoodFrontType(pcr.getHoodFrontType())
                .hoodScreenEnabled(pcr.isHoodScreenEnabled())
                .hoodScreenHeightMm(pcr.getHoodScreenHeightMm())
                .drainerFrontType(pcr.getDrainerFrontType())
                .ovenHeightType(pcr.getOvenHeightType())
                .ovenLowerSectionType(pcr.getOvenLowerSectionType())
                .ovenApronEnabled(pcr.isOvenApronEnabled())
                .ovenApronHeightMm(pcr.getOvenApronHeightMm())
                .fridgeSectionType(pcr.getFridgeSectionType())
                .lowerFrontHeightMm(pcr.getLowerFrontHeightMm())
                .fridgeFreestandingType(pcr.getFridgeFreestandingType())
                .liftUp(pcr.isLiftUp())
                .liftMechanismType(pcr.getLiftMechanismType())
                .allowThirdLiftMechanism(pcr.isAllowThirdLiftMechanism())
                .hfUpperFrontHeightMm(pcr.getHfUpperFrontHeightMm())
                .isFrontExtended(pcr.isFrontExtended())
                .cascadeSegments(pcr.getCascadeSegments())
                .attachedPlinthHeightMm(resolveAttachedPlinthHeightMm(
                        pcr.getKitchenCabinetType(),
                        attachedPlinthHeightMm))
                .attachedPlinthSetbackMm(resolveAttachedPlinthSetbackMm(
                        pcr.getKitchenCabinetType(),
                        attachedPlinthHeightMm,
                        attachedPlinthSetbackMm))
                .dimensionSettings(dimensionSettings)
                .build();
    }

    private static FrontTypeEnum resolveProjectFrontType(ProjectCabinetRequest request) {
        if (request.getKitchenCabinetType() != KitchenCabinetTypeEnum.PANTRY_PASSAGE) {
            return null;
        }
        return request.getPantryPassageFrontType() != null
                ? request.getPantryPassageFrontType()
                : FrontTypeEnum.TWO_DOORS;
    }

    private static Integer resolveAttachedPlinthHeightMm(KitchenCabinetTypeEnum cabinetType, int heightMm) {
        return cabinetType == KitchenCabinetTypeEnum.PANTRY_PASSAGE ? heightMm : null;
    }

    private static Integer resolveAttachedPlinthSetbackMm(
            KitchenCabinetTypeEnum cabinetType,
            int attachedPlinthHeightMm,
            int setbackMm) {
        if (cabinetType != KitchenCabinetTypeEnum.PANTRY_PASSAGE) {
            return null;
        }
        return attachedPlinthHeightMm > 0 ? setbackMm : 0;
    }
}
