package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Testy walidatora połączeń ścian ({@link WallConnectionValidator}).
 *
 * <p>Scenariusze:
 * <ul>
 *   <li>Brak połączeń (null / pusta lista) — nie zgłasza wyjątku</li>
 *   <li>Poprawne kombinacje typów ścian (MAIN+LEFT, MAIN+RIGHT itd.)</li>
 *   <li>Indeks poza zakresem walls[]</li>
 *   <li>Self-loop (wallIndexA == wallIndexB)</li>
 *   <li>Zduplikowane połączenie (ta sama para indeksów)</li>
 *   <li>Niezgodne typy ścian z typem połączenia</li>
 * </ul>
 * </p>
 */
class WallConnectionValidatorTest {

    private WallConnectionValidator validator;

    @BeforeEach
    void setUp() {
        validator = new WallConnectionValidator();
    }

    // ============ helpers ============

    private ProjectWallRequest wall(WallTypeEnum type) {
        return ProjectWallRequest.builder()
                .wallType(type)
                .widthMm(2400)
                .heightMm(2400)
                .cabinets(Collections.emptyList())
                .build();
    }

    private WallConnectionRequest conn(int a, int b, WallConnectionType type) {
        return WallConnectionRequest.builder()
                .wallIndexA(a)
                .wallIndexB(b)
                .connectionType(type)
                .build();
    }

    // ============ null / empty ============

    @Nested
    @DisplayName("null or empty connections")
    class NullOrEmpty {

        @Test
        @DisplayName("null connections list → no exception")
        void nullConnections_noException() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            assertThatCode(() -> validator.validate(null, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("empty connections list → no exception")
        void emptyConnections_noException() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            assertThatCode(() -> validator.validate(Collections.emptyList(), walls)).doesNotThrowAnyException();
        }
    }

    // ============ valid combinations ============

    @Nested
    @DisplayName("valid wall type combinations")
    class ValidCombinations {

