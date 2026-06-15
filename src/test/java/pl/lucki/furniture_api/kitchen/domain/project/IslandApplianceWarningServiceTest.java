package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@DisplayName("IslandApplianceWarningService")
class IslandApplianceWarningServiceTest {

    private final IslandApplianceWarningService service = new IslandApplianceWarningService();

    private static ProjectCabinetRequest cabinet(String id, KitchenCabinetTypeEnum type) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(type)
                .positionX(0)
                .positionY(0)
                .width(600)
                .height(720)
                .depth(560)
                .build();
    }

    @Test
    @DisplayName("Collects sink, cooktop and dishwasher warnings on island")
    void collectsApplianceWarningsForIsland() {
        ProjectWallRequest island = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(2400)
                .heightMm(1500)
                .cabinets(List.of(
                        cabinet("sink", KitchenCabinetTypeEnum.BASE_SINK),
                        cabinet("cooktop", KitchenCabinetTypeEnum.BASE_COOKTOP),
                        cabinet("dishwasher", KitchenCabinetTypeEnum.BASE_DISHWASHER)))
                .build();

        assertThat(service.collectWarnings(island)).containsExactly(
                "warning.island.sink.plumbing",
                "warning.island.cooktop.hood",
                "warning.island.dishwasher.plumbing");
    }

    @Test
    @DisplayName("Deduplicates repeated appliance types")
    void deduplicatesRepeatedApplianceTypes() {
        ProjectWallRequest island = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(2400)
                .heightMm(1500)
                .cabinets(List.of(
                        cabinet("sink-1", KitchenCabinetTypeEnum.BASE_SINK),
                        cabinet("sink-2", KitchenCabinetTypeEnum.BASE_SINK)))
                .build();

        assertThat(service.collectWarnings(island)).containsExactly("warning.island.sink.plumbing");
    }

    @Test
    @DisplayName("Returns empty list for non-island walls")
    void returnsEmptyListForNonIslandWall() {
        ProjectWallRequest mainWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3600)
                .heightMm(2600)
                .cabinets(List.of(cabinet("sink", KitchenCabinetTypeEnum.BASE_SINK)))
                .build();

        assertThat(service.collectWarnings(mainWall)).isEmpty();
    }
}
