package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.layout.RunSpan;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Blat ściany z ograniczeniami przebiegu z narożników ({@link CountertopRunConstraints}). Ściana 2400 mm, szafki
 * 600 mm, nawisy boczne 0 mm — bez przycięcia przebieg pokrywa dokładnie szafki.
 */
@DisplayName("CountertopCalculationService — przycięcia w narożnikach")
class CountertopRunTrimTest {

    private static final int WALL_WIDTH_MM = 2400;
    private static final int PLINTH_HEIGHT_MM = 100;

    private final CountertopCalculationService service = new CountertopCalculationService();

    private static CountertopRequest request() {
        return CountertopRequest.builder()
                .enabled(true)
                .materialType(CountertopMaterialType.LAMINATE)
                .thicknessMm(38)
                .leftOverhangMm(0)
                .rightOverhangMm(0)
                .build();
    }

    private static ProjectCabinetRequest base(String id, int positionX) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(600)
                .depth(560)
                .positionX(positionX)
                .positionY(0)
                .shelfQuantity(1)
                .build();
    }

    private CountertopResponse calculate(List<ProjectCabinetRequest> cabinets, RunTrim trim) {
        return calculate(cabinets, request(), CountertopRunConstraints.of(trim));
    }

    private CountertopResponse calculate(
            List<ProjectCabinetRequest> cabinets,
            CountertopRequest config,
            CountertopRunConstraints constraints) {
        return service.calculateCountertop(cabinets, config, WALL_WIDTH_MM, PLINTH_HEIGHT_MM, constraints);
    }

    @Test
    @DisplayName("bez przycięcia — przebieg jak dotąd")
    void noTrim_keepsComputedRun() {
        CountertopResponse response = calculate(List.of(base("b1", 600), base("b2", 1200)), RunTrim.NONE);

        assertThat(response.getTotalLengthMm()).isEqualTo(1200);
        assertThat(response.getSegments().get(0).getPositionX()).isEqualTo(600);
    }

    @Test
    @DisplayName("ściana dostawiona: koniec przebiegu przedłużony do krawędzi blatu właściciela")
    void endTrim_extendsRunToOwnerCountertop() {
        // Szafki kończą się 628 mm przed narożnikiem END; blat właściciela ma 600 mm głębokości.
        CountertopResponse response = calculate(List.of(base("b1", 572), base("b2", 1172)), new RunTrim(null, 1800));

        assertThat(response.getTotalLengthMm()).isEqualTo(1800 - 572);
        assertThat(response.getSegments().get(0).getPositionX()).isEqualTo(572);
    }

    @Test
    @DisplayName("właściciel: początek przebiegu dochodzi do ściany w narożniku START")
    void startTrim_extendsRunToWall() {
        CountertopResponse response = calculate(List.of(base("b1", 50), base("b2", 650)), new RunTrim(0, null));

        assertThat(response.getTotalLengthMm()).isEqualTo(1250);
        assertThat(response.getSegments().get(0).getPositionX()).isZero();
    }

    @Test
    @DisplayName("przycięcie skraca przebieg, gdy szafka sąsiada stoi pod blatem właściciela")
    void endTrim_shortensRunUnderOwnerCountertop() {
        CountertopResponse response = calculate(List.of(base("b1", 1272)), new RunTrim(null, 1800));

        assertThat(response.getTotalLengthMm()).isEqualTo(528);
    }

    @Test
    @DisplayName("przycięcie poza ścianą jest ograniczane do ściany")
    void trimOutsideWall_isClamped() {
        CountertopResponse clamped = calculate(List.of(base("b1", 0)), new RunTrim(-100, 9999));

        assertThat(clamped.getTotalLengthMm()).isEqualTo(WALL_WIDTH_MM);
    }

    @Test
    @DisplayName("przebieg w całości pod blatem sąsiedniej ściany — ściana nie ma własnego blatu")
    void runCoveredByNeighbour_noCountertop() {
        CountertopResponse covered = calculate(List.of(base("b1", 1200)), new RunTrim(null, 1000));

        assertThat(covered.isEnabled()).isFalse();
        assertThat(covered.getSegments()).isNull();
    }

    @Test
    @DisplayName("wirtualne podparcie bez szafek daje blat nad ramieniem szafki L sąsiedniej ściany")
    void supportWithoutCabinets_createsCountertop() {
        CountertopResponse response = calculate(List.of(), request(),
                new CountertopRunConstraints(new RunTrim(null, 1800), List.of(new RunSpan(1500, 2400))));

        assertThat(response.isEnabled()).isTrue();
        assertThat(response.getSegments()).singleElement().satisfies(segment -> {
            assertThat(segment.getPositionX()).isEqualTo(1500);
            assertThat(segment.getLengthMm()).isEqualTo(300);
            assertThat(segment.getDepthMm()).isEqualTo(600);
        });
    }

    @Test
    @DisplayName("podparcie dalej od szafek wydłuża przebieg — luka między nimi jest pod jednym blatem")
    void supportBeyondCabinets_extendsSingleRun() {
        CountertopResponse response = calculate(List.of(base("b1", 0)), request(),
                new CountertopRunConstraints(new RunTrim(null, 1800), List.of(new RunSpan(1500, 2400))));

        assertThat(response.getSegments()).singleElement().satisfies(segment -> {
            assertThat(segment.getPositionX()).isZero();
            assertThat(segment.getLengthMm()).isEqualTo(1800);
        });
    }

    @Test
    @DisplayName("koniec przy złączu narożnym nie ma oklejania krawędzi bocznej, wolny koniec — zgodnie z konfiguracją")
    void jointEnd_hasNoSideEdge() {
        CountertopRequest edged = request();
        edged.setLeftEdgeType(CountertopEdgeType.ABS_EDGE);
        edged.setRightEdgeType(CountertopEdgeType.ABS_EDGE);

        CountertopResponse response = calculate(List.of(base("b1", 600), base("b2", 1200)), edged,
                CountertopRunConstraints.of(new RunTrim(null, 1800)));

        assertThat(response.getSegments()).singleElement().satisfies(segment -> {
            assertThat(segment.getLeftEdgeType()).isEqualTo(CountertopEdgeType.ABS_EDGE);
            assertThat(segment.getRightEdgeType()).isEqualTo(CountertopEdgeType.NONE);
        });
    }

    @Test
    @DisplayName("ręczna długość blatu ma pierwszeństwo przed przycięciem")
    void manualLength_winsOverTrim() {
        CountertopRequest manual = request();
        manual.setManualLengthMm(900);

        CountertopResponse response = calculate(
                List.of(base("b1", 0), base("b2", 600)), manual, CountertopRunConstraints.of(new RunTrim(null, 1800)));

        assertThat(response.getTotalLengthMm()).isEqualTo(900);
    }
}
