package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;

@DisplayName("IslandClearanceValidator")
class IslandClearanceValidatorTest {

    private final IslandClearanceValidator validator = new IslandClearanceValidator();

    @Test
    @DisplayName("Returns warning when centered island clearance is below NKBA minimum")
    void returnsWarningWhenCenteredIslandIsTooTight() {
        ProjectWallRequest island = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(2000)
                .heightMm(1500)
                .islandDepthMm(1000)
                .adjacentToWall(IslandAdjacentSideEnum.NONE)
                .build();

        List<String> warnings = validator.collectWarnings(3500, 3000, island);

        assertThat(warnings).containsExactly("warning.island.clearance.insufficient");
    }

    @Test
    @DisplayName("Adjacent BACK ignores rear side and can pass with sufficient front/side clearance")
    void adjacentBackIgnoresRearClearance() {
        ProjectWallRequest peninsula = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(1800)
                .heightMm(1500)
                .islandDepthMm(900)
                .adjacentToWall(IslandAdjacentSideEnum.BACK)
                .build();

        List<String> warnings = validator.collectWarnings(4500, 2000, peninsula);

        assertThat(warnings).isEmpty();
    }

    @Test
    @DisplayName("Returns no warnings when room dimensions are missing")
    void returnsNoWarningsWhenRoomDimensionsAreMissing() {
        ProjectWallRequest island = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(1600)
                .heightMm(1500)
                .islandDepthMm(900)
                .build();

        assertThat(validator.collectWarnings(null, 4000, island)).isEmpty();
        assertThat(validator.collectWarnings(4000, null, island)).isEmpty();
    }
}
