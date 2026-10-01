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
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Blat ściany z końcami przebiegu wymuszonymi przez narożniki ({@link RunTrim}). Ściana 2400 mm, szafki 600 mm,
 * nawisy boczne 0 mm — bez przycięcia przebieg pokrywa dokładnie szafki.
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
        return service.calculateCountertop(cabinets, request(), WALL_WIDTH_MM, PLINTH_HEIGHT_MM, trim);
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
    @DisplayName("przycięcie poza ścianą jest ograniczane do ściany, a odwracające przebieg — pomijane")
    void invalidTrim_isClampedOrIgnored() {
        CountertopResponse clamped = calculate(List.of(base("b1", 0)), new RunTrim(-100, 9999));
        CountertopResponse inverted = calculate(List.of(base("b1", 1200)), new RunTrim(null, 1000));

        assertThat(clamped.getTotalLengthMm()).isEqualTo(WALL_WIDTH_MM);
        assertThat(inverted.getTotalLengthMm()).isEqualTo(600);
    }

    @Test
    @DisplayName("ręczna długość blatu ma pierwszeństwo przed przycięciem")
    void manualLength_winsOverTrim() {
        CountertopRequest manual = request();
        manual.setManualLengthMm(900);

        CountertopResponse response = service.calculateCountertop(
                List.of(base("b1", 0), base("b2", 600)), manual, WALL_WIDTH_MM, PLINTH_HEIGHT_MM, new RunTrim(null, 1800));

        assertThat(response.getTotalLengthMm()).isEqualTo(900);
    }
}
