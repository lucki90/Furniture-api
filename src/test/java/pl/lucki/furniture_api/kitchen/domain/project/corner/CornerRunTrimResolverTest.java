package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.blindCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.tall;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.upper;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.layout.RunSpan;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Przycięcia blatu i cokołu w narożniku. Ściany: MAIN 3000 mm (indeks 0) i LEFT 2400 mm (indeks 1), narożnik
 * {@code MAIN.START ↔ LEFT.END}. Szafki dolne 560 mm (zasięg 578), narożne 510 mm (zasięg 528), cofnięcie cokołu
 * 40 mm, luz narożny 50 mm, blat 600 mm. Domyślne złącze to łyżwa z wcięciem 30 mm: blat ściany dostawionej (męski)
 * wchodzi 30 mm za front blatu przechodzącego (żeńskiego).
 */
@DisplayName("CornerRunTrimResolver")
class CornerRunTrimResolverTest {

    private static final int MAIN = 0;
    private static final int LEFT = 1;

    private final CornerRunTrimResolver resolver =
            new CornerRunTrimResolver(new CornerFootprintFactory(), new CornerOwnershipResolver());
    private final WallTopologyResolver topologyResolver = new WallTopologyResolver();

    private CornerRunTrims resolve(ProjectWallRequest... walls) {
        List<ProjectWallRequest> wallList = List.of(walls);
        return resolver.resolve(wallList, topologyResolver.resolve(wallList, null), SETTINGS);
    }

    private static ProjectWallRequest withCountertop(ProjectWallRequest wall, CountertopRequest countertop) {
        wall.setCountertop(countertop);
        return wall;
    }

    private static ProjectWallRequest withPlinth(ProjectWallRequest wall, PlinthRequest plinth) {
        wall.setPlinth(plinth);
        return wall;
    }

