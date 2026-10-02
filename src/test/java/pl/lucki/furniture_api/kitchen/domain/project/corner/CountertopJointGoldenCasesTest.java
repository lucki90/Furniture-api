package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.lCorner;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.wall;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Przypadki wzorcowe K1–K7 łączenia blatów w narożniku — te same nazwy i wartości co spec frontu
 * ({@code countertop-joint-golden-cases.spec.ts}), patrz {@code _docs/plan-laczenie-blatow.md}.
 *
 * <p>MAIN 3000 mm (indeks 0) i LEFT 2400 mm (indeks 1), narożnik {@code MAIN.START ↔ LEFT.END}; blat 600 mm, nawisy
 * boczne 0 mm, wcięcie łyżwy 30 mm. Przebieg blatu to odcinek od początku pierwszego do końca ostatniego segmentu, w mm
 * od START ściany.</p>
 */
@DisplayName("Łączenie blatów w narożniku — przypadki wzorcowe K1–K7")
class CountertopJointGoldenCasesTest {

    private static final int MAIN = 0;
    private static final int LEFT = 1;

    private final CornerRunTrimResolver resolver =
            new CornerRunTrimResolver(new CornerFootprintFactory(), new CornerOwnershipResolver());
    private final WallTopologyResolver topologyResolver = new WallTopologyResolver();
    private final CountertopCalculationService countertopService = new CountertopCalculationService();

    /**
     * Przebieg blatu ściany po rozstrzygnięciu narożników; {@code null} — ściana nie ma blatu.
     */
    private record Run(int startMm, int endMm) {
    }

    private record Result(Run main, Run left, CornerRunTrims trims) {
    }

    private Result calculate(ProjectWallRequest main, ProjectWallRequest left) {
        return calculate(main, left, null);
    }

    private Result calculate(ProjectWallRequest main, ProjectWallRequest left,
            @Nullable List<WallConnectionRequest> legacyHints) {
        List<ProjectWallRequest> walls = List.of(main, left);
        CornerRunTrims trims = resolver.resolve(walls, topologyResolver.resolve(walls, legacyHints), SETTINGS);
        return new Result(run(main, trims.trimsFor(MAIN)), run(left, trims.trimsFor(LEFT)), trims);
    }

    @Nullable
    private Run run(ProjectWallRequest wall, WallRunTrims trims) {
        CountertopResponse response = countertopService.calculateCountertop(
                wall.getCabinets(), wall.getCountertop(), wall.getWidthMm(), 100, trims.countertop());
        if (!response.isEnabled()) {
            return null;
        }
        List<CountertopSegmentResponse> segments = response.getSegments();
        CountertopSegmentResponse last = segments.get(segments.size() - 1);
        return new Run(segments.get(0).getPositionX(), last.getPositionX() + last.getLengthMm());
    }

    private static ProjectWallRequest mainWithCornerCabinet() {
        return wall(WallTypeEnum.MAIN, 3000, base("m1", 0, 600), base("m2", 600, 600));
    }

    private static ProjectWallRequest mainWithLCorner() {
        return wall(WallTypeEnum.MAIN, 3000, lCorner("mc", 0, 900, 900), base("m2", 900, 600));
    }