        @Test
        @DisplayName("MAIN(0) + LEFT(1) → L_CORNER_LEFT")
        void mainPlusLeft_lCornerLeft_valid() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("MAIN(0) + RIGHT(1) → L_CORNER_RIGHT")
        void mainPlusRight_lCornerRight_valid() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_RIGHT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("CORNER_LEFT(0) + LEFT(1) → L_CORNER_LEFT")
        void cornerLeftPlusLeft_lCornerLeft_valid() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.CORNER_LEFT), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("CORNER_RIGHT(0) + RIGHT(1) → L_CORNER_RIGHT")
        void cornerRightPlusRight_lCornerRight_valid() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.CORNER_RIGHT), wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_RIGHT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("CORNER_LEFT(0) + RIGHT(1) → L_CORNER_RIGHT")
        void cornerLeftPlusRight_lCornerRight_valid() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.CORNER_LEFT), wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_RIGHT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("two separate connections in one project (U-shaped kitchen)")
        void twoConnections_uShaped_valid() {
            // MAIN(0) + LEFT(1) + RIGHT(2) — kuchnia U-kształtna
            List<ProjectWallRequest> walls = List.of(
                    wall(WallTypeEnum.MAIN),
                    wall(WallTypeEnum.LEFT),
                    wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT),
                    conn(0, 2, WallConnectionType.L_CORNER_RIGHT));
            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }
    }

    // ============ index out of range ============

    @Nested
    @DisplayName("index out of range")
    class IndexOutOfRange {

        @Test
        @DisplayName("wallIndexA >= walls.size() → exception with code ex.wall.connection.index.out.of.range")
        void wallIndexA_outOfRange_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(5, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessage("ex.wall.connection.index.out.of.range")
                    .extracting("logMessage").asString().contains("wallIndexA=5");
        }

        @Test
        @DisplayName("wallIndexB >= walls.size() → exception with code ex.wall.connection.index.out.of.range")
        void wallIndexB_outOfRange_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 99, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessage("ex.wall.connection.index.out.of.range")
                    .extracting("logMessage").asString().contains("wallIndexB=99");
        }
    }

    // ============ self-loop ============

    @Nested
    @DisplayName("self-loop detection")
    class SelfLoop {

        @Test
        @DisplayName("wallIndexA == wallIndexB → exception with code ex.wall.connection.self.loop")
        void selfLoop_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 0, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessage("ex.wall.connection.self.loop")
                    .extracting("logMessage").asString().contains("cannot connect to itself");
        }
    }

    // ============ duplicate detection ============

    @Nested
    @DisplayName("duplicate connection detection")
    class DuplicateDetection {

        @Test
        @DisplayName("(0,1) and (0,1) → exception")
        void duplicateConnection_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT),
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("duplicate");
        }

        @Test
        @DisplayName("symmetric duplicate (0,1) and (1,0) → exception")
        void symmetricDuplicateConnection_throws() {
            // backend walidator traktuje (0,1) == (1,0)
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT),
                    conn(1, 0, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("duplicate");
        }
    }

    @Nested
    @DisplayName("project-level topology rules")
    class ProjectTopology {

        @Test
        @DisplayName("three connections in one project → exception with code ex.wall.connection.too.many")
        void moreThanTwoConnections_throws() {
            List<ProjectWallRequest> walls = List.of(
                    wall(WallTypeEnum.MAIN),
                    wall(WallTypeEnum.LEFT),
                    wall(WallTypeEnum.RIGHT),
                    wall(WallTypeEnum.CORNER_LEFT),
                    wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT),
                    conn(0, 2, WallConnectionType.L_CORNER_RIGHT),
                    conn(3, 4, WallConnectionType.L_CORNER_LEFT));

            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessage("ex.wall.connection.too.many")
                    .extracting("logMessage").asString().contains("maximum of 2");
        }

        @Test
        @DisplayName("reusing the same vertical wall in two connections → exception with code ex.wall.connection.wall.reused")
        void reusedVerticalWall_throws() {
            List<ProjectWallRequest> walls = List.of(
                    wall(WallTypeEnum.MAIN),
                    wall(WallTypeEnum.CORNER_LEFT),
                    wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 2, WallConnectionType.L_CORNER_LEFT),
                    conn(1, 2, WallConnectionType.L_CORNER_LEFT));

            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessage("ex.wall.connection.wall.reused")
                    .extracting("logMessage").asString().contains("vertical wall index 2");
        }

        @Test
        @DisplayName("horizontal wall can participate in two connections, but not more")
        void horizontalWallCanBeUsedTwice() {
            List<ProjectWallRequest> walls = List.of(
                    wall(WallTypeEnum.MAIN),
                    wall(WallTypeEnum.LEFT),
                    wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(
                    conn(0, 1, WallConnectionType.L_CORNER_LEFT),
                    conn(0, 2, WallConnectionType.L_CORNER_RIGHT));

            assertThatCode(() -> validator.validate(conns, walls)).doesNotThrowAnyException();
        }
    }

    // ============ incompatible wall types ============

    @Nested
    @DisplayName("incompatible wall type combinations")
    class IncompatibleTypes {

        @Test
        @DisplayName("LEFT(0) + LEFT(1) → L_CORNER_LEFT requires horizontal wallA → exception")
        void leftPlusLeft_lCornerLeft_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.LEFT), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("incompatible");
        }

        @Test
        @DisplayName("MAIN(0) + MAIN(1) → neither L_CORNER_LEFT nor L_CORNER_RIGHT → exception")
        void mainPlusMain_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.MAIN));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("incompatible");
        }

        @Test
        @DisplayName("MAIN(0) + RIGHT(1) → L_CORNER_LEFT requires wallB=LEFT → exception")
        void mainPlusRight_lCornerLeft_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.RIGHT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("incompatible");
        }

        @Test
        @DisplayName("MAIN(0) + LEFT(1) → L_CORNER_RIGHT requires wallB=RIGHT → exception")
        void mainPlusLeft_lCornerRight_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.MAIN), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_RIGHT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("incompatible");
        }

        @Test
        @DisplayName("ISLAND(0) + LEFT(1) → ISLAND is not a horizontal wall type → exception")
        void islandPlusLeft_lCornerLeft_throws() {
            List<ProjectWallRequest> walls = List.of(wall(WallTypeEnum.ISLAND), wall(WallTypeEnum.LEFT));
            List<WallConnectionRequest> conns = List.of(conn(0, 1, WallConnectionType.L_CORNER_LEFT));
            assertThatThrownBy(() -> validator.validate(conns, walls))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .hasMessageContaining("incompatible");
        }
    }
}