    @Test
    @DisplayName("szafka MAIN w narożniku, LEFT za luzem narożnym: blat MAIN do ściany, LEFT 30 mm za front blatu MAIN")
    void standardCorner_ownerPassesThroughAndPartnerEndsAtOwnerCountertop() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600), base("m2", 600, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)));

        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(new RunTrim(0, null));
        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(new RunTrim(null, 1830));
        assertThat(trims.countertopJoints()).singleElement()
                .satisfies(joint -> assertThat(joint.ownerWallIndex()).isEqualTo(MAIN));
    }

    @Test
    @DisplayName("cokoły zamykają narożnik w płaszczyznach cokołów (zasięg − cofnięcie)")
    void standardCorner_plinthsMeetAtPlinthPlanes() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)));

        // MAIN zaczyna się na płaszczyźnie cokołu LEFT (578 − 40), LEFT dochodzi do płaszczyzny cokołu MAIN.
        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(538, null));
        assertThat(trims.trimsFor(LEFT).plinth()).isEqualTo(new RunTrim(null, 2400 - 538));
    }

    @Test
    @DisplayName("szafki ściany dostawionej daleko od narożnika — przebiegi bez zmian i bez połączenia blatów")
    void partnerFarFromCorner_noTrims() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 0, 600)));

        assertThat(trims.trimsFor(MAIN)).isEqualTo(WallRunTrims.NONE);
        assertThat(trims.trimsFor(LEFT)).isEqualTo(WallRunTrims.NONE);
        assertThat(trims.countertopJoints()).isEmpty();
    }

    @Test
    @DisplayName("narożnik L: blat LEFT pokrywa ramię B za kwadratem narożnym, cokół LEFT dochodzi do ramienia")
    void lCorner_partnerCoversArmBeyondCornerSquare() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, lCorner("mc", 0, 900, 900), base("m2", 900, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 900, 600)));

        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(new RunTrim(0, null));
        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(new RunTrim(null, 1830));
        assertThat(trims.trimsFor(LEFT).countertop().supports()).containsExactly(new RunSpan(1500, 2400));
        // Płaszczyzna cokołu ramienia L: 528 − 40 = 488 — po obu stronach narożnika.
        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(488, null));
        assertThat(trims.trimsFor(LEFT).plinth()).isEqualTo(new RunTrim(null, 2400 - 488));
    }

    @Test
    @DisplayName("ślepy narożnik: blat LEFT wchodzi na wcięcie za front blatu MAIN nad częścią ślepą")
    void blindCorner_partnerCountertopEndsAtOwnerEdge() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, blindCorner("mb", 0, 1000, 500)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1272, 600)));

        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(new RunTrim(null, 1830));
        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(538, null));
        assertThat(trims.trimsFor(LEFT).plinth()).isEqualTo(new RunTrim(null, 2400 - 488));
    }

    @Test
    @DisplayName("szafka L ostatnia na LEFT: LEFT jest właścicielem, blat MAIN zaczyna się 30 mm za frontem blatu LEFT")
    void ownerOnWallB_mainStartsAtPartnerCountertopEdge() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 900, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 0, 600), lCorner("lc", 1500, 900, 900)));

        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(new RunTrim(null, 2400));
        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(new RunTrim(570, null));
        assertThat(trims.trimsFor(MAIN).countertop().supports()).containsExactly(new RunSpan(0, 900));
        assertThat(trims.countertopJoints()).singleElement()
                .satisfies(joint -> assertThat(joint.ownerWallIndex()).isEqualTo(LEFT));
    }

    @Test
    @DisplayName("narożnik MAIN.END ↔ RIGHT.START: blat MAIN do końca ściany, RIGHT od wcięcia za frontem blatu MAIN")
    void rightCorner_trimsAtMainEndAndRightStart() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 2400, 600)),
                wall(WallTypeEnum.RIGHT, 2400, base("r1", 628, 600)));

        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(new RunTrim(null, 3000));
        assertThat(trims.trimsFor(1).countertop().trim()).isEqualTo(new RunTrim(570, null));
    }

    @Test
    @DisplayName("ręczna głębokość blatu właściciela wyznacza koniec blatu ściany dostawionej")
    void manualOwnerDepth_definesPartnerCountertopEnd() {
        CornerRunTrims trims = resolve(
                withCountertop(wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                        CountertopRequest.builder().manualDepthMm(650).build()),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)));

        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(new RunTrim(null, 1780));
    }

    @Test
    @DisplayName("wyłączony blat ściany dostawionej: bez przycięć blatu i bez połączenia; cokoły nadal przycinane")
    void partnerCountertopDisabled_onlyPlinthTrims() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                withCountertop(wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)),
                        CountertopRequest.builder().enabled(false).build()));

        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(RunTrim.NONE);
        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(RunTrim.NONE);
        assertThat(trims.countertopJoints()).isEmpty();
        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(538, null));
    }

    @Test
    @DisplayName("słupek w narożniku przerywa blat (bez przycięć blatu), ale zamyka cokół")
    void tallAtCorner_noCountertopTrimsButPlinthTrims() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, tall("t1", 0, 600), base("m2", 600, 600)),
                wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)));

        assertThat(trims.trimsFor(MAIN).countertop().trim()).isEqualTo(RunTrim.NONE);
        assertThat(trims.trimsFor(LEFT).countertop().trim()).isEqualTo(RunTrim.NONE);
        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(538, null));
        assertThat(trims.trimsFor(LEFT).plinth()).isEqualTo(new RunTrim(null, 1862));
    }

    @Test
    @DisplayName("cofnięcie cokołu ściany wyznacza płaszczyznę jej cokołu")
    void plinthSetback_definesPlinthPlane() {
        CornerRunTrims trims = resolve(
                wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)),
                withPlinth(wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)),
                        PlinthRequest.builder().setbackMm(60).build()));

        assertThat(trims.trimsFor(MAIN).plinth()).isEqualTo(new RunTrim(518, null));
    }

    @Test
    @DisplayName("same szafki wiszące i projekt bez narożników — brak przycięć")
    void noBaseCabinetsOrNoCorners_noTrims() {
        CornerRunTrims uppersOnly = resolve(
                wall(WallTypeEnum.MAIN, 3000, upper("u1", 0, 600)),
                wall(WallTypeEnum.LEFT, 2400, upper("lu1", 1800, 600)));
        CornerRunTrims singleWall = resolve(wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600)));

        assertThat(uppersOnly.trimsFor(MAIN)).isEqualTo(WallRunTrims.NONE);
        assertThat(uppersOnly.countertopJoints()).isEmpty();
        assertThat(singleWall.trimsByWallIndex()).isEmpty();
    }
}