    private static ProjectWallRequest leftBeforeCornerZone(@Nullable CornerJointRequest joint) {
        return withJoint(wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600)), joint);
    }

    private static ProjectWallRequest withJoint(ProjectWallRequest wall, @Nullable CornerJointRequest joint) {
        wall.setCountertop(CountertopRequest.builder().cornerJoint(joint).build());
        return wall;
    }

    private static CornerJointRequest joint(CornerJointType type) {
        return CornerJointRequest.builder().type(type).build();
    }

    @Test
    @DisplayName("K1: łyżwa — blat MAIN (żeński) do ściany, LEFT (męski) 30 mm za front blatu MAIN")
    void k1_lyzwa() {
        Result result = calculate(mainWithCornerCabinet(), leftBeforeCornerZone(null));

        assertThat(result.main()).isEqualTo(new Run(0, 1200));
        assertThat(result.left()).isEqualTo(new Run(1172, 1830));
        assertThat(result.trims().countertopJoints()).singleElement()
                .satisfies(joint -> assertThat(joint.ownerWallIndex()).isEqualTo(MAIN));
    }

    @Test
    @DisplayName("K2: łyżwa, przechodzi blat LEFT — LEFT do ściany, MAIN od wcięcia za frontem blatu LEFT")
    void k2_passThroughLeft() {
        Result result = calculate(mainWithCornerCabinet(), leftBeforeCornerZone(
                CornerJointRequest.builder().passThrough(CornerPassThrough.THIS_WALL).build()));

        assertThat(result.left()).isEqualTo(new Run(1172, 2400));
        assertThat(result.main()).isEqualTo(new Run(570, 1200));
        assertThat(result.trims().countertopJoints()).singleElement()
                .satisfies(joint -> assertThat(joint.ownerWallIndex()).isEqualTo(LEFT));
    }

    @Test
    @DisplayName("K3: cięcie 45° — oba blaty dochodzą do ściany")
    void k3_miter45() {
        Result result = calculate(mainWithCornerCabinet(), leftBeforeCornerZone(joint(CornerJointType.MITER_45)));

        assertThat(result.main()).isEqualTo(new Run(0, 1200));
        assertThat(result.left()).isEqualTo(new Run(1172, 2400));
    }

    @Test
    @DisplayName("K4: szafka L na MAIN, LEFT bez szafek — blat LEFT nad ramieniem, 30 mm za front blatu MAIN")
    void k4_lCornerArmWithoutPartnerCabinets() {
        Result result = calculate(mainWithLCorner(), withJoint(wall(WallTypeEnum.LEFT, 2400), null));

        assertThat(result.main()).isEqualTo(new Run(0, 1500));
        assertThat(result.left()).isEqualTo(new Run(1500, 1830));
    }

    @Test
    @DisplayName("K4b: jak K4, cięcie 45° — blat LEFT nad całym ramieniem do ściany")
    void k4b_lCornerArmMiter45() {
        Result result = calculate(mainWithLCorner(),
                withJoint(wall(WallTypeEnum.LEFT, 2400), joint(CornerJointType.MITER_45)));

        assertThat(result.left()).isEqualTo(new Run(1500, 2400));
    }

    @Test
    @DisplayName("K5: szafka L na MAIN, szafki LEFT daleko — jeden przebieg LEFT od szafek do wcięcia w blacie MAIN")
    void k5_lCornerArmWithFarPartnerCabinets() {
        Result result = calculate(mainWithLCorner(),
                withJoint(wall(WallTypeEnum.LEFT, 2400, base("l1", 0, 600)), null));

        assertThat(result.left()).isEqualTo(new Run(0, 1830));
    }

    @Test
    @DisplayName("K1 z wcięciem z ustawień (20 mm): blat LEFT kończy się 20 mm za frontem blatu MAIN")
    void k1_recessFromSettings() {
        List<ProjectWallRequest> walls = List.of(mainWithCornerCabinet(), leftBeforeCornerZone(null));
        CornerGeometrySettings settings = new CornerGeometrySettings(18, 50, 50, 20);

        CornerRunTrims trims = resolver.resolve(walls, topologyResolver.resolve(walls, null), settings);

        assertThat(run(walls.get(LEFT), trims.trimsFor(LEFT))).isEqualTo(new Run(1172, 1820));
    }

    @Test
    @DisplayName("K6: listwa aluminiowa — styk na froncie blatu MAIN, bez wcięcia")
    void k6_aluminumStrip() {
        Result result = calculate(mainWithCornerCabinet(),
                leftBeforeCornerZone(joint(CornerJointType.ALUMINUM_STRIP)));

        assertThat(result.main()).isEqualTo(new Run(0, 1200));
        assertThat(result.left()).isEqualTo(new Run(1172, 1800));
    }

    @Test
    @DisplayName("K7: stary projekt bez cornerJoint, z podpowiedzią MITER_JOINT — domyślna łyżwa jak K1")
    void k7_legacyProject() {
        ProjectWallRequest left = wall(WallTypeEnum.LEFT, 2400, base("l1", 1172, 600));
        List<WallConnectionRequest> legacyHints = List.of(WallConnectionRequest.builder()
                .wallIndexA(MAIN)
                .wallIndexB(LEFT)
                .connectionType(WallConnectionType.L_CORNER_LEFT)
                .cornerJointType(CountertopJointType.MITER_JOINT)
                .build());

        Result result = calculate(mainWithCornerCabinet(), left, legacyHints);

        assertThat(result.main()).isEqualTo(new Run(0, 1200));
        assertThat(result.left()).isEqualTo(new Run(1172, 1830));
    }
}
