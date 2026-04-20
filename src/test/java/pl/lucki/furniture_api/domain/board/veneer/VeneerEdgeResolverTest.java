package pl.lucki.furniture_api.domain.board.veneer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

class VeneerEdgeResolverTest {

    private final VeneerEdgeResolver resolver = new VeneerEdgeResolver();

    // -----------------------------------------------------------------------
    // Edge counts cover all 19 BoardNameEnum values
    // -----------------------------------------------------------------------
    @Test
    void allBoardNameEnumValuesCovered() {
        for (BoardNameEnum name : BoardNameEnum.values()) {
            VeneerEdges result = resolver.resolve(name, 1, 1);
            assertThat(result).isNotNull();
        }
    }

    // -----------------------------------------------------------------------
    // SIDE_NAME
    // -----------------------------------------------------------------------
    @Nested
    class SideNameTests {

        @Test
        void standardSide_veneerX1_veneerY2_returnsThreeEdges() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.SIDE_NAME, 1, 2);
            assertThat(result.edges()).containsExactlyInAnyOrder(
                    VeneerEdge.FRONT, VeneerEdge.TOP, VeneerEdge.BOTTOM);
            assertThat(result.totalEdgeCount()).isEqualTo(3);
        }

        @Test
        void bottomOnFloorSide_veneerX1_veneerY1_returnsFrontAndTop() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.SIDE_NAME, 1, 1);
            assertThat(result.edges()).containsExactlyInAnyOrder(VeneerEdge.FRONT, VeneerEdge.TOP);
            assertThat(result.totalEdgeCount()).isEqualTo(2);
        }

        @Test
        void sideNoFrontEdge_veneerX0_veneerY2_returnsTopAndBottom() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.SIDE_NAME, 0, 2);
            assertThat(result.edges()).containsExactlyInAnyOrder(VeneerEdge.TOP, VeneerEdge.BOTTOM);
        }

        @Test
        void sideNoVeneer_veneerX0_veneerY0_returnsNone() {
            assertThat(resolver.resolve(BoardNameEnum.SIDE_NAME, 0, 0)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // WREATH_NAME
    // -----------------------------------------------------------------------
    @Nested
    class WreathNameTests {

        @Test
        void standardWreath_veneerX0_veneerY1_returnsFrontOnly() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.WREATH_NAME, 0, 1);
            assertThat(result.edges()).containsExactly(VeneerEdge.FRONT);
        }

        @Test
        void bottomOnFloorWreath_veneerX2_veneerY1_returnsThreeEdges() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.WREATH_NAME, 2, 1);
            assertThat(result.totalEdgeCount()).isEqualTo(3);
            assertThat(result.edges()).contains(VeneerEdge.FRONT);
        }

        @Test
        void wreathNoVeneer_veneerX0_veneerY0_returnsNone() {
            assertThat(resolver.resolve(BoardNameEnum.WREATH_NAME, 0, 0)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // TOP_WREATH_NAME
    // -----------------------------------------------------------------------
    @Nested
    class TopWreathNameTests {

        @Test
        void topWreath_veneerY1_returnsFrontOnly() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.TOP_WREATH_NAME, 0, 1);
            assertThat(result.edges()).containsExactly(VeneerEdge.FRONT);
        }

        @Test
        void topWreathBothLongEdges_veneerY2_returnsFrontAndBack() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.TOP_WREATH_NAME, 0, 2);
            assertThat(result.edges()).containsExactlyInAnyOrder(VeneerEdge.FRONT, VeneerEdge.BACK);
        }

        @Test
        void topWreathNoVeneer_veneerY0_returnsNone() {
            assertThat(resolver.resolve(BoardNameEnum.TOP_WREATH_NAME, 0, 0)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // Shelf-like boards: SHELF_NAME, HOOD_SCREEN, CORNER_PANEL, OVEN_APRON, SEGMENT_DIVIDER_NAME
    // -----------------------------------------------------------------------
    @Nested
    class ShelfLikeBoardsTests {

        @ParameterizedTest
        @CsvSource({
                "SHELF_NAME,0,1",
                "HOOD_SCREEN,0,1",
                "CORNER_PANEL,0,1",
                "OVEN_APRON,0,1",
                "SEGMENT_DIVIDER_NAME,0,1"
        })
        void shelfLikeBoard_veneerY1_returnsFrontOnly(String boardName, int veneerX, int veneerY) {
            VeneerEdges result = resolver.resolve(boardName, veneerX, veneerY);
            assertThat(result.edges()).containsExactly(VeneerEdge.FRONT);
        }

        @ParameterizedTest
        @CsvSource({
                "SHELF_NAME,0,0",
                "HOOD_SCREEN,0,0",
                "CORNER_PANEL,0,0",
                "OVEN_APRON,0,0",
                "SEGMENT_DIVIDER_NAME,0,0"
        })
        void shelfLikeBoard_veneerY0_returnsNone(String boardName, int veneerX, int veneerY) {
            assertThat(resolver.resolve(boardName, veneerX, veneerY)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // Front-type boards: FRONT_NAME, FRONT_DRAWER_NAME, SINK_APRON, BLIND_PANEL,
    //                    BIFOLD_INNER_FRONT, OVEN_TRAY_FRONT
    // -----------------------------------------------------------------------
    @Nested
    class FrontTypeBoardsTests {

        @ParameterizedTest
        @CsvSource({
                "FRONT_NAME,2,2",
                "FRONT_DRAWER_NAME,2,2",
                "SINK_APRON,2,2",
                "BLIND_PANEL,2,2",
                "BIFOLD_INNER_FRONT,2,2",
                "OVEN_TRAY_FRONT,2,2"
        })
        void frontBoard_nonVarnished_returnsAllFourEdges(String boardName, int veneerX, int veneerY) {
            VeneerEdges result = resolver.resolve(boardName, veneerX, veneerY);
            assertThat(result).isEqualTo(VeneerEdges.ALL);
            assertThat(result.totalEdgeCount()).isEqualTo(4);
        }

        @ParameterizedTest
        @CsvSource({
                "FRONT_NAME,0,0",
                "FRONT_DRAWER_NAME,0,0",
                "SINK_APRON,0,0",
                "BLIND_PANEL,0,0",
                "BIFOLD_INNER_FRONT,0,0",
                "OVEN_TRAY_FRONT,0,0"
        })
        void frontBoard_varnished_returnsNone(String boardName, int veneerX, int veneerY) {
            assertThat(resolver.resolve(boardName, veneerX, veneerY)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // Internal boards (always NONE)
    // -----------------------------------------------------------------------
    @Nested
    class InternalBoardsTests {

        @ParameterizedTest
        @CsvSource({
                "HDF_NAME,0,0",
                "BASE_DRAWER_NAME,0,0",
                "BACK_DRAWER_NAME,0,0",
                "FRONT_SUPPORTER_DRAWER_NAME,0,0",
                "SIDE_DRAWER_NAME,0,0"
        })
        void internalBoard_alwaysReturnsNone(String boardName, int veneerX, int veneerY) {
            assertThat(resolver.resolve(boardName, veneerX, veneerY)).isEqualTo(VeneerEdges.NONE);
        }

        @ParameterizedTest
        @CsvSource({
                "HDF_NAME,2,2",
                "BASE_DRAWER_NAME,1,1",
                "BACK_DRAWER_NAME,1,0"
        })
        void internalBoard_alwaysReturnsNoneEvenWithNonZeroVeneer(String boardName, int veneerX, int veneerY) {
            assertThat(resolver.resolve(boardName, veneerX, veneerY)).isEqualTo(VeneerEdges.NONE);
        }
    }

    // -----------------------------------------------------------------------
    // String overload delegates correctly
    // -----------------------------------------------------------------------
    @Nested
    class StringOverloadTests {

        @Test
        void stringOverload_knownBoardName_sameAsEnumOverload() {
            VeneerEdges byEnum = resolver.resolve(BoardNameEnum.SIDE_NAME, 1, 2);
            VeneerEdges byString = resolver.resolve("SIDE_NAME", 1, 2);
            assertThat(byString).isEqualTo(byEnum);
        }

        @Test
        void stringOverload_unknownBoardName_fallsBackToCountBased() {
            VeneerEdges result = resolver.resolve("UNKNOWN_BOARD", 1, 1);
            assertThat(result.totalEdgeCount()).isEqualTo(2);
        }

        @Test
        void stringOverload_nullBoardName_fallsBackToCountBased() {
            VeneerEdges result = resolver.resolve((String) null, 2, 2);
            assertThat(result).isEqualTo(VeneerEdges.ALL);
        }
    }

    // -----------------------------------------------------------------------
    // toPolishLabel integration
    // -----------------------------------------------------------------------
    @Nested
    class PolishLabelTests {

        @Test
        void standardSide_polishLabelContainsPrzod() {
            VeneerEdges result = resolver.resolve(BoardNameEnum.SIDE_NAME, 1, 2);
            assertThat(result.toPolishLabel()).contains("przód");
        }

        @Test
        void noVeneer_polishLabelIsEmpty() {
            assertThat(resolver.resolve(BoardNameEnum.HDF_NAME, 0, 0).toPolishLabel()).isEmpty();
        }

        @Test
        void allEdges_polishLabelHasFourParts() {
            String label = resolver.resolve(BoardNameEnum.FRONT_NAME, 2, 2).toPolishLabel();
            assertThat(label.split(",")).hasSize(4);
        }
    }
}
