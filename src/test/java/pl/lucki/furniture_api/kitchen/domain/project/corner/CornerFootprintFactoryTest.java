package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.tall;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.upper;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("CornerFootprintFactory")
class CornerFootprintFactoryTest {

    private static final WallCorner LEFT_CORNER = new WallCorner(0, WallEnd.START, 1, WallEnd.END,
            WallConnectionType.L_CORNER_LEFT, CountertopJointType.MITER_JOINT);

    private final CornerFootprintFactory factory = new CornerFootprintFactory();

    private List<CornerFootprint> footprints(ProjectWallRequest main, ProjectWallRequest left, CornerLevel level) {
        return factory.footprints(LEFT_CORNER, List.of(main, left), level, SETTINGS);
    }

    @Test
    @DisplayName("szafka ściany A przy START: u = pozycja na ścianie, v = zasięg")
    void wallACabinetAtStart() {
        List<CornerFootprint> result = footprints(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 100, 600)),
                wall(WallTypeEnum.LEFT, 2400),
                CornerLevel.BASE);

        assertThat(result).singleElement().satisfies(footprint -> {
            assertThat(footprint.nearEdgeMm()).isEqualTo(100);
            assertThat(footprint.farEdgeMm()).isEqualTo(700);
            assertThat(footprint.reachMm()).isEqualTo(578);
            assertThat(footprint.rects()).containsExactly(new CornerRect(100, 700, 0, 578));
        });
    }

    @Test
    @DisplayName("szafka ściany B przy END: v liczone od prawego końca ściany, u = zasięg")
    void wallBCabinetAtEnd() {
        List<CornerFootprint> result = footprints(
                wall(WallTypeEnum.MAIN, 3000),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1500, 600)),
                CornerLevel.BASE);

        assertThat(result).singleElement().satisfies(footprint -> {
            assertThat(footprint.nearEdgeMm()).isEqualTo(300);
            assertThat(footprint.farEdgeMm()).isEqualTo(900);
            assertThat(footprint.rects()).containsExactly(new CornerRect(0, 578, 300, 900));
        });
    }

    @Test
    @DisplayName("obudowa boczna poszerza odcinek szafki wzdłuż ściany")
    void enclosureWidensFootprint() {
        ProjectCabinetRequest cabinet = base("m1", 18, 600);
        cabinet.setLeftEnclosure(EnclosureConfig.builder().type(EnclosureType.SIDE_PLATE_TO_FLOOR).build());
        cabinet.setRightEnclosure(EnclosureConfig.builder().type(EnclosureType.PARALLEL_FILLER_STRIP).build());

        List<CornerFootprint> result = footprints(
                wall(WallTypeEnum.MAIN, 3000, cabinet), wall(WallTypeEnum.LEFT, 2400), CornerLevel.BASE);

        assertThat(result).singleElement().satisfies(footprint -> {
            assertThat(footprint.nearEdgeMm()).isZero();
            assertThat(footprint.farEdgeMm()).isEqualTo(668);
        });
    }

    @Test
    @DisplayName("szafka L w narożniku ma drugie ramię wzdłuż sąsiedniej ściany")
    void lCornerAtCornerHasPartnerArm() {
        List<CornerFootprint> result = footprints(
                wall(WallTypeEnum.MAIN, 3000, lCorner("corner", 0, 900, 900)),
                wall(WallTypeEnum.LEFT, 2400),
                CornerLevel.BASE);

        assertThat(result).singleElement().satisfies(footprint -> assertThat(footprint.rects()).containsExactly(
                new CornerRect(0, 900, 0, 528),
                new CornerRect(0, 528, 0, 900)));
    }

    @Test
    @DisplayName("szafka L z dala od narożnika nie ma ramienia w tym narożniku")
    void lCornerAwayFromCornerHasNoArm() {
        List<CornerFootprint> result = footprints(
                wall(WallTypeEnum.MAIN, 3000, lCorner("corner", 2100, 900, 900)),
                wall(WallTypeEnum.LEFT, 2400),
                CornerLevel.BASE);

        assertThat(result).singleElement().satisfies(footprint -> assertThat(footprint.rects()).hasSize(1));
    }

    @Test
    @DisplayName("poziom BASE pomija szafki wiszące, UPPER — dolne; słupek należy do obu")
    void levelsFilterByZone() {
        ProjectWallRequest main = wall(WallTypeEnum.MAIN, 3000,
                base("b", 0, 600), upper("u", 0, 600), tall("t", 600, 600));
        ProjectWallRequest left = wall(WallTypeEnum.LEFT, 2400);

        assertThat(footprints(main, left, CornerLevel.BASE)).extracting(CornerFootprint::cabinetId)
                .containsExactly("b", "t");
        assertThat(footprints(main, left, CornerLevel.UPPER)).extracting(CornerFootprint::cabinetId)
                .containsExactly("u", "t");
    }

    @Test
    @DisplayName("styk krawędzi prostokątów nie jest kolizją")
    void touchingRectsDoNotOverlap() {
        assertThat(new CornerRect(0, 578, 0, 600).overlaps(new CornerRect(0, 600, 600, 1200))).isFalse();
        assertThat(new CornerRect(0, 578, 0, 600).overlaps(new CornerRect(577, 600, 599, 1200))).isTrue();
    }
}
