package pl.lucki.furniture_api.kitchen.domain.preset;

import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;

final class CabinetPresetFixtures {

    private CabinetPresetFixtures() {
    }

    /** Szafka z szufladami tak, jak przychodzi z projektu: z pozycją, materiałami i nazwą. */
    static ProjectCabinetRequest placedDrawerCabinet() {
        return ProjectCabinetRequest.builder()
                .cabinetId("cab-7")
                .name("Szuflady przy zlewie")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS)
                .openingType(OpeningModelEnum.HANDLE)
                .width(800)
                .height(720)
                .depth(500)
                .positionX(1200)
                .positionY(100)
                .positioningMode(PositioningMode.RELATIVE_TO_CEILING)
                .gapFromCountertopMm(500)
                .gapFromAnchorMm(10)
                .gapBeforeMm(20)
                .cabinetSide(CabinetSideEnum.FRONT)
                .blockUpperAbove(true)
                .varnishedFront(true)
                .materialPresetCode("WHITE_OAK")
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD").boxBoardThickness(18).boxColor("CASHMERE")
                        .frontMaterial("MDF").frontBoardThickness(18).frontColor("TERRACOTTA")
                        .build())
                .drawerLayoutType(DrawerLayoutTypeEnum.EQUAL)
                .drawerRequest(DrawerRequest.builder().drawerQuantity(4).build())
                .build();
    }
}
