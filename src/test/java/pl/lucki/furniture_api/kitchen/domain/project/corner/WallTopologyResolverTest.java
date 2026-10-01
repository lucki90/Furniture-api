package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("WallTopologyResolver")
class WallTopologyResolverTest {

    private final WallTopologyResolver resolver = new WallTopologyResolver();

    private static List<ProjectWallRequest> walls(WallTypeEnum... types) {
        return Arrays.stream(types)
                .map(type -> ProjectWallRequest.builder()
                        .wallType(type)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of())
                        .build())
                .toList();
    }

    @Nested
    @DisplayName("resolve()")
    class Resolve {

        @Test
        @DisplayName("MAIN + LEFT → narożnik lewy: MAIN.START ↔ LEFT.END")
        void mainAndLeft_createLeftCorner() {
            WallTopology topology = resolver.resolve(walls(WallTypeEnum.MAIN, WallTypeEnum.LEFT), null);

            assertThat(topology.corners()).containsExactly(new WallCorner(
                    0, WallEnd.START, 1, WallEnd.END,
                    WallConnectionType.L_CORNER_LEFT, CornerJointConfig.DEFAULT));
        }

        @Test
        @DisplayName("MAIN + RIGHT → narożnik prawy: MAIN.END ↔ RIGHT.START")
        void mainAndRight_createRightCorner() {
            WallTopology topology = resolver.resolve(walls(WallTypeEnum.MAIN, WallTypeEnum.RIGHT), null);

            assertThat(topology.corners()).containsExactly(new WallCorner(
                    0, WallEnd.END, 1, WallEnd.START,
                    WallConnectionType.L_CORNER_RIGHT, CornerJointConfig.DEFAULT));
        }

        @Test
        @DisplayName("układ U posortowany po typie ścian → indeksy z bieżącej kolejności")
        void uShapeSortedByType_usesCurrentIndices() {
            WallTopology topology = resolver.resolve(
                    walls(WallTypeEnum.LEFT, WallTypeEnum.MAIN, WallTypeEnum.RIGHT), null);

            assertThat(topology.corners())
                    .extracting(WallCorner::wallIndexA, WallCorner::wallIndexB, WallCorner::connectionType)
                    .containsExactly(
                            tuple(1, 0, WallConnectionType.L_CORNER_LEFT),
                            tuple(1, 2, WallConnectionType.L_CORNER_RIGHT));
        }

        @Test
        @DisplayName("bez MAIN → LEFT z CORNER_LEFT, RIGHT z CORNER_RIGHT")
        void withoutMain_usesMatchingCornerWalls() {
            WallTopology topology = resolver.resolve(walls(
                    WallTypeEnum.CORNER_LEFT, WallTypeEnum.CORNER_RIGHT, WallTypeEnum.LEFT, WallTypeEnum.RIGHT), null);

            assertThat(topology.corners())
                    .extracting(WallCorner::wallIndexA, WallCorner::endA, WallCorner::wallIndexB, WallCorner::endB)
                    .containsExactly(
                            tuple(0, WallEnd.START, 2, WallEnd.END),
                            tuple(1, WallEnd.END, 3, WallEnd.START));
        }

        @Test
        @DisplayName("przy MAIN ściany CORNER_* nie są partnerem")
        void mainPresent_ignoresCornerWalls() {
            WallTopology topology = resolver.resolve(
                    walls(WallTypeEnum.CORNER_LEFT, WallTypeEnum.LEFT, WallTypeEnum.MAIN), null);

            assertThat(topology.corners()).extracting(WallCorner::wallIndexA).containsExactly(2);
        }

        @Test
        @DisplayName("RIGHT nie łączy się z CORNER_LEFT")
        void rightDoesNotConnectToCornerLeft() {
            assertThat(resolver.resolve(walls(WallTypeEnum.CORNER_LEFT, WallTypeEnum.RIGHT), null).corners())
                    .isEmpty();
        }

        @Test
        @DisplayName("pojedyncza ściana, wyspa i pusta lista → brak narożników")
        void noPartner_noCorners() {
            assertThat(resolver.resolve(walls(WallTypeEnum.MAIN), null).corners()).isEmpty();
            assertThat(resolver.resolve(walls(WallTypeEnum.ISLAND, WallTypeEnum.LEFT), null).corners()).isEmpty();
            assertThat(resolver.resolve(List.of(), null).corners()).isEmpty();
            assertThat(resolver.resolve(null, null).corners()).isEmpty();
        }
    }

    @Nested
    @DisplayName("podpowiedzi z connections")
    class Hints {

        @Test
        @DisplayName("starsza podpowiedź listwy z connections o tym samym typie narożnika daje listwę")
        void jointTypeTakenFromMatchingHint() {
            List<WallConnectionRequest> hints = List.of(WallConnectionRequest.builder()
                    .wallIndexA(0)
                    .wallIndexB(1)
                    .connectionType(WallConnectionType.L_CORNER_LEFT)
                    .cornerJointType(CountertopJointType.ALUMINUM_STRIP)
                    .build());

            WallTopology topology = resolver.resolve(walls(WallTypeEnum.MAIN, WallTypeEnum.LEFT), hints);

            assertThat(topology.corners()).extracting(corner -> corner.joint().type())
                    .containsExactly(CornerJointType.ALUMINUM_STRIP);
        }

        @Test
        @DisplayName("indeksy podpowiedzi są ignorowane — geometria pochodzi z typów ścian")
        void hintIndicesAreIgnored() {
            List<WallConnectionRequest> hints = List.of(WallConnectionRequest.builder()
                    .wallIndexA(1)
                    .wallIndexB(0)
                    .connectionType(WallConnectionType.L_CORNER_LEFT)
                    .build());

            WallTopology topology = resolver.resolve(walls(WallTypeEnum.MAIN, WallTypeEnum.LEFT), hints);

            assertThat(topology.corners()).extracting(WallCorner::wallIndexA, WallCorner::wallIndexB)
                    .containsExactly(tuple(0, 1));
        }

        @Test
        @DisplayName("podpowiedź innego typu narożnika nie zmienia domyślnej łyżwy")
        void nonMatchingHint_keepsDefaultJoint() {
            List<WallConnectionRequest> hints = List.of(WallConnectionRequest.builder()
                    .wallIndexA(0)
                    .wallIndexB(1)
                    .connectionType(WallConnectionType.L_CORNER_RIGHT)
                    .cornerJointType(CountertopJointType.ALUMINUM_STRIP)
                    .build());

            WallTopology topology = resolver.resolve(walls(WallTypeEnum.MAIN, WallTypeEnum.LEFT), hints);

            assertThat(topology.corners()).extracting(corner -> corner.joint().type())
                    .containsExactly(CornerJointType.LYZWA);
        }
    }

    @Nested
    @DisplayName("WallTopology.cornerAt()")
    class CornerAt {

        @Test
        @DisplayName("zwraca narożnik tylko dla połączonego końca ściany")
        void returnsCornerOnlyForConnectedEnd() {
            WallTopology topology = resolver.resolve(
                    walls(WallTypeEnum.MAIN, WallTypeEnum.LEFT, WallTypeEnum.RIGHT), null);

            assertThat(topology.cornerAt(0, WallEnd.START)).map(WallCorner::connectionType)
                    .contains(WallConnectionType.L_CORNER_LEFT);
            assertThat(topology.cornerAt(0, WallEnd.END)).map(WallCorner::connectionType)
                    .contains(WallConnectionType.L_CORNER_RIGHT);
            assertThat(topology.cornerAt(1, WallEnd.END)).isPresent();
            assertThat(topology.cornerAt(1, WallEnd.START)).isEmpty();
            assertThat(topology.cornerAt(2, WallEnd.START)).isPresent();
            assertThat(topology.cornerAt(2, WallEnd.END)).isEmpty();
        }
    }
}
