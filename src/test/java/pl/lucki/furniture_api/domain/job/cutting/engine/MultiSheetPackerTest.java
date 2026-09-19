package pl.lucki.furniture_api.domain.job.cutting.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Testy rozkładu formatek na wiele arkuszy.
 *
 * <p>Sprawdzamy własności, które muszą zachodzić przy <b>każdej</b> heurystyce z katalogu: żadna formatka nie ginie
 * i nie duplikuje się, pula arkuszy nigdy nie schodzi poniżej zera, a arkusz bez ani jednej formatki nie trafia do
 * wyniku. Konkretny podział formatek między arkusze zależy od heurystyki i może się zmienić przy strojeniu polityk,
 * więc go nie utrwalamy.</p>
 */
class MultiSheetPackerTest {

    private static final int KERF_MM = 4;

    private final MultiSheetPacker packer = new MultiSheetPacker();

    /** Katalog heurystyk jako źródło przypadków — każdy niezmiennik sprawdzamy dla wszystkich 12 wariantów. */
    private static List<PackingHeuristic> catalog() {
        return PackingHeuristic.CATALOG;
    }

    private static StockSheetSpec sheet(int count) {
        return new StockSheetSpec(2800, 2070, "U702", "Biały", 18, count, SheetOrigin.NEW_SHEET);
    }

    /** Zestaw celowo większy niż jeden arkusz — same duże płyty, żeby wymusić przejście na kolejne arkusze. */
    private static List<PanelSpec> panelsForSeveralSheets() {
        List<PanelSpec> panels = new ArrayList<>();
        for (int index = 0; index < 12; index++) {
            panels.add(new PanelSpec(1300, 900, true, "U702", "Bok " + index));
        }
        return panels;
    }

    @Nested
    class PanelConservation {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldAccountForEveryPanelExactlyOnce(PackingHeuristic heuristic) {
            // given
            List<PanelSpec> panels = panelsForSeveralSheets();

            // when
            MultiSheetPackingResult result = packer.pack(List.of(sheet(2)), panels, KERF_MM, heuristic);

            // then — formatka jest albo ułożona, albo zgłoszona jako nieułożona; nigdy jedno i drugie ani żadne
            assertThat(placedCount(result) + result.unplaced().size()).isEqualTo(panels.size());
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldPlaceEveryPanelWhenPoolIsLargeEnough(PackingHeuristic heuristic) {
            // given
            List<PanelSpec> panels = panelsForSeveralSheets();

            // when
            MultiSheetPackingResult result = packer.pack(List.of(sheet(20)), panels, KERF_MM, heuristic);

            // then
            assertThat(result.allPlaced()).isTrue();
            assertThat(placedCount(result)).isEqualTo(panels.size());
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldNeverReturnSheetWithoutPanels(PackingHeuristic heuristic) {
            // given — pula znacznie większa niż potrzeba, żeby dać packerowi okazję do zużycia zbędnego arkusza
            MultiSheetPackingResult result = packer.pack(List.of(sheet(20)), panelsForSeveralSheets(), KERF_MM,
                    heuristic);

            // then — arkusz bez formatki oznaczałby zamówienie materiału, którego nikt nie tnie
            assertThat(result.layouts()).allSatisfy(layout -> assertThat(layout.isEmpty()).isFalse());
        }
    }

    @Nested
    class SheetUsage {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldUseMoreThanOneSheetWhenPanelsExceedSingleSheet(PackingHeuristic heuristic) {
            // given — 12 płyt 1300x900 to ponad 14 m², a arkusz ma niecałe 5,8 m²
            MultiSheetPackingResult result = packer.pack(List.of(sheet(20)), panelsForSeveralSheets(), KERF_MM,
                    heuristic);

            // then
            assertThat(result.sheetCount()).isGreaterThan(1);
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldNeverUseMoreSheetsThanPoolOffers(PackingHeuristic heuristic) {
            // given
            int availableSheets = 2;

            // when
            MultiSheetPackingResult result = packer.pack(List.of(sheet(availableSheets)), panelsForSeveralSheets(),
                    KERF_MM, heuristic);

            // then
            assertThat(result.sheetCount()).isLessThanOrEqualTo(availableSheets);
        }

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldSumMetricsFromEverySheet(PackingHeuristic heuristic) {
            // given
            MultiSheetPackingResult result = packer.pack(List.of(sheet(20)), panelsForSeveralSheets(), KERF_MM,
                    heuristic);

            // then
            assertThat(result.totalUsedArea())
                    .isEqualTo(result.layouts().stream().mapToLong(SheetLayout::usedArea).sum());
            assertThat(result.totalWasteArea()).isEqualTo(result.totalSheetArea() - result.totalUsedArea());
            assertThat(result.utilization()).isBetween(0.0, 1.0);
        }
    }

    @Nested
    class ExhaustedPool {

