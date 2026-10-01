package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Połączenie blatów w narożniku: ustawienie ściany bocznej, starsza podpowiedź z {@code connections} i domyślne.
 * Ściana A ma indeks 0, ściana B (boczna) — 1.
 */
@DisplayName("CornerJointConfigResolver")
class CornerJointConfigResolverTest {

    private static final int WALL_A = 0;
    private static final int WALL_B = 1;

    private static ProjectWallRequest sideWall(CornerJointRequest cornerJoint) {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.LEFT)
                .widthMm(2400)
                .heightMm(2600)
                .countertop(CountertopRequest.builder().cornerJoint(cornerJoint).build())
                .build();
    }

    @Test
    @DisplayName("bez ustawienia i bez podpowiedzi: łyżwa, blat przechodzący z reguły")
    void defaults() {
        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, sideWall(null), null))
                .isEqualTo(CornerJointConfig.DEFAULT);
        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, null, null))
                .isEqualTo(new CornerJointConfig(CornerJointType.LYZWA, null));
    }

    @Test
    @DisplayName("ustawienie ściany bocznej ma pierwszeństwo przed starszą podpowiedzią")
    void wallSettingWinsOverLegacyHint() {
        ProjectWallRequest wall = sideWall(CornerJointRequest.builder().type(CornerJointType.MITER_45).build());

        CornerJointConfig config = CornerJointConfigResolver.resolve(
                WALL_A, WALL_B, wall, CountertopJointType.ALUMINUM_STRIP);

        assertThat(config.type()).isEqualTo(CornerJointType.MITER_45);
    }

    @Test
    @DisplayName("starsza podpowiedź: MITER_JOINT oznaczał łyżwę, ALUMINUM_STRIP — listwę, pozostałe — łyżwę")
    void legacyHintMapping() {
        ProjectWallRequest wall = sideWall(null);

        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, wall, CountertopJointType.MITER_JOINT).type())
                .isEqualTo(CornerJointType.LYZWA);
        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, wall, CountertopJointType.ALUMINUM_STRIP).type())
                .isEqualTo(CornerJointType.ALUMINUM_STRIP);
        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, wall, CountertopJointType.SEAMLESS).type())
                .isEqualTo(CornerJointType.LYZWA);
    }

    @Test
    @DisplayName("wybór blatu przechodzącego: ta ściana → B, sąsiednia → A, AUTO i brak → reguła")
    void passThroughSelection() {
        assertThat(passThrough(CornerPassThrough.THIS_WALL)).isEqualTo(WALL_B);
        assertThat(passThrough(CornerPassThrough.NEIGHBOR)).isEqualTo(WALL_A);
        assertThat(passThrough(CornerPassThrough.AUTO)).isNull();
        assertThat(passThrough(null)).isNull();
    }

    @Test
    @DisplayName("ustawienie bez typu złącza zostawia typ z podpowiedzi albo domyślny")
    void passThroughOnly_keepsDefaultType() {
        ProjectWallRequest wall = sideWall(CornerJointRequest.builder().passThrough(CornerPassThrough.NEIGHBOR).build());

        assertThat(CornerJointConfigResolver.resolve(WALL_A, WALL_B, wall, null))
                .isEqualTo(new CornerJointConfig(CornerJointType.LYZWA, WALL_A));
    }

    private static Integer passThrough(CornerPassThrough passThrough) {
        ProjectWallRequest wall = sideWall(CornerJointRequest.builder().passThrough(passThrough).build());
        return CornerJointConfigResolver.resolve(WALL_A, WALL_B, wall, null).passThroughWallIndex();
    }
}
