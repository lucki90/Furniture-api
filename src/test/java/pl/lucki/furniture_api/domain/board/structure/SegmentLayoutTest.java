package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.structure.SegmentLayout.BackPanelSpan;
import pl.lucki.furniture_api.domain.board.structure.SegmentLayout.SegmentSlot;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Geometria segmentów słupka — przypadki T1–T5 planu {@code _docs/plan-slupek.md} (te same liczby w specu frontu
 * {@code tall-segment-layout.spec.ts}). Płyta korpusu 18 mm.
 */
@DisplayName("SegmentLayout — światło segmentów i plecy słupka")
class SegmentLayoutTest {

    private static final int T = 18;

    @Test
    @DisplayName("T1: drzwi 1400 + szuflady 600 — światła 1364 i 582, jedne plecy na całą wysokość")
    void t1DoorAndDrawers() {
        SegmentLayout layout = SegmentLayout.of(TallScenario.t1DoorAndDrawers().segments(), T);

        assertThat(layout.slots())
                .extracting(SegmentSlot::startMm, SegmentSlot::heightMm, SegmentSlot::openingTopMm,
                        SegmentSlot::openingHeightMm)
                .containsExactly(tuple(0, 1400, 18, 1364), tuple(1400, 600, 1400, 582));
        assertThat(layout.backPanelSpans())
                .extracting(BackPanelSpan::topMm, BackPanelSpan::bottomMm)
                .containsExactly(tuple(0, 2000));
    }

    @Test
    @DisplayName("T2: piekarnik 618 — światło 600; plecy nad i pod piekarnikiem, za wnęką brak pleców")
    void t2Oven() {
        SegmentLayout layout = SegmentLayout.of(TallScenario.t2Oven().segments(), T);

        assertThat(layout.slots()).extracting(SegmentSlot::openingHeightMm).containsExactly(764, 600, 664);
        assertThat(layout.slots()).extracting(SegmentSlot::backless).containsExactly(false, true, false);
        // Plecy przybite do przegród nad i pod wnęką: 0–800 i 1400–2100; wnęka 800–1400 bez pleców.
        assertThat(layout.backPanelSpans())
                .extracting(BackPanelSpan::firstIndex, BackPanelSpan::lastIndex, BackPanelSpan::topMm,
                        BackPanelSpan::bottomMm, BackPanelSpan::heightMm)
                .containsExactly(tuple(0, 0, 0, 800, 800), tuple(2, 2, 1400, 2100, 700));
    }

    @Test
    @DisplayName("T3: segment piekarnika 600 w środku słupka ma światło 582 mm")
    void t3OvenSegmentTooLow() {
        SegmentLayout layout = SegmentLayout.of(TallScenario.t3OvenSegmentTooLow().segments(), T);

        assertThat(layout.slots().get(1).openingHeightMm()).isEqualTo(582);
    }

    @Test
    @DisplayName("T5: mikrofala nad piekarnikiem — wspólna przerwa w plecach za oboma wnękami")
    void t5MicrowaveAndOven() {
        SegmentLayout layout = SegmentLayout.of(TallScenario.t5MicrowaveAndOven().segments(), T);

        assertThat(layout.slots()).extracting(SegmentSlot::openingHeightMm).containsExactly(564, 455, 600, 491);
        assertThat(layout.backPanelSpans())
                .extracting(BackPanelSpan::topMm, BackPanelSpan::bottomMm)
                .containsExactly(tuple(0, 600), tuple(1673, 2200));
    }

    @Test
    @DisplayName("T6: zmywarka 878 — światło 860; plecy nad i pod zmywarką (przyłącza z tyłu)")
    void t6Dishwasher() {
        SegmentLayout layout = SegmentLayout.of(TallScenario.t6Dishwasher().segments(), T);

        assertThat(layout.slots()).extracting(SegmentSlot::openingHeightMm).containsExactly(564, 860, 704);
        assertThat(layout.backPanelSpans())
                .extracting(BackPanelSpan::topMm, BackPanelSpan::bottomMm)
                .containsExactly(tuple(0, 600), tuple(1460, 2200));
    }

    @ParameterizedTest(name = "segmenty {0} → suma świateł = H − (n + 1)·T")
    @CsvSource({"2000", "1400;600", "800;618;682", "600;473;618;509", "300;300;300;300;300;300"})
    void openingsSumToClearHeight(String heights) {
        List<Integer> segmentHeights = java.util.Arrays.stream(heights.split(";")).map(Integer::valueOf).toList();
        TallScenario scenario = TallScenario.tall(600, segmentHeights.stream().mapToInt(Integer::intValue).sum(), 560);
        segmentHeights.forEach(height -> scenario.openShelf(height, 0));

        SegmentLayout layout = SegmentLayout.of(scenario.segments(), T);

        int cabinetHeight = segmentHeights.stream().mapToInt(Integer::intValue).sum();
        assertThat(layout.slots().stream().mapToInt(SegmentSlot::openingHeightMm).sum())
                .isEqualTo(cabinetHeight - (segmentHeights.size() + 1) * T);
    }

    @Test
    @DisplayName("same wnęki AGD — brak pleców; brak segmentów — pusty układ")
    void appliancesOnlyAndEmpty() {
        List<SegmentRequest> ovenOnly = TallScenario.tall(600, 1800, 560)
                .oven(1800, pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum.STANDARD)
                .segments();

        assertThat(SegmentLayout.of(ovenOnly, T).backPanelSpans()).isEmpty();
        assertThat(SegmentLayout.of(List.of(), T).slots()).isEmpty();
        assertThat(SegmentLayout.of(null, T).slots()).isEmpty();
    }

    @Test
    @DisplayName("światło pojedynczego segmentu: pierwszy odejmuje wieniec górny i swoją dolną płytę, kolejne — dolną")
    void openingHeightOfSingleSegment() {
        assertThat(SegmentLayout.openingHeightMm(1400, 0, T)).isEqualTo(1364);
        assertThat(SegmentLayout.openingHeightMm(618, 1, T)).isEqualTo(600);
    }
}
