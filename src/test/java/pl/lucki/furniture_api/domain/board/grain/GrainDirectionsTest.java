package pl.lucki.furniture_api.domain.board.grain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

@DisplayName("Kierunek słoja płyt")
class GrainDirectionsTest {

    @Nested
    @DisplayName("GrainDirections.axisFor")
    class AxisFor {

        @Test
        @DisplayName("domyślnie fronty i boki wzdłuż wysokości (sideX), płyty poziome wzdłuż szerokości (sideY)")
        void defaultDirections() {
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.FRONT_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_X);
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.FRONT_DRAWER_NAME))
                    .isEqualTo(GrainAxis.ALONG_SIDE_X);
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.SIDE_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_X);
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.WREATH_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.SHELF_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
            assertThat(GrainDirections.DEFAULT.axisFor(BoardNameEnum.HDF_NAME)).isEqualTo(GrainAxis.ANY);
        }

        @Test
        @DisplayName("kierunek poprzeczny każdej grupy zamienia oś, a dowolny zwalnia obrót")
        void customDirections() {
            GrainDirections crosswise = new GrainDirections(
                    FrontGrainDirectionEnum.ALONG_WIDTH,
                    SideGrainDirectionEnum.ALONG_DEPTH,
                    PanelGrainDirectionEnum.ALONG_DEPTH);
            assertThat(crosswise.axisFor(BoardNameEnum.FRONT_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
            assertThat(crosswise.axisFor(BoardNameEnum.SIDE_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
            assertThat(crosswise.axisFor(BoardNameEnum.TOP_WREATH_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_X);

            GrainDirections any = new GrainDirections(
                    FrontGrainDirectionEnum.ANY, SideGrainDirectionEnum.ANY, PanelGrainDirectionEnum.ANY);
            assertThat(Arrays.stream(BoardNameEnum.values()).map(any::axisFor)).containsOnly(GrainAxis.ANY);
        }

        @Test
        @DisplayName("puste pole grupy przyjmuje kierunek domyślny tej grupy")
        void missingGroupFallsBackToDefault() {
            GrainDirections onlyFronts = new GrainDirections(FrontGrainDirectionEnum.ALONG_WIDTH, null, null);

            assertThat(onlyFronts.axisFor(BoardNameEnum.FRONT_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
            assertThat(onlyFronts.axisFor(BoardNameEnum.SIDE_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_X);
            assertThat(onlyFronts.axisFor(BoardNameEnum.SHELF_NAME)).isEqualTo(GrainAxis.ALONG_SIDE_Y);
        }

        @Test
        @DisplayName("nazwa spoza słownika płyt lub pusta — słój bez znaczenia")
        void unknownBoardName() {
            assertThat(GrainDirections.DEFAULT.axisFor((String) null)).isEqualTo(GrainAxis.ANY);
            assertThat(GrainDirections.DEFAULT.axisFor("COUNTERTOP")).isEqualTo(GrainAxis.ANY);
            assertThat(GrainDirections.DEFAULT.axisFor("SIDE_NAME")).isEqualTo(GrainAxis.ALONG_SIDE_X);
        }
    }

    @Nested
    @DisplayName("GrainDirectionResolver")
    class Resolver {

        private final GrainDirections user = new GrainDirections(
                FrontGrainDirectionEnum.ALONG_WIDTH, SideGrainDirectionEnum.ANY, PanelGrainDirectionEnum.ALONG_DEPTH);

        @Test
        @DisplayName("pole projektu ma pierwszeństwo przed ustawieniem użytkownika — osobno dla każdej grupy")
        void projectOverridesUserPerGroup() {
            GrainDirections project = new GrainDirections(FrontGrainDirectionEnum.ALONG_HEIGHT, null, null);

            assertThat(GrainDirectionResolver.resolve(project, user)).isEqualTo(new GrainDirections(
                    FrontGrainDirectionEnum.ALONG_HEIGHT,
                    SideGrainDirectionEnum.ANY,
                    PanelGrainDirectionEnum.ALONG_DEPTH));
        }

        @Test
        @DisplayName("projekt bez nadpisania korzysta z ustawień użytkownika")
        void noProjectOverride() {
            assertThat(GrainDirectionResolver.resolve(null, user)).isEqualTo(user);
        }

        @Test
        @DisplayName("bez projektu i ustawień (stare dane) — wartości domyślne")
        void legacyWithoutSettings() {
            assertThat(GrainDirectionResolver.resolve(null, null)).isEqualTo(GrainDirections.DEFAULT);
            assertThat(GrainDirectionResolver.resolve(
                    new GrainDirections(null, null, null), new GrainDirections(null, null, null)))
                    .isEqualTo(GrainDirections.DEFAULT);
        }
    }

    @Test
    @DisplayName("każda nazwa płyty ma grupę słoja zgodną z wrażliwością na kierunek")
    void everyBoardNameHasConsistentGrainGroup() {
        for (BoardNameEnum name : BoardNameEnum.values()) {
            assertThat(name.isGrainDirectionSensitive())
                    .as(name.name())
                    .isEqualTo(name.grainGroup() != GrainGroup.NONE);
        }
        assertThat(BoardNameEnum.SIDE_NAME.grainGroup()).isEqualTo(GrainGroup.SIDE);
        assertThat(BoardNameEnum.BLIND_PANEL.grainGroup()).isEqualTo(GrainGroup.FRONT);
        assertThat(BoardNameEnum.CARGO_STRIP.grainGroup()).isEqualTo(GrainGroup.PANEL);
        assertThat(BoardNameEnum.HOOD_SCREEN.grainGroup()).isEqualTo(GrainGroup.PANEL);
        assertThat(BoardNameEnum.CORNER_PANEL.grainGroup()).isEqualTo(GrainGroup.NONE);
    }
}
