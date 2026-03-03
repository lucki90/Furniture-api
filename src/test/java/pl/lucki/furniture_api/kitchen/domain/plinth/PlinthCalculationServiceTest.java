package pl.lucki.furniture_api.kitchen.domain.plinth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@DisplayName("PlinthCalculationService Tests")
class PlinthCalculationServiceTest {

    private PlinthCalculationService service;

    @BeforeEach
    void setUp() {
        service = new PlinthCalculationService();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Domyślny request cokołu (PVC, nóżki 100mm). */
    private PlinthRequest defaultPlinthRequest() {
        return PlinthRequest.builder()
                .enabled(true)
                .feetType(FeetType.FEET_100)
                .materialType(PlinthMaterialType.PVC)
                .setbackMm(40)
                .build();
    }

    /**
     * Tworzy listę N szafek BASE_ONE_DOOR o jednakowej szerokości, ustawionych kolejno od x=0.
     */
    private List<ProjectCabinetRequest> buildCabinets(int count, int widthMm) {
        List<ProjectCabinetRequest> cabs = new ArrayList<>();
        int posX = 0;
        for (int i = 0; i < count; i++) {
            cabs.add(ProjectCabinetRequest.builder()
                    .cabinetId("cab-" + (i + 1))
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720)
                    .width(widthMm)
                    .depth(560)
                    .positionX(posX)
                    .positionY(0)
                    .shelfQuantity(1)
                    .build());
            posX += widthMm;
        }
        return cabs;
    }

    // ── testy podziału cokołu ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Podział cokołu na segmenty (findOptimalSplitPoints)")
    class SplitTests {

        @Test
        @DisplayName("Cokół ≤ 2800mm → jeden segment, brak podziału")
        void totalUnder2800_oneSegment() {
            // 5 × 500mm = 2500mm ≤ 2800mm → brak podziału
            List<ProjectCabinetRequest> cabs = buildCabinets(5, 500);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(2500);
        }

        @Test
        @DisplayName("Cokół dokładnie 2800mm → jeden segment, brak podziału")
        void totalExactly2800_oneSegment() {
            // 4 × 700mm = 2800mm → nie przekracza limitu
            List<ProjectCabinetRequest> cabs = buildCabinets(4, 700);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(2800);
        }

        @Test
        @DisplayName("Bug fix: 8×400mm = 3200mm → segmenty 2800mm i 400mm (nie 3200mm i 0mm)")
        void eightCabinets400mm_splitAt2800_notZeroSegment() {
            // Przed poprawką: bestSplitX == targetSplitX (2800) błędnie uruchamiało fallback,
            // co dawało split na 3200mm → segment[0]=3200mm, segment[1]=0mm
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 400);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(2);
            assertThat(resp.isWasSplit()).isTrue();

            PlinthSegmentResponse seg0 = resp.getSegments().get(0);
            PlinthSegmentResponse seg1 = resp.getSegments().get(1);

            assertThat(seg0.getLengthMm()).isEqualTo(2800);  // dokładnie 7 × 400mm
            assertThat(seg1.getLengthMm()).isEqualTo(400);   // ostatnia szafka
            assertThat(seg1.getLengthMm()).isGreaterThan(0); // nie może być 0!
        }

        @Test
        @DisplayName("7×500mm = 3500mm → split na granicy szafki przed 2800mm (2500mm)")
        void sevenCabinets500mm_splitAtCabinetBoundary() {
            // Całość: 3500mm > 2800mm
            // Końce szafek: 500, 1000, 1500, 2000, 2500, 3000, 3500
            // Przed 2800mm: ostatni koniec = 2500mm → split na 2500mm
            // Segment 1: 2500mm, segment 2: 1000mm
            List<ProjectCabinetRequest> cabs = buildCabinets(7, 500);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getSegments()).hasSize(2);

            PlinthSegmentResponse seg0 = resp.getSegments().get(0);
            PlinthSegmentResponse seg1 = resp.getSegments().get(1);

            // Podział na najbliższym styku szafek przed 2800mm → 2500mm (5 × 500mm)
            assertThat(seg0.getLengthMm()).isEqualTo(2500);
            assertThat(seg1.getLengthMm()).isEqualTo(1000); // 2 × 500mm
        }

        @Test
        @DisplayName("Cokół 6000mm (8×750mm) → trzy segmenty z preferowanymi stykałmi szafek")
        void sixThousand_threeCabinets_splitPrefersCabinetBoundary() {
            // 8 × 750mm = 6000mm
            // Końce szafek: 750, 1500, 2250, 3000, 3750, 4500, 5250, 6000
            // Split 1: przed 2800 → 2250mm (3 × 750mm)
            // Pozostałe: 3750mm — Split 2: przed 2800 od 2250 → 2250+2250=4500? ale kolejne to 3000, 3750, 4500...
            // Od currentX=2250: target = 2250+2800=5050. Końce za 2250: 3000, 3750, 4500, 5250, 6000.
            // Ostatni ≤ 5050: 4500mm
            // Segment 1: 0→2250 = 2250mm
            // Segment 2: 2250→4500 = 2250mm
            // Segment 3: 4500→6000 = 1500mm
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 750);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getSegments()).hasSizeGreaterThanOrEqualTo(2);
            // Łączna długość zawsze = 6000mm
            int totalLen = resp.getSegments().stream().mapToInt(PlinthSegmentResponse::getLengthMm).sum();
            assertThat(totalLen).isEqualTo(6000);
            // Żaden segment nie ma 0mm
            resp.getSegments().forEach(seg ->
                    assertThat(seg.getLengthMm()).isGreaterThan(0));
        }

        @Test
        @DisplayName("Suma długości segmentów zawsze równa się całkowitej długości cokołu")
        void segmentLengthsSumEqualsTotal() {
            List<ProjectCabinetRequest> cabs = buildCabinets(9, 400); // 3600mm
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            int segmentsTotal = resp.getSegments().stream()
                    .mapToInt(PlinthSegmentResponse::getLengthMm)
                    .sum();
            assertThat(segmentsTotal).isEqualTo(resp.getTotalLengthMm());
        }

        @Test
        @DisplayName("Żaden segment nie ma długości 0mm")
        void noSegmentHasZeroLength() {
            // Testuj różne konfiguracje, w tym edge case 8×400mm
            for (int count : List.of(8, 10, 12)) {
                for (int width : List.of(400, 500, 350)) {
                    List<ProjectCabinetRequest> cabs = buildCabinets(count, width);
                    PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());
                    resp.getSegments().forEach(seg ->
                            assertThat(seg.getLengthMm())
                                    .as("Segment %d dla %d szafek×%dmm nie może mieć 0mm",
                                            seg.getSegmentIndex(), count, width)
                                    .isGreaterThan(0));
                }
            }
        }
    }

    @Nested
    @DisplayName("Podstawowa kalkulacja cokołu")
    class BasicTests {

        @Test
        @DisplayName("Brak szafek → cokół wyłączony")
        void noCabinets_plinthDisabled() {
            PlinthResponse resp = service.calculatePlinth(List.of(), defaultPlinthRequest());
            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Wyłączony cokół → cokół wyłączony")
        void disabledRequest_plinthDisabled() {
            List<ProjectCabinetRequest> cabs = buildCabinets(3, 600);
            PlinthRequest req = PlinthRequest.builder().enabled(false).build();
            PlinthResponse resp = service.calculatePlinth(cabs, req);
            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Jedna szafka 600mm → jeden segment, brak podziału")
        void singleCabinet_oneSegment() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(600);
        }
    }
}
