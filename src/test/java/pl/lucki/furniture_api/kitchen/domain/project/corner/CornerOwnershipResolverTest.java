package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.blindCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("CornerOwnershipResolver")
class CornerOwnershipResolverTest {

    private static final WallCorner LEFT_CORNER = new WallCorner(0, WallEnd.START, 1, WallEnd.END,
            WallConnectionType.L_CORNER_LEFT, CountertopJointType.MITER_JOINT);

    private final CornerFootprintFactory factory = new CornerFootprintFactory();
    private final CornerOwnershipResolver resolver = new CornerOwnershipResolver();

    private CornerOwnership resolve(ProjectWallRequest main, ProjectWallRequest left) {
        return resolver.resolve(LEFT_CORNER,
                factory.footprints(LEFT_CORNER, List.of(main, left), CornerLevel.BASE, SETTINGS));
    }

    @Test
    @DisplayName("bez szafki narożnej właścicielem jest ściana A")
    void noCornerCabinet_wallAOwns() {
        CornerOwnership ownership = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1800, 600)));

        assertThat(ownership.ownerWallIndex()).isZero();
        assertThat(ownership.ownerCornerCabinet()).isNull();
        assertThat(ownership.hasCornerCabinetsOnBothWalls()).isFalse();
    }

    @Test
    @DisplayName("szafka narożna w narożniku ściany B czyni ją właścicielem")
    void cornerCabinetOnWallB_wallBOwns() {
        CornerOwnership ownership = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 600, 600)),
                wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 1400, 1000, 450)));

        assertThat(ownership.ownerWallIndex()).isEqualTo(1);
        assertThat(ownership.ownerCornerCabinet()).extracting(CornerFootprint::cabinetId).isEqualTo("blind");
    }

    @Test
    @DisplayName("szafka narożna daleko od narożnika nie wpływa na właściciela")
    void cornerCabinetAwayFromCorner_ignored() {
        CornerOwnership ownership = resolve(
                wall(WallTypeEnum.MAIN, 3000),
                wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 0, 1000, 450)));

        assertThat(ownership.ownerWallIndex()).isZero();
        assertThat(ownership.ownerCornerCabinet()).isNull();
    }

    @Test
    @DisplayName("szafki narożne po obu stronach → właściciel A i konflikt")
    void cornerCabinetsOnBothWalls_conflict() {
        CornerOwnership ownership = resolve(
                wall(WallTypeEnum.MAIN, 3000, lCorner("l-corner", 0, 900, 900)),
                wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 1400, 1000, 450)));

        assertThat(ownership.ownerWallIndex()).isZero();
        assertThat(ownership.ownerCornerCabinet()).extracting(CornerFootprint::cabinetId).isEqualTo("l-corner");
        assertThat(ownership.hasCornerCabinetsOnBothWalls()).isTrue();
    }
}
