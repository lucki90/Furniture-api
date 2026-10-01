package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.blindCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@DisplayName("CrossWallPlacementValidator")
class CrossWallPlacementValidatorTest {

    private final CrossWallPlacementValidator validator = new CrossWallPlacementValidator(
            new WallTopologyResolver(),
            new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver()));

    @Test
    @DisplayName("G1: kolizja szafek z dwóch ścian → ex.cabinets.overlap.cross.wall z argumentami")
    void overlapThrowsDomainError() {
        List<ProjectWallRequest> walls = List.of(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1800, 600)));

        assertThatThrownBy(() -> validator.validate(walls, null, SETTINGS))
                .isInstanceOfSatisfying(KitchenLayoutException.class, exception -> {
                    assertThat(exception.getCode()).isEqualTo(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL);
                    assertThat(exception.getArguments()).containsEntry("cabinetId1", "m1")
                            .containsEntry("wallType1", "MAIN")
                            .containsEntry("cabinetId2", "l1")
                            .containsEntry("wallType2", "LEFT")
                            .containsEntry("level", "BASE");
                });
    }

    @Test
    @DisplayName("G6: dwie szafki narożne w jednym narożniku → ex.corner.cabinet.duplicate")
    void duplicateCornerCabinetsThrow() {
        List<ProjectWallRequest> walls = List.of(
                wall(WallTypeEnum.MAIN, 3000, lCorner("l-corner", 0, 900, 900)),
                wall(WallTypeEnum.LEFT, 2400, blindCorner("blind", 1400, 1000, 450)));

        assertThatThrownBy(() -> validator.validate(walls, null, SETTINGS))
                .isInstanceOfSatisfying(KitchenLayoutException.class, exception ->
                        assertThat(exception.getCode()).isEqualTo(CornerIssueCodes.CORNER_CABINET_DUPLICATE));
    }

    @Test
    @DisplayName("G2: bez kolizji → ostrzeżenia z kodami i argumentami oraz topologia")
    void warningsReturnedWithTopology() {
        List<ProjectWallRequest> walls = List.of(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1200, 600)));

        CrossWallValidationResult result = validator.validate(walls, null, SETTINGS);

        assertThat(result.topology().corners()).extracting(WallCorner::connectionType)
                .containsExactly(WallConnectionType.L_CORNER_LEFT);
        assertThat(result.warnings()).extracting(LayoutWarningResponse::getCode).containsExactly(
                CornerIssueCodes.CLEARANCE_TOO_SMALL, CornerIssueCodes.FRONT_BLOCKED);
        assertThat(result.warnings().get(0).getArguments()).containsEntry("cabinetId", "l1")
                .containsEntry("requiredMm", "628")
                .containsEntry("actualMm", "600");
    }

    @Test
    @DisplayName("układ z auto-przesunięciem frontu (strefa 628 mm) → bez błędów i bez ostrzeżenia o luzie")
    void autoOffsetLayoutPasses() {
        List<ProjectWallRequest> walls = List.of(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.RIGHT, 2400, base("r1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 2400 - 628 - 600, 600)));

        CrossWallValidationResult result = validator.validate(walls, null, SETTINGS);

        assertThat(result.warnings()).extracting(LayoutWarningResponse::getCode)
                .containsExactly(CornerIssueCodes.FRONT_BLOCKED);
    }

    @Test
    @DisplayName("projekt bez narożników → brak ostrzeżeń")
    void noCorners() {
        CrossWallValidationResult result = validator.validate(
                List.of(wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600))), null, SETTINGS);

        assertThat(result.topology().corners()).isEmpty();
        assertThat(result.warnings()).isEmpty();
    }
}
