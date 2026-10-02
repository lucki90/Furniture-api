package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Ostrzeżenia połączeń blatów w narożniku. MAIN 3000 mm z szafką przy narożniku i LEFT 2400 mm z szafką przed strefą
 * narożną — blaty się łączą (jak przypadek K1).
 */
@DisplayName("CountertopJointValidator")
class CountertopJointValidatorTest {

    private final CornerRunTrimResolver resolver =
            new CornerRunTrimResolver(new CornerFootprintFactory(), new CornerOwnershipResolver());
    private final WallTopologyResolver topologyResolver = new WallTopologyResolver();

    private List<LayoutWarningResponse> validate(CountertopRequest main, CountertopRequest left) {
        ProjectWallRequest mainWall = wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600), base("m2", 600, 600));
        ProjectWallRequest leftWall = wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600));
        mainWall.setCountertop(main);
        leftWall.setCountertop(left);
        List<ProjectWallRequest> walls = List.of(mainWall, leftWall);
        CornerRunTrims trims = resolver.resolve(walls, topologyResolver.resolve(walls, null), SETTINGS);
        return CountertopJointValidator.validate(walls, trims);
    }

    private static CountertopRequest countertop(CornerJointType jointType) {
        return CountertopRequest.builder()
                .cornerJoint(jointType != null ? CornerJointRequest.builder().type(jointType).build() : null)
                .build();
    }

    @Test
    @DisplayName("ten sam materiał i głębokość — bez ostrzeżeń")
    void matchingCountertops_noWarnings() {
        assertThat(validate(countertop(null), countertop(CornerJointType.MITER_45))).isEmpty();
    }

    @Test
    @DisplayName("różny materiał, grubość albo kolor blatów łączonych w narożniku")
    void differentMaterial_warns() {
        CountertopRequest stone = countertop(null);
        stone.setMaterialType(CountertopMaterialType.STONE);
        CountertopRequest thicker = countertop(null);
        thicker.setThicknessMm(28);
        CountertopRequest colored = countertop(null);
        colored.setColorCode("OAK");

        assertThat(validate(countertop(null), stone)).singleElement().satisfies(warning -> {
            assertThat(warning.getCode()).isEqualTo(CornerIssueCodes.COUNTERTOP_JOINT_MATERIAL_MISMATCH);
            assertThat(warning.getArguments()).isEqualTo(Map.of("wallType1", "MAIN", "wallType2", "LEFT"));
        });
        assertThat(validate(countertop(null), thicker)).hasSize(1);
        assertThat(validate(countertop(null), colored)).hasSize(1);
    }

    @Test
    @DisplayName("cięcie 45° przy różnych głębokościach blatów")
    void miterWithDifferentDepths_warns() {
        CountertopRequest deepMain = countertop(null);
        deepMain.setManualDepthMm(650);

        assertThat(validate(deepMain, countertop(CornerJointType.MITER_45))).singleElement().satisfies(warning -> {
            assertThat(warning.getCode()).isEqualTo(CornerIssueCodes.COUNTERTOP_JOINT_DEPTH_MISMATCH);
            assertThat(warning.getArguments()).containsEntry("depthMm1", "650").containsEntry("depthMm2", "600");
        });
    }

    @Test
    @DisplayName("łyżwa przy różnych głębokościach nie ostrzega — blat dosuwany kończy się na froncie przechodzącego")
    void lyzwaWithDifferentDepths_noWarning() {
        CountertopRequest deepMain = countertop(null);
        deepMain.setManualDepthMm(650);

        assertThat(validate(deepMain, countertop(CornerJointType.LYZWA))).isEmpty();
    }

    @Test
    @DisplayName("narożnik bez połączenia blatów nie ostrzega")
    void notJoined_noWarnings() {
        ProjectWallRequest mainWall = wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600));
        ProjectWallRequest leftWall = wall(WallTypeEnum.LEFT, 2400, base("l1", 0, 600));
        CountertopRequest stone = countertop(null);
        stone.setMaterialType(CountertopMaterialType.STONE);
        leftWall.setCountertop(stone);
        List<ProjectWallRequest> walls = List.of(mainWall, leftWall);
        CornerRunTrims trims = resolver.resolve(walls, topologyResolver.resolve(walls, null), SETTINGS);

        assertThat(CountertopJointValidator.validate(walls, trims)).isEmpty();
    }
}
