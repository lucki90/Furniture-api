package pl.lucki.furniture_api.kitchen.domain.plinth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Cokół ściany z końcami przebiegu wymuszonymi przez narożniki ({@link RunTrim}). Przycięcie zmienia geometrię
 * skrajnych odcinków, ale nie przynależność szafek (klipsy, szafka początkowa i końcowa).
 */
@DisplayName("PlinthCalculationService — przycięcia w narożnikach")
class PlinthRunTrimTest {

    private final PlinthCalculationService service = new PlinthCalculationService();

    private static PlinthRequest request() {
        return PlinthRequest.builder()
                .enabled(true)
                .heightMm(100)
                .feetType(FeetType.FEET_100)
                .materialType(PlinthMaterialType.PVC)
                .setbackMm(40)
                .build();
    }

    private static List<ProjectCabinetRequest> cabinets(int startX, int count, int widthMm) {
        List<ProjectCabinetRequest> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            result.add(ProjectCabinetRequest.builder()
                    .cabinetId("cab-" + (i + 1))
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720)
                    .width(widthMm)
                    .depth(560)
                    .positionX(startX + i * widthMm)
                    .positionY(0)
                    .shelfQuantity(1)
                    .build());
        }
        return result;
    }

    @Test
    @DisplayName("właściciel narożnika: cokół zaczyna się na płaszczyźnie cokołu ściany dostawionej")
    void startTrim_shortensOwnerPlinth() {
        PlinthResponse response = service.calculatePlinth(cabinets(0, 2, 600), request(), new RunTrim(538, null));

        PlinthSegmentResponse segment = response.getSegments().get(0);
        assertThat(response.getTotalLengthMm()).isEqualTo(1200 - 538);
        assertThat(segment.getPositionX()).isEqualTo(538);
        assertThat(segment.getStartCabinetId()).isEqualTo("cab-1");
        assertThat(segment.getMountingClipCount()).isEqualTo(2 * PlinthConstants.CLIPS_PER_CABINET);
    }

    @Test
    @DisplayName("ściana dostawiona: cokół dochodzi do płaszczyzny cokołu właściciela")
    void endTrim_extendsPartnerPlinth() {
        // Szafki kończą się na 1772 (628 mm przed narożnikiem END ściany 2400).
        PlinthResponse response = service.calculatePlinth(cabinets(572, 2, 600), request(), new RunTrim(null, 1862));

        PlinthSegmentResponse segment = response.getSegments().get(0);
        assertThat(response.getTotalLengthMm()).isEqualTo(1862 - 572);
        assertThat(segment.getEndCabinetId()).isEqualTo("cab-2");
        assertThat(segment.getMountingClipCount()).isEqualTo(2 * PlinthConstants.CLIPS_PER_CABINET);
    }

    @Test
    @DisplayName("długi cokół: podział liczony od przyciętego początku, szafki skrajne zostają w odcinkach")
    void startTrim_longRun_splitsFromTrimmedStart() {
        // 6 × 600 = 3600 mm; po przycięciu 538 zostaje 3062 mm > 2800 mm.
        PlinthResponse response = service.calculatePlinth(cabinets(0, 6, 600), request(), new RunTrim(538, null));

        List<PlinthSegmentResponse> segments = response.getSegments();
        assertThat(response.getTotalLengthMm()).isEqualTo(3600 - 538);
        assertThat(segments).hasSize(2);
        assertThat(segments.get(0).getPositionX()).isEqualTo(538);
        assertThat(segments.get(0).getStartCabinetId()).isEqualTo("cab-1");
        assertThat(segments.get(0).getLengthMm() + segments.get(1).getLengthMm()).isEqualTo(3600 - 538);
        assertThat(segments.get(1).getEndCabinetId()).isEqualTo("cab-6");
    }

    @Test
    @DisplayName("bez przycięcia — cokół jak dotąd")
    void noTrim_keepsComputedRun() {
        PlinthResponse trimmed = service.calculatePlinth(cabinets(0, 2, 600), request(), RunTrim.NONE);
        PlinthResponse legacy = service.calculatePlinth(cabinets(0, 2, 600), request());

        assertThat(trimmed).usingRecursiveComparison().isEqualTo(legacy);
    }
}
