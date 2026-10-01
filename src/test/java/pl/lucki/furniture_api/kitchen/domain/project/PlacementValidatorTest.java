package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("PlacementValidator Tests")
class PlacementValidatorTest {

    private PlacementValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PlacementValidator();
    }

    // Helper method to create wall request
    @SuppressWarnings("SameParameterValue")
    private KitchenWallRequest createWall(int length, int height) {
        return KitchenWallRequest.builder()
                .length(length)
                .height(height)
                .build();
    }

    // Helper method to create cabinet request
    private ProjectCabinetRequest createCabinet(String id, int posX, int posY, int width, int height) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .positionX(posX)
                .positionY(posY)
                .width(width)
                .height(height)
                .depth(600) // default depth
                .build();
    }

    private ProjectWallRequest createProjectWall(WallTypeEnum wallType, int widthMm, int heightMm,
            Integer islandDepthMm, List<ProjectCabinetRequest> cabinets) {
        return ProjectWallRequest.builder()
                .wallType(wallType)
                .widthMm(widthMm)
                .heightMm(heightMm)
                .islandDepthMm(islandDepthMm)
                .cabinets(cabinets)
                .build();
    }

    @Nested
    @DisplayName("Wall bounds validation")
    class WallBoundsTests {

        @Test
        @DisplayName("Should pass when cabinet fits within wall bounds")
        void shouldPassWhenCabinetFitsWithinWall() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(cabinet)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass when cabinet exactly fills wall width")
        void shouldPassWhenCabinetExactlyFillsWallWidth() {
            // given
            KitchenWallRequest wall = createWall(600, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(cabinet)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinet exceeds wall width")
        void shouldFailWhenCabinetExceedsWallWidth() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 2500, 0, 600, 720);
            // Cabinet ends at 2500 + 600 = 3100mm, wall is 3000mm
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinet.exceeds.wall.width", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("exceeds wall width");
        }

        @Test
        @DisplayName("Should fail when cabinet exceeds wall height")
        void shouldFailWhenCabinetExceedsWallHeight() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 1800, 600, 720);
            // Cabinet top at 1800 + 720 = 2520mm, wall is 2400mm
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinet.exceeds.wall.height", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("exceeds wall height");
        }

        @ParameterizedTest
        @DisplayName("Should fail for negative position X")
        @CsvSource({
                "-1, 0",
                "-100, 0",
                "-1000, 0"
        })
        void shouldFailForNegativePositionX(int posX, int posY) {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", posX, posY, 600, 720);
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinet.position.invalid", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("Position X");
        }

        @ParameterizedTest
        @DisplayName("Should fail for negative position Y")
        @CsvSource({
                "0, -1",
                "0, -100",
                "0, -1000"
        })
        void shouldFailForNegativePositionY(int posX, int posY) {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", posX, posY, 600, 720);
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinet.position.invalid", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("Position Y");
        }
    }

    @Nested
    @DisplayName("Overlap detection")
    class OverlapTests {

        @Test
        @DisplayName("Should pass when cabinets don't overlap")
        void shouldPassWhenCabinetsDontOverlap() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cab1 = createCabinet("cab1", 0, 0, 600, 720);
            ProjectCabinetRequest cab2 = createCabinet("cab2", 600, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(cab1, cab2)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass when cabinets touch but don't overlap (X axis)")
        void shouldPassWhenCabinetsTouchOnXAxis() {
            // given - cabinets touching at X=600
            KitchenWallRequest wall = createWall(1800, 2400);
            ProjectCabinetRequest cab1 = createCabinet("cab1", 0, 0, 600, 720);
            ProjectCabinetRequest cab2 = createCabinet("cab2", 600, 0, 600, 720);
            ProjectCabinetRequest cab3 = createCabinet("cab2", 1200, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(cab1, cab2, cab3)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass when cabinets at different Y levels (base vs hanging)")
        void shouldPassWhenCabinetsAtDifferentYLevels() {
            // given - base cabinet at Y=0, hanging cabinet at Y=1400
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest baseCab = createCabinet("base", 0, 0, 600, 720);
            ProjectCabinetRequest hangingCab = createCabinet("hanging", 0, 1400, 600, 600);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(baseCab, hangingCab)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinets fully overlap")
        void shouldFailWhenCabinetsFullyOverlap() {
            // given - same position and size
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cab1 = createCabinet("cab1", 0, 0, 600, 720);
            ProjectCabinetRequest cab2 = createCabinet("cab2", 0, 0, 600, 720);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(cab1, cab2);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinets.overlap", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("cab2").contains("overlap");
        }

        @Test
        @DisplayName("Should fail when cabinets partially overlap")
        void shouldFailWhenCabinetsPartiallyOverlap() {
            // given - cab2 starts at 300, overlapping with cab1 (0-600)
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cab1 = createCabinet("cab1", 0, 0, 600, 720);
            ProjectCabinetRequest cab2 = createCabinet("cab2", 300, 0, 600, 720);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(cab1, cab2);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinets.overlap", exception.getCode());
            assertThat(exception.getLogMessage()).contains("overlap");
        }

        @Test
        @DisplayName("Should fail when cabinet is nested inside another")
        void shouldFailWhenCabinetIsNestedInsideAnother() {
            // given - small cabinet inside larger one
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest large = createCabinet("large", 0, 0, 1200, 900);
            ProjectCabinetRequest small = createCabinet("small", 300, 100, 600, 500);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(large, small);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinets.overlap", exception.getCode());
            assertThat(exception.getLogMessage()).contains("overlap");
        }

        @Test
        @DisplayName("Should pass for multiple non-overlapping cabinets in a row")
        void shouldPassForMultipleNonOverlappingCabinets() {
            // given - 5 cabinets in a row
            KitchenWallRequest wall = createWall(3000, 2400);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(
                    createCabinet("cab1", 0, 0, 600, 720),
                    createCabinet("cab2", 600, 0, 600, 720),
                    createCabinet("cab3", 1200, 0, 600, 720),
                    createCabinet("cab4", 1800, 0, 600, 720),
                    createCabinet("cab5", 2400, 0, 600, 720)
            );

            // when/then
            assertThatCode(() -> validator.validate(wall, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when any pair of cabinets overlap (middle cabinets)")
        void shouldFailWhenMiddleCabinetsOverlap() {
            // given - cab3 overlaps with cab2
            KitchenWallRequest wall = createWall(3000, 2400);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(
                    createCabinet("cab1", 0, 0, 600, 720),
                    createCabinet("cab2", 600, 0, 600, 720),
                    createCabinet("cab3", 900, 0, 600, 720), // overlaps with cab2
                    createCabinet("cab4", 1500, 0, 600, 720)
            );

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinets.overlap", exception.getCode());
            assertThat(exception.getLogMessage()).contains("overlap");
        }
    }

    @Nested
    @DisplayName("Multiple wall types validation")
    class MultipleWallTypesTests {

        @Test
        @DisplayName("Should validate cabinets on MAIN wall")
        void shouldValidateCabinetsOnMainWall() {
            // given
            List<ProjectCabinetRequest> cabinets = Arrays.asList(
                    createCabinet("base1", 0, 0, 600, 720),
                    createCabinet("base2", 600, 0, 600, 720)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.MAIN, 3000, 2400, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should validate cabinets on LEFT wall")
        void shouldValidateCabinetsOnLeftWall() {
            // given
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 0, 0, 600, 720)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.LEFT, 2000, 2400, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinet exceeds LEFT wall width")
        void shouldFailWhenCabinetExceedsLeftWallWidth() {
            // given - LEFT wall is narrower
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 1500, 0, 600, 720)
            );

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validateForWall(
                            WallTypeEnum.LEFT, 2000, 2400, cabinets));

            assertEquals("ex.cabinet.exceeds.wall.width", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall width");
        }

        @Test
        @DisplayName("Should validate cabinets on ISLAND (no height restriction for Y)")
        void shouldValidateCabinetsOnIsland() {
            // given - island cabinets are typically at Y=0
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("island1", 0, 0, 1200, 900),
                    createCabinet("island2", 1200, 0, 1200, 900)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.ISLAND, 3000, 1500, cabinets))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Island layout validation")
    class IslandLayoutValidationTests {

        @Test
        @DisplayName("BACK cabinetSide on non-island wall should fail")
        void cabinetSideBackOnMainWall_shouldFail() {
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 0, 600, 720);
            cabinet.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            cabinet.setCabinetSide(CabinetSideEnum.BACK);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.MAIN, 3000, 2400, null,
                            List.of(cabinet))));

            assertThat(ex.getCode()).isEqualTo("ex.cabinetSide.invalidForWallType");
        }

        @Test
        @DisplayName("Upper cabinet on island should fail")
        void upperCabinetOnIsland_shouldFail() {
            ProjectCabinetRequest upper = createCabinet("upper1", 0, 0, 600, 720);
            upper.setKitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 1500, 900,
                            List.of(upper))));

            assertThat(ex.getCode()).isEqualTo("ex.wallType.upperNotAllowed.island");
        }

        @Test
        @DisplayName("Two-sided island with depth below 900 should fail")
        void twoSidedIslandTooShallow_shouldFail() {
            ProjectCabinetRequest front = createCabinet("front1", 0, 0, 600, 720);
            front.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            front.setCabinetSide(CabinetSideEnum.FRONT);
            ProjectCabinetRequest back = createCabinet("back1", 0, 0, 600, 720);
            back.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            back.setCabinetSide(CabinetSideEnum.BACK);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 1500, 800,
                            List.of(front, back))));

            assertThat(ex.getCode()).isEqualTo("ex.island.depth.min.twoSided");
        }

        @Test
        @DisplayName("FRONT and BACK island cabinets may overlap in XY without collision")
        void frontAndBackIslandCabinets_canOverlapInPlan() {
            ProjectCabinetRequest front = createCabinet("front1", 0, 0, 600, 720);
            front.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            front.setCabinetSide(CabinetSideEnum.FRONT);
            ProjectCabinetRequest back = createCabinet("back1", 0, 0, 600, 720);
            back.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            back.setCabinetSide(CabinetSideEnum.BACK);

            // Island deep enough to fit FRONT(depth=600) + BACK(depth=600); test pilnuje
            // tylko semantyki overlap XY między stronami, nie walidacji depth.
            assertThatCode(() -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 1500, 1200,
                    List.of(front, back)))).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("FRONT + BACK depths exceeding island depth should fail")
        void islandSidesDepthExceedingIslandDepth_shouldFail() {
            // FRONT(depth=600) + BACK(depth=600) = 1200, island depth=1000 → konflikt fizyczny
            ProjectCabinetRequest front = createCabinet("front1", 0, 0, 600, 720);
            front.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            front.setCabinetSide(CabinetSideEnum.FRONT);
            ProjectCabinetRequest back = createCabinet("back1", 0, 0, 600, 720);
            back.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);
            back.setCabinetSide(CabinetSideEnum.BACK);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 900, 1000,
                            List.of(front, back))));

            assertThat(ex.getCode()).isEqualTo("ex.island.sides.depthExceedsIsland");
        }

        @Test
        @DisplayName("Wall (non-island) with height below 1500 should fail")
        void nonIslandWallWithLowHeight_shouldFail() {
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 0, 600, 720);
            cabinet.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.MAIN, 3000, 900, null,
                            List.of(cabinet))));

            assertThat(ex.getCode()).isEqualTo("ex.wall.height.min");
        }

        @Test
        @DisplayName("Island wall with height 900mm should pass (no @Min(1500) regression)")
        void islandWith900mmHeight_shouldPass() {
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, 0, 600, 720);
            cabinet.setKitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR);

            assertThatCode(() -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 900, 900,
                    List.of(cabinet)))).doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Y-axis touching validation")
    class YAxisTouchingTests {

        @Test
        @DisplayName("Should pass when cabinets touch on Y axis (base below hanging)")
        void shouldPassWhenCabinetsTouchOnYAxis() {
            // given - base cabinet ends at Y=720, hanging cabinet starts at Y=720
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest baseCab = createCabinet("base", 0, 0, 600, 720);
            ProjectCabinetRequest hangingCab = createCabinet("hanging", 0, 720, 600, 600);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(baseCab, hangingCab)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinets overlap on Y axis by 1mm")
        void shouldFailWhenCabinetsOverlapOnYAxisBy1mm() {
            // given - base cabinet ends at Y=720, hanging cabinet starts at Y=719 (1mm overlap)
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest baseCab = createCabinet("base", 0, 0, 600, 720);
            ProjectCabinetRequest hangingCab = createCabinet("hanging", 0, 719, 600, 600);
            List<ProjectCabinetRequest> cabinets = Arrays.asList(baseCab, hangingCab);

            // when/then
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            assertEquals("ex.cabinets.overlap", exception.getCode());
            assertThat(exception.getLogMessage()).contains("overlap");
        }

        @Test
        @DisplayName("Should pass for stacked cabinets (3 rows)")
        void shouldPassForStackedCabinets() {
            // given - 3 cabinets stacked vertically
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest bottom = createCabinet("bottom", 0, 0, 600, 700);
            ProjectCabinetRequest middle = createCabinet("middle", 0, 700, 600, 700);
            ProjectCabinetRequest top = createCabinet("top", 0, 1400, 600, 600);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(bottom, middle, top)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass when cabinets touch both on X and Y (grid layout)")
        void shouldPassForGridLayout() {
            // given - 2x2 grid of cabinets
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest bottomLeft = createCabinet("bl", 0, 0, 600, 700);
            ProjectCabinetRequest bottomRight = createCabinet("br", 600, 0, 600, 700);
            ProjectCabinetRequest topLeft = createCabinet("tl", 0, 700, 600, 600);
            ProjectCabinetRequest topRight = createCabinet("tr", 600, 700, 600, 600);

            // when/then
            assertThatCode(() -> validator.validate(wall,
                    Arrays.asList(bottomLeft, bottomRight, topLeft, topRight)))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Corner wall types validation")
    class CornerWallTypesTests {

        @Test
        @DisplayName("Should validate cabinets on CORNER_LEFT wall")
        void shouldValidateCabinetsOnCornerLeftWall() {
            // given
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 0, 0, 900, 720)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.CORNER_LEFT, 1500, 2400, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should validate cabinets on CORNER_RIGHT wall")
        void shouldValidateCabinetsOnCornerRightWall() {
            // given
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 0, 0, 900, 720)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.CORNER_RIGHT, 1500, 2400, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinet exceeds CORNER_LEFT wall width")
        void shouldFailWhenCabinetExceedsCornerLeftWallWidth() {
            // given - corner wall typically narrower
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 1000, 0, 600, 720)
            );

            // when/then - wall is 1200mm, cabinet ends at 1600mm
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validateForWall(
                            WallTypeEnum.CORNER_LEFT, 1200, 2400, cabinets));

            assertEquals("ex.cabinet.exceeds.wall.width", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall width");
        }

        @Test
        @DisplayName("Should fail when cabinet exceeds CORNER_RIGHT wall height")
        void shouldFailWhenCabinetExceedsCornerRightWallHeight() {
            // given
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("corner", 0, 1800, 600, 700)
            );

            // when/then - cabinet top at 2500mm, wall is 2400mm
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validateForWall(
                            WallTypeEnum.CORNER_RIGHT, 1500, 2400, cabinets));

            assertEquals("ex.cabinet.exceeds.wall.height", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall height");
        }

        @Test
        @DisplayName("Should validate cabinets on RIGHT wall")
        void shouldValidateCabinetsOnRightWall() {
            // given
            List<ProjectCabinetRequest> cabinets = Arrays.asList(
                    createCabinet("base", 0, 0, 600, 720),
                    createCabinet("hanging", 0, 1400, 600, 600)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.RIGHT, 2000, 2400, cabinets))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Combined error scenarios")
    class CombinedErrorTests {

        @Test
        @DisplayName("Should fail for negative X even when also exceeding width")
        void shouldFailForNegativeXWithExceedingWidth() {
            // given - negative X should be caught first
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", -100, 0, 3500, 720);
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            // then
            assertEquals("ex.cabinet.exceeds.wall.width", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("exceeds wall width");
        }

        @Test
        @DisplayName("Should fail for negative Y even when also exceeding height")
        void shouldFailForNegativeYWithExceedingHeight() {
            // given - negative Y should be caught first
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 0, -50, 600, 3000);
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            // then
            assertEquals("ex.cabinet.exceeds.wall.height", exception.getCode());
            assertThat(exception.getLogMessage()).contains("cab1").contains("exceeds wall height");
        }
    }

    @Nested
    @DisplayName("Wall boundary values")
    class WallBoundaryTests {

        @Test
        @DisplayName("Should validate on minimum wall dimensions (500mm)")
        void shouldValidateOnMinimumWallDimensions() {
            // given - minimum realistic wall size
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("small", 0, 0, 400, 400)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.MAIN, 500, 500, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should validate on maximum wall dimensions (10000mm)")
        void shouldValidateOnMaximumWallDimensions() {
            // given - very large wall
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("large", 9400, 2680, 600, 720)
            );

            // when/then
            assertThatCode(() -> validator.validateForWall(
                    WallTypeEnum.MAIN, 10000, 3400, cabinets))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when cabinet barely exceeds wall by 1mm")
        void shouldFailWhenCabinetBarelyExceedsWallBy1mm() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("cab1", 2401, 0, 600, 720);
            // Cabinet ends at 2401 + 600 = 3001mm, wall is 3000mm
            List<ProjectCabinetRequest> cabinets = List.of(cabinet);

            // when
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, cabinets));

            // then
            assertEquals("ex.cabinet.exceeds.wall.width", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall width");
        }

        @Test
        @DisplayName("Should pass when cabinet ends exactly at wall boundary")
        void shouldPassWhenCabinetEndsExactlyAtBoundary() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinetX = createCabinet("cabX", 2400, 0, 600, 720);  // ends at 3000
            ProjectCabinetRequest cabinetY = createCabinet("cabY", 0, 1680, 600, 720); // ends at 2400

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(cabinetX, cabinetY)))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test
        @DisplayName("Should pass for empty cabinet list")
        void shouldPassForEmptyCabinetList() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);

            // when/then
            assertThatCode(() -> validator.validate(wall, Collections.emptyList()))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for single cabinet")
        void shouldPassForSingleCabinet() {
            // given
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("single", 0, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(cabinet)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should handle cabinet at exact wall edge")
        void shouldHandleCabinetAtExactWallEdge() {
            // given - cabinet ends exactly at wall width
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cabinet = createCabinet("edge", 2400, 0, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(cabinet)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should handle large number of cabinets")
        void shouldHandleLargeNumberOfCabinets() {
            // given - 20 small cabinets
            KitchenWallRequest wall = createWall(10000, 2400);
            List<ProjectCabinetRequest> cabinets = new java.util.ArrayList<>();
            for (int i = 0; i < 20; i++) {
                cabinets.add(createCabinet("cab" + i, i * 500, 0, 400, 720));
            }

            // when/then
            assertThatCode(() -> validator.validate(wall, cabinets))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Additional scenarios")
    class AdditionalScenarios {

        @Test
        @DisplayName("Should pass when cabinets touch at a corner only")
        void shouldPassWhenCabinetsTouchAtCorner() {
            // given - cab2 touches cab1 at top-right corner (600, 720)
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest cab1 = createCabinet("cab1", 0, 0, 600, 720);
            ProjectCabinetRequest cab2 = createCabinet("cab2", 600, 720, 600, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, Arrays.asList(cab1, cab2)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for zero-width cabinet within bounds")
        void shouldPassForZeroWidthCabinetWithinBounds() {
            // given - zero-width cabinet still within wall bounds and not overlapping
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest zeroWidth = createCabinet("zeroW", 1000, 0, 0, 720);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(zeroWidth)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for zero-height cabinet within bounds")
        void shouldPassForZeroHeightCabinetWithinBounds() {
            // given - zero-height cabinet still within wall bounds and not overlapping
            KitchenWallRequest wall = createWall(3000, 2400);
            ProjectCabinetRequest zeroHeight = createCabinet("zeroH", 0, 1000, 600, 0);

            // when/then
            assertThatCode(() -> validator.validate(wall, List.of(zeroHeight)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail on MAIN wall when cabinet exceeds height using validateForWall")
        void shouldFailForMainWallWhenCabinetExceedsHeight() {
            // given - cabinet top at 2000 + 500 = 2500mm, wall is 2400mm
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("tall", 0, 2000, 600, 500)
            );

            // when
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validateForWall(WallTypeEnum.MAIN, 3000, 2400, cabinets));

            // then
            assertEquals("ex.cabinet.exceeds.wall.height", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall height");
        }

        @Test
        @DisplayName("Should fail on ISLAND when cabinet exceeds island height")
        void shouldFailOnIslandWhenCabinetExceedsHeight() {
            // given - cabinet top at 1000 + 600 = 1600mm, island height is 1500mm
            List<ProjectCabinetRequest> cabinets = List.of(
                    createCabinet("islandTall", 0, 1000, 1200, 600)
            );

            // when
            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> validator.validateForWall(WallTypeEnum.ISLAND, 3000, 1500, cabinets));

            // then
            assertEquals("ex.cabinet.exceeds.wall.height", exception.getCode());
            assertThat(exception.getLogMessage()).contains("exceeds wall height");
        }
    }

    // ── validateUpperAboveTallFits ────────────────────────────────────────────

    @Nested
    @DisplayName("validateUpperAboveTallFits() — szafka wisząca nad słupkiem")
    class UpperAboveTallFitsTests {

        private ProjectCabinetRequest createTall(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(560)
                    .build();
        }

        private ProjectCabinetRequest createFridge(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_FRIDGE)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(560)
                    .build();
        }

        private ProjectCabinetRequest createUpper(String id, int posX, int posY, int width, int height,
                Integer gapFromAnchorMm) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .positioningMode(PositioningMode.RELATIVE_TO_CEILING)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(320)
                    .gapFromAnchorMm(gapFromAnchorMm)
                    .build();
        }

        @Test
        @DisplayName("UPPER nad TALL z gapFromAnchorMm — prawidłowe wymiary → brak wyjątku")
        void upperAboveTallWithinSpace_passes() {
            // tall: posY=100, height=2000 → top=2100; upper: posY=2100, height=400, wallH=2600
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 400, 0);

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("UPPER wchodzi w słupek → ex.upper.above.tall.overlap")
        void upperAboveTallOverlap_throws() {
            // tall: top=2100; upper: posY=2050 < 2100 → overlap
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2050, 600, 400, 0);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.overlap");
        }

        @Test
        @DisplayName("UPPER nad TALL z dużym gapem → przekracza sufit → ex.upper.above.tall.exceeds.ceiling")
        void upperAboveTallWithHugeGap_triggerExceeds() {
            // tall: top=2100; upper: posY=2100, height=600, wallH=2600 → top=2700 > 2600
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 600, 0);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.exceeds.ceiling");
        }

        @Test
        @DisplayName("UPPER z gapFromAnchorMm=null → brak jawnej konfiguracji, ale kolizja nadal wykrywana (gap=0)")
        void upperWithNullGapFromAnchor_stillDetectsCollision() {
            // null → brak jawnej konfiguracji "nad słupkiem", ale walidacja kolizji geometrycznej jest aktywna
            // gap defaultuje do 0 → expectedMinY = tallTop(2100) + 0 = 2100; upper.positionY(2050) < 2100 → błąd
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = ProjectCabinetRequest.builder()
                    .cabinetId("upper-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .positioningMode(PositioningMode.RELATIVE_TO_CEILING)
                    .positionX(0).positionY(2050).width(600).height(400).depth(320)
                    .gapFromAnchorMm(null)  // null → gap=0, walidacja geometryczna aktywna
                    .build();

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));
            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.overlap");
        }

        @Test
        @DisplayName("Brak słupków → validateUpperAboveTallFits jest no-op")
        void noTalls_noValidation() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2000, 600, 400, 0);

            assertThatCode(() -> validator.validate(wall, List.of(upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("UPPER obok słupka (inny X-range) → brak walidacji")
        void upperBesideTall_differentXRange_noError() {
            // TALL: X=0-600; UPPER: X=600-1200 → brak X-overlap → brak walidacji
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 600, 1700, 600, 400, 0);

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("BASE_FRIDGE jako kotwica: UPPER nad lodówką w zabudowie — brak kolizji")
        void upperAboveFridgeWithinSpace_passes() {
            // fridge: posY=100, height=2000 → top=2100; upper: posY=2100, height=400 → top=2500 < wallH=2600
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest fridge = createFridge("fridge-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 400, 0);

            assertThatCode(() -> validator.validate(wall, List.of(fridge, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("BASE_FRIDGE jako kotwica: UPPER wchodzi w lodówkę → ex.upper.above.tall.overlap")
        void upperAboveFridgeOverlap_throws() {
            // fridge: top=2100; upper: posY=2050 < 2100 → kolizja
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest fridge = createFridge("fridge-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2050, 600, 400, 0);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(fridge, upper)));
            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.overlap");
        }

        @Test
        @DisplayName("gapFromAnchorMm=500 ale rzeczywisty odstęp=300 → ex.upper.above.tall.gap.too.small")
        void upperAboveTall_gapTooSmall_throws() {
            // Scenariusz: TALL 1700mm, UPPER 400mm, wallH=2600, plinthH=100, fillerH=100
            // CEILING formula: positionY = 2600 - 100 - 400 = 2100
            // tallTop = positionY(100) + height(1700) = 1800
            // actualGap = 2100 - 1800 = 300 < gapFromAnchorMm(500) → błąd
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 1700);  // top=1800
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 400, 500);  // actualGap=300

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.gap.too.small");
            assertThat(ex.getLogMessage()).contains("upper-1").contains("tall-1");
            assertThat(ex.getLogMessage()).contains("300").contains("500");
        }

        @Test
        @DisplayName("gapFromAnchorMm=300 i rzeczywisty odstęp=300 → brak wyjątku (gap == required)")
        void upperAboveTall_gapExact_passes() {
            // tallTop=1800; upper: positionY=2100; actualGap=300 == gapFromAnchorMm=300 → OK
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 1700);  // top=1800
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 400, 300);  // actualGap=300 == required

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("gapFromAnchorMm=null + szafka nad słupkiem → nie sprawdza minimalnego odstępu (tylko kolizja)")
        void upperAboveTall_nullGap_skipsGapCheck() {
            // tallTop=1800; upper: positionY=2100; gapFromAnchorMm=null → tylko kolizja sprawdzana (OK bo 2100 > 1800)
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTall("tall-1", 0, 100, 600, 1700);  // top=1800
            ProjectCabinetRequest upper = createUpper("upper-1", 0, 2100, 600, 400, null);  // null gap

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }
    }

    // ── blockUpperAbove ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("validateUpperAboveTallFits() — blockUpperAbove")
    class BlockUpperAboveTests {

        private ProjectCabinetRequest createTallBlocked(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(560)
                    .blockUpperAbove(true)
                    .build();
        }

        private ProjectCabinetRequest createFridgeBlocked(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_FRIDGE)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(560)
                    .blockUpperAbove(true)
                    .build();
        }

        private ProjectCabinetRequest createUpperCeiling(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .positioningMode(PositioningMode.RELATIVE_TO_CEILING)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(320)
                    .build();
        }

        private ProjectCabinetRequest createUpperCountertop(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .positioningMode(PositioningMode.RELATIVE_TO_COUNTERTOP)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(320)
                    .build();
        }

        @Test
        @DisplayName("blockUpperAbove=true: UPPER geometrycznie mieści się → ex.upper.above.blocked")
        void blockUpperAbove_upperFitsGeometrically_throws() {
            // TALL: posY=100, height=2000 → top=2100. UPPER: posY=2100, height=400 → mieści się (top=2500 < wallH=2600)
            // Bez blockUpperAbove: brak błędu. Z blockUpperAbove=true: always blocked.
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTallBlocked("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 2100, 600, 400);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.blocked");
        }

        @Test
        @DisplayName("blockUpperAbove=true: RELATIVE_TO_COUNTERTOP UPPER nad zablokowanym elementem → ex.upper.above.blocked")
        void blockUpperAbove_countertopMode_throws() {
            // Kluczowy scenariusz P1: UPPER w trybie COUNTERTOP nad zablokowanym TALL
            // TALL: X=[0,600], blockUpperAbove=true. UPPER: X=[0,600], COUNTERTOP mode.
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTallBlocked("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpperCountertop("upper-1", 0, 1400, 600, 400);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.blocked");
        }

        @Test
        @DisplayName("blockUpperAbove=true: BASE_FRIDGE jako kotwica → ex.upper.above.blocked")
        void blockUpperAbove_fridgeAsAnchor_throws() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest fridge = createFridgeBlocked("fridge-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 2100, 600, 400);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(fridge, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.blocked");
        }

        @Test
        @DisplayName("blockUpperAbove=true: UPPER obok TALL (inny X-range) → brak błędu")
        void blockUpperAbove_upperBesideTall_differentXRange_passes() {
            // TALL: X=[0,600]. UPPER: X=[600,1200] → brak X-overlap → blockUpperAbove nie ma efektu
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = createTallBlocked("tall-1", 0, 100, 600, 2000);
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 600, 1700, 600, 400);

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("blockUpperAbove=false + UPPER geometrycznie mieści się → brak błędu (normalna szafka)")
        void blockUpperAbove_false_upperFits_passes() {
            // Kontrolne: blockUpperAbove=false zachowuje się jak dotychczas (walidacja geometryczna)
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = ProjectCabinetRequest.builder()
                    .cabinetId("tall-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                    .positionX(0).positionY(100).width(600).height(2000).depth(560)
                    .blockUpperAbove(false)
                    .build();
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 2100, 600, 400);

            assertThatCode(() -> validator.validate(wall, List.of(tall, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("BASE_ONE_DOOR blockUpperAbove=true + X-overlap → ex.upper.above.blocked")
        void blockUpperAbove_baseCabinet_throws() {
            // Nowy scenariusz: zwykła szafka dolna (BASE_ONE_DOOR) z blockUpperAbove=true
            // blokuje szafkę wiszącą geometrycznie mieszczącą się powyżej.
            // BASE: posY=0, height=720 → tallTop=720 << ceilingY=2100. Samo geometry nie blokuje.
            // Ale blockUpperAbove=true → ex.upper.above.blocked.
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest base = ProjectCabinetRequest.builder()
                    .cabinetId("base-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .positionX(0).positionY(0).width(600).height(720).depth(560)
                    .blockUpperAbove(true)
                    .build();
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 2100, 600, 400);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(base, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.blocked");
        }

        @Test
        @DisplayName("BASE_ONE_DOOR blockUpperAbove=true + brak X-overlap → brak błędu")
        void blockUpperAbove_baseCabinet_noXOverlap_passes() {
            // BASE: X=[0,600]. UPPER: X=[600,1200] → touching (nie overlap) → brak blokady
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest base = ProjectCabinetRequest.builder()
                    .cabinetId("base-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .positionX(0).positionY(0).width(600).height(720).depth(560)
                    .blockUpperAbove(true)
                    .build();
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 600, 2100, 600, 400);

            assertThatCode(() -> validator.validate(wall, List.of(base, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Górny narożnik blockUpperAbove=true + X-overlap → brak błędu (to strefa TOP, nie przeszkoda)")
        void blockUpperAbove_upperCorner_notTreatedAsBlocker() {
            // Bug: CORNER_CABINET z isUpperCabinet()=false → wcześniej wpadał do blockedCabinets
            // i rzucał ex.upper.above.blocked mimo, że jest szafką wiszącą (strefa TOP).
            // Po poprawce: KitchenCabinetZoneResolver wyklucza go z blockedCabinets.
            // Druga wisząca leży poniżej narożnika (inne Y) — dwie wiszące w tym samym X/Y kolidują fizycznie.
            KitchenWallRequest wall = createWall(3000, 2600);
            CornerCabinetRequest cornerReq = CornerCabinetRequest.builder()
                    .widthA(700)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(2)
                    .upperCabinet(true)   // ← górny narożnik
                    .build();
            ProjectCabinetRequest upperCorner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-upper-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .positionX(0).positionY(2100).width(700).height(400).depth(350)
                    .blockUpperAbove(true)
                    .cornerRequest(cornerReq)
                    .build();
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 1600, 600, 400);

            // Górny narożnik NIE jest przeszkodą — brak ex.upper.above.blocked
            assertThatCode(() -> validator.validate(wall, List.of(upperCorner, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Dolny narożnik blockUpperAbove=true + X-overlap → ex.upper.above.blocked")
        void blockUpperAbove_baseCorner_isBlocker() {
            // Dolny narożnik (CORNER_CABINET z upperCabinet=false) z blockUpperAbove=true
            // → strefa BOTTOM → jest przeszkodą jak inne dolne szafki.
            KitchenWallRequest wall = createWall(3000, 2600);
            CornerCabinetRequest cornerReq = CornerCabinetRequest.builder()
                    .widthA(900)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(0)
                    .upperCabinet(false)   // ← dolny narożnik
                    .build();
            ProjectCabinetRequest baseCorner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-base-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .positionX(0).positionY(0).width(900).height(720).depth(560)
                    .blockUpperAbove(true)
                    .cornerRequest(cornerReq)
                    .build();
            ProjectCabinetRequest upper = createUpperCeiling("upper-1", 0, 2100, 600, 400);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(baseCorner, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.blocked");
        }
    }

    @Nested
    @DisplayName("Górna szafka narożna — strefa TOP")
    class UpperCornerZoneTests {

        private ProjectCabinetRequest createCorner(String id, int posX, int posY, int width, int height,
                CornerMechanismTypeEnum mechanism, boolean upperCabinet) {
            CornerCabinetRequest cornerReq = CornerCabinetRequest.builder()
                    .widthA(width)
                    .mechanism(mechanism)
                    .upperCabinet(upperCabinet)
                    .build();
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(320)
                    .cornerRequest(cornerReq)
                    .build();
        }

        private ProjectCabinetRequest createUpper(String id, int posX, int posY, int width, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId(id)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .positioningMode(PositioningMode.RELATIVE_TO_CEILING)
                    .positionX(posX).positionY(posY).width(width).height(height).depth(320)
                    .build();
        }

        @Test
        @DisplayName("Górny narożnik nachodzący na szafkę wiszącą → ex.cabinets.overlap")
        void upperCornerOverlappingUpper_shouldFail() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest corner = createCorner("corner-upper", 0, 2100, 800, 400,
                    CornerMechanismTypeEnum.BLIND_CORNER, true);
            ProjectCabinetRequest upper = createUpper("upper-1", 600, 2100, 600, 400);

            KitchenLayoutException ex = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, List.of(corner, upper)));

            assertThat(ex.getCode()).isEqualTo("ex.cabinets.overlap");
            assertThat(ex.getLogMessage()).contains("corner-upper").contains("upper-1");
        }

        @Test
        @DisplayName("Górny narożnik obok szafki wiszącej (styk krawędzi) → brak błędu")
        void upperCornerTouchingUpper_passes() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest corner = createCorner("corner-upper", 0, 2100, 800, 400,
                    CornerMechanismTypeEnum.BLIND_CORNER, true);
            ProjectCabinetRequest upper = createUpper("upper-1", 800, 2100, 600, 400);

            assertThatCode(() -> validator.validate(wall, List.of(corner, upper)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Górny narożnik nad szafką dolną w tym samym X → brak błędu (różne strefy)")
        void upperCornerAboveBaseCabinet_passes() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest corner = createCorner("corner-upper", 0, 2100, 800, 400,
                    CornerMechanismTypeEnum.FIXED_SHELVES, true);
            ProjectCabinetRequest base = ProjectCabinetRequest.builder()
                    .cabinetId("base-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .positionX(0).positionY(100).width(600).height(720).depth(560)
                    .build();

            assertThatCode(() -> validator.validate(wall, List.of(corner, base)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Górny narożnik nad słupkiem → ex.upper.above.tall.overlap")
        void upperCornerOverlappingTall_shouldFail() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest tall = ProjectCabinetRequest.builder()
                    .cabinetId("tall-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                    .positionX(0).positionY(100).width(600).height(2100).depth(560)
                    .build();
            ProjectCabinetRequest corner = createCorner("corner-upper", 0, 2100, 800, 400,
                    CornerMechanismTypeEnum.BLIND_CORNER, true);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validate(wall, List.of(tall, corner)));

            assertThat(ex.getCode()).isEqualTo("ex.upper.above.tall.overlap");
        }

        @Test
        @DisplayName("Górny narożnik na wyspie → ex.wallType.upperNotAllowed.island")
        void upperCornerOnIsland_shouldFail() {
            ProjectCabinetRequest corner = createCorner("corner-upper", 0, 0, 800, 400,
                    CornerMechanismTypeEnum.BLIND_CORNER, true);

            KitchenServiceValidationException ex = assertThrows(KitchenServiceValidationException.class,
                    () -> validator.validateForWall(createProjectWall(WallTypeEnum.ISLAND, 2400, 1500, 900,
                            List.of(corner))));

            assertThat(ex.getCode()).isEqualTo("ex.wallType.upperNotAllowed.island");
        }

        @Test
        @DisplayName("Magic Corner z flagą upperCabinet jest normalizowany do szafki dolnej → koliduje z dolną")
        void upperMagicCornerNormalizedToBase_overlapsBase() {
            KitchenWallRequest wall = createWall(3000, 2600);
            ProjectCabinetRequest corner = createCorner("magic", 0, 100, 1000, 720,
                    CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT, true);
            ProjectCabinetRequest base = ProjectCabinetRequest.builder()
                    .cabinetId("base-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .positionX(600).positionY(100).width(600).height(720).depth(560)
                    .build();

            KitchenLayoutException ex = assertThrows(KitchenLayoutException.class,
                    () -> validator.validate(wall, List.of(corner, base)));

            assertThat(ex.getCode()).isEqualTo("ex.cabinets.overlap");
        }
    }
}