        @ParameterizedTest
        @MethodSource("pl.lucki.furniture_api.domain.job.cutting.engine.MultiSheetPackerTest#catalog")
        void shouldReportPanelsLeftWhenPoolRunsOut(PackingHeuristic heuristic) {
            // given — jeden arkusz na zestaw wymagający kilku
            MultiSheetPackingResult result = packer.pack(List.of(sheet(1)), panelsForSeveralSheets(), KERF_MM,
                    heuristic);

            // then
            assertThat(result.sheetCount()).isEqualTo(1);
            assertThat(result.allPlaced()).isFalse();
            assertThat(result.unplaced()).isNotEmpty();
        }

        @Test
        void shouldReturnEverythingUnplacedWhenPoolIsEmpty() {
            // given
            List<PanelSpec> panels = panelsForSeveralSheets();

            // when
            MultiSheetPackingResult result = packer.pack(List.of(), panels, KERF_MM, PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.layouts()).isEmpty();
            assertThat(result.unplaced()).containsExactlyElementsOf(panels);
            assertThat(result.utilization()).isZero();
        }

        @Test
        void shouldStopTryingSheetTypeThatFitsNothing() {
            // given — formatka większa od każdego arkusza w puli; pula celowo liczna, żeby pętla musiała ją porzucić
            StockSheetSpec tinySheet = new StockSheetSpec(600, 400, "U702", "Biały", 18, 100, SheetOrigin.NEW_SHEET);
            PanelSpec tooBig = new PanelSpec(1300, 900, true, "U702", "Bok");

            // when
            MultiSheetPackingResult result = packer.pack(List.of(tinySheet), List.of(tooBig), KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.layouts()).isEmpty();
            assertThat(result.unplaced()).containsExactly(tooBig);
        }

        @Test
        void shouldPlaceFittingPanelsAndReportOversizedOne() {
            // given — formatka nie mieści się na żadnym arkuszu, ale reszta zestawu owszem
            PanelSpec oversized = new PanelSpec(3000, 1000, false, "U702", "Blat");
            List<PanelSpec> panels = List.of(
                    new PanelSpec(800, 600, true, "U702", "Bok"),
                    oversized,
                    new PanelSpec(600, 400, true, "U702", "Półka"));

            // when
            MultiSheetPackingResult result = packer.pack(List.of(sheet(5)), panels, KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.unplaced()).containsExactly(oversized);
            assertThat(placedCount(result)).isEqualTo(2);
        }
    }

    @Nested
    class HeterogeneousPool {

        @Test
        void shouldTakeSheetsInPoolOrder() {
            // given — kolejność puli to decyzja dostawcy: najpierw zrzynka, potem pełny format
            StockSheetSpec offcut = new StockSheetSpec(1000, 800, "U702", "Biały", 18, 1, SheetOrigin.OFFCUT);
            List<PanelSpec> panels = List.of(
                    new PanelSpec(900, 700, true, "U702", "Front"),
                    new PanelSpec(2000, 1800, true, "U702", "Bok"));

            // when
            MultiSheetPackingResult result = packer.pack(List.of(offcut, sheet(1)), panels, KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then
            assertThat(result.allPlaced()).isTrue();
            assertThat(result.layouts()).hasSize(2);
            assertThat(result.layouts().get(0).stockSpec().origin()).isEqualTo(SheetOrigin.OFFCUT);
            assertThat(result.layouts().get(1).stockSpec().origin()).isEqualTo(SheetOrigin.NEW_SHEET);
        }

        @Test
        void shouldMoveToNextTypeWhenCurrentOneIsUsedUp() {
            // given — dwie zrzynki, każda na jedną formatkę, plus pełny arkusz na resztę
            StockSheetSpec offcut = new StockSheetSpec(1000, 800, "U702", "Biały", 18, 2, SheetOrigin.OFFCUT);
            List<PanelSpec> panels = List.of(
                    new PanelSpec(950, 750, true, "U702", "Front 1"),
                    new PanelSpec(950, 750, true, "U702", "Front 2"),
                    new PanelSpec(950, 750, true, "U702", "Front 3"));

            // when
            MultiSheetPackingResult result = packer.pack(List.of(offcut, sheet(1)), panels, KERF_MM,
                    PackingHeuristic.CATALOG.get(0));

            // then — zrzynki zużyte co do sztuki, dopiero potem pełny arkusz
            assertThat(result.allPlaced()).isTrue();
            assertThat(result.layouts()).hasSize(3);
            assertThat(result.layouts()).extracting(layout -> layout.stockSpec().origin())
                    .containsExactly(SheetOrigin.OFFCUT, SheetOrigin.OFFCUT, SheetOrigin.NEW_SHEET);
        }
    }

    private static int placedCount(MultiSheetPackingResult result) {
        return result.layouts().stream().mapToInt(layout -> layout.placements().size()).sum();
    }
}
