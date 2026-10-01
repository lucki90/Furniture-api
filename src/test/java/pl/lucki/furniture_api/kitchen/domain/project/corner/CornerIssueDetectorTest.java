package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.blindCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.tall;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.upper;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.upperBlindCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandednessEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("CornerIssueDetector — przypadki wzorcowe narożnika")
class CornerIssueDetectorTest {

    private final CornerIssueDetector detector =
            new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver());
    private final WallTopologyResolver topologyResolver = new WallTopologyResolver();

    private List<CornerIssue> detect(ProjectWallRequest... walls) {
        List<ProjectWallRequest> wallList = List.of(walls);
        return detector.detect(wallList, topologyResolver.resolve(wallList, null), SETTINGS);
    }

    private static CornerIssue error(String code, String id1, String wall1, String id2, String wall2, String level) {
        return new CornerIssue(code, CornerIssueSeverity.ERROR, Map.of(
                "cabinetId1", id1, "wallType1", wall1, "cabinetId2", id2, "wallType2", wall2, "level", level));
    }

    private static CornerIssue warning(String code, Map<String, String> arguments) {
        return new CornerIssue(code, CornerIssueSeverity.WARNING, arguments);
    }

    @Nested
    @DisplayName("narożnik bez szafki narożnej")
    class WithoutCornerCabinet {

        @Test
        @DisplayName("G1: cztery szafki 600 na LEFT 2400 → ostatnia koliduje z pierwszą szafką MAIN")
        void g1_fullLeftWallCollidesWithMainCorner() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                    wall(WallTypeEnum.LEFT, 2400,
                            base("l1", 0, 600), base("l2", 600, 600), base("l3", 1200, 600), base("l4", 1800, 600)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, "m1", "MAIN", "l4", "LEFT", "BASE"),
                    warning(CornerIssueCodes.CLEARANCE_TOO_SMALL, Map.of(
                            "cabinetId", "l3", "wallType", "LEFT", "requiredMm", "628", "actualMm", "600")),
                    warning(CornerIssueCodes.FRONT_BLOCKED, Map.of(
                            "cabinetId", "m1", "wallType", "MAIN",
                            "blockingCabinetId", "l3", "blockingWallType", "LEFT")));
        }

        @Test
        @DisplayName("G2: trzy szafki na LEFT → bez kolizji, ale za mały luz i zasłonięty front szafki MAIN")
        void g2_threeLeftCabinetsOnlyWarnings() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 0, 600), base("l2", 600, 600), base("l3", 1200, 600)));

            assertThat(issues).noneMatch(CornerIssue::isError);
            assertThat(issues).extracting(CornerIssue::code).containsExactly(
                    CornerIssueCodes.CLEARANCE_TOO_SMALL, CornerIssueCodes.FRONT_BLOCKED);
        }

        @Test
        @DisplayName("szafka LEFT za strefą narożną (zasięg + luz) → bez kolizji i luzu; front MAIN w martwym narożniku")
        void leftCabinetBeyondReservation_onlyDeadCornerWarning() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 2400 - 628 - 600, 600)));

            assertThat(issues).extracting(CornerIssue::code).containsExactly(CornerIssueCodes.FRONT_BLOCKED);
        }

        @Test
        @DisplayName("G5: narożnik prawy — szafka przy MAIN.END koliduje z pierwszą szafką RIGHT")
        void g5_rightCornerCollision() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, base("m-end", 2400, 600)),
                    wall(WallTypeEnum.RIGHT, 2400, base("r1", 0, 600)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, "m-end", "MAIN", "r1", "RIGHT", "BASE"));
        }

        @Test
        @DisplayName("słupki z obu ścian w narożniku → jedna kolizja mimo dwóch poziomów")
        void tallCabinetsReportedOnce() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, tall("m-tall", 0, 600)),
                    wall(WallTypeEnum.LEFT, 2400, tall("l-tall", 1800, 600)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, "m-tall", "MAIN", "l-tall", "LEFT", "BASE"));
        }

        @Test
        @DisplayName("szafki wiszące kolidują tylko z wiszącymi")
        void upperCabinetsCollideOnUpperLevel() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, upper("m-up", 0, 600)),
                    wall(WallTypeEnum.LEFT, 2400, base("l-base", 1800, 600), upper("l-up", 1800, 600)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, "m-up", "MAIN", "l-up", "LEFT", "UPPER"));
        }
    }

    @Nested
    @DisplayName("szafka narożna typu A (L)")
    class LShapedCorner {

        @Test
        @DisplayName("G3: ramię B narożnika L 900/900 koliduje z szafką LEFT bliżej niż 900 mm od narożnika")
        void g3_lCornerArmCollides() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, lCorner("l-corner", 0, 900, 900)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 1500, 600)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, "l-corner", "MAIN", "l1", "LEFT", "BASE"));
        }

        @Test
        @DisplayName("G3: szafka LEFT zaczynająca się za ramieniem B → brak problemów")
        void g3_lCornerArmRespected() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, lCorner("l-corner", 0, 900, 900)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 900, 600)));

            assertThat(issues).isEmpty();
        }

        @Test
        @DisplayName("G6: szafki narożne po obu stronach narożnika → błąd duplikatu zamiast kolizji")
        void g6_duplicateCornerCabinets() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, lCorner("l-corner", 0, 900, 900)),
                    wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 1400, 1000, 450)));

            assertThat(issues).containsExactly(
                    error(CornerIssueCodes.CORNER_CABINET_DUPLICATE, "l-corner", "MAIN", "blind", "LEFT", "BASE"));
        }
    }

    @Nested
    @DisplayName("szafka narożna typu B (ślepa)")
    class BlindCorner {

        @Test
        @DisplayName("G4: ślepy narożnik 1000 (front 450) obok szafki 560 → ślepa część za krótka: 632 > 550")
        void g4_blindPartTooShort() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, blindCorner("blind", 0, 1000, 450)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 2400 - 528 - 600, 600)));

            assertThat(issues).containsExactly(warning(CornerIssueCodes.BLIND_PART_TOO_SHORT, Map.of(
                    "cabinetId", "blind", "wallType", "MAIN", "requiredMm", "632", "actualMm", "550")));
        }

        @Test
        @DisplayName("ślepa część wystarczająca (front 350) → brak problemów")
        void blindPartLongEnough() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, blindCorner("blind", 0, 1000, 350)),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 2400 - 528 - 600, 600)));

            assertThat(issues).isEmpty();
        }

        @Test
        @DisplayName("brak szafki przed ślepą częścią → ostrzeżenie o odsłoniętym froncie ślepym")
        void blindPartUncovered() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, blindCorner("blind", 0, 1000, 350)),
                    wall(WallTypeEnum.LEFT, 2400));

            assertThat(issues).containsExactly(warning(CornerIssueCodes.BLIND_UNCOVERED, Map.of(
                    "cabinetId", "blind", "wallType", "MAIN", "level", "BASE")));
        }

        @Test
        @DisplayName("ślepy narożnik na ścianie B (LEFT.END) zasłaniany przez szafkę MAIN")
        void blindCornerOnWallB() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, base("m1", 528, 600)),
                    wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 1400, 1000, 350)));

            assertThat(issues).isEmpty();
        }

        @Test
        @DisplayName("Magic Corner z frontem po stronie narożnika → niezgodna strona mechanizmu")
        void magicCornerHandednessMismatch() {
            ProjectCabinetRequest magic = blindCorner("magic", 0, 1000, 350);
            magic.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            magic.getCornerRequest().setHandedness(CornerHandednessEnum.LEFT);

            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, magic),
                    wall(WallTypeEnum.LEFT, 2400, base("l1", 2400 - 528 - 600, 600)));

            assertThat(issues).containsExactly(warning(CornerIssueCodes.HANDEDNESS_MISMATCH, Map.of(
                    "cabinetId", "magic", "wallType", "MAIN", "expected", "RIGHT", "actual", "LEFT")));
        }

        @Test
        @DisplayName("G7: górny ślepy narożnik 320 zasłaniany przez szafkę wiszącą LEFT → brak problemów")
        void g7_upperBlindCornerCovered() {
            List<CornerIssue> issues = detect(
                    wall(WallTypeEnum.MAIN, 3000, upperBlindCorner("blind-up", 0, 800, 400)),
                    wall(WallTypeEnum.LEFT, 2400, upper("l-up", 2400 - 338 - 600, 600)));

            assertThat(issues).isEmpty();
        }
    }

    @Test
    @DisplayName("szafka narożna w środku ściany → ostrzeżenie; przy wolnym końcu ściany — bez ostrzeżenia")
    void cornerCabinetAwayFromWallEnds() {
        List<CornerIssue> issues = detect(
                wall(WallTypeEnum.MAIN, 3000, blindCorner("middle", 1000, 1000, 350)),
                wall(WallTypeEnum.LEFT, 2400, blindCorner("free-end", 0, 1000, 350)));

        assertThat(issues).containsExactly(warning(CornerIssueCodes.CORNER_CABINET_NOT_AT_CORNER, Map.of(
                "cabinetId", "middle", "wallType", "MAIN", "offsetMm", "1000")));
    }

    @Test
    @DisplayName("projekt bez narożników → brak problemów")
    void noCorners_noIssues() {
        assertThat(detect(wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)))).isEmpty();
    }
}
