package pl.lucki.furniture_api.domain.job.cutting.engine;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;
import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.CutSegment;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Testy funkcji celu rozkroju.
 *
 * <p>Warianty budujemy <b>syntetycznie</b>, ustawiając metryki wprost: pole arkusza bierze się z {@link StockSheetSpec},
 * pole zużyte z jedynej formatki, a długość i liczba cięć z listy odcinków. Dzięki temu każdy przypadek izoluje jedno
 * kryterium, zamiast liczyć na to, że packer wyprodukuje akurat potrzebną kombinację metryk.</p>
 *
 * <p>Korzeń drzewa cięć w tych atrapach <b>nie odpowiada</b> ułożonym formatkom — scorer nigdy po nim nie chodzi,
 * bo porównuje wyłącznie metryki. Nie należy więc traktować tych rozkrojów jako realnych układów.</p>
 */
class LayoutScorerTest {

    private static final int KERF_MM = 4;

    @Nested
    class Completeness {

        @Test
        void shouldPreferCompleteLayoutOverBetterLookingIncompleteOne() {
            // given — niekompletny wariant wygrywa każdą metryką: mniej arkuszy, mniej odpadu, krótsze cięcie
            MultiSheetPackingResult incomplete = incomplete(layout(1000, 1000, 900, 900, 100));
            MultiSheetPackingResult complete = complete(layout(1000, 1000, 100, 100, 5000),
                    layout(1000, 1000, 100, 100, 5000));

            // then — rozkroju, którego nie da się wykonać w całości, nie kupujemy za żadną oszczędność
            for (OptimizationPriority priority : OptimizationPriority.values()) {
                LayoutScorer scorer = new LayoutScorer(priority);
                assertThat(scorer.compare(complete, incomplete)).isNegative();
                assertThat(scorer.isBetter(incomplete, complete)).isFalse();
            }
        }

        @Test
        void shouldStillApplyPriorityAmongIncompleteLayouts() {
            // given — oba niekompletne, więc rozstrzyga priorytet
            MultiSheetPackingResult cheaper = incomplete(layout(1000, 1000, 900, 900, 100));
            MultiSheetPackingResult costlier = incomplete(layout(1000, 1000, 100, 100, 100));

            // when
            LayoutScorer scorer = new LayoutScorer(OptimizationPriority.LEAST_WASTE);

            // then
            assertThat(scorer.compare(cheaper, costlier)).isNegative();
            assertThat(scorer.isBetter(cheaper, costlier)).isTrue();
        }
    }

    @Nested
    class LeastWaste {

        private final LayoutScorer scorer = new LayoutScorer(OptimizationPriority.LEAST_WASTE);

        @Test
        void shouldPreferFewerSheetsEvenWithMoreWaste() {
            // given — jeden arkusz prawie pusty kontra dwa wykorzystane niemal w całości
            MultiSheetPackingResult single = complete(layout(1000, 1000, 100, 100, 100));
            MultiSheetPackingResult double_ = complete(layout(1000, 1000, 990, 990, 100),
                    layout(1000, 1000, 990, 990, 100));

            // then — dodatkowy arkusz to zakup materiału, którego nie zrekompensuje lepszy uzysk
            assertThat(scorer.compare(single, double_)).isNegative();
        }

        @Test
        void shouldBreakSheetCountTieByWaste() {
            // given — tyle samo arkuszy, różny uzysk
            MultiSheetPackingResult tighter = complete(layout(1000, 1000, 900, 900, 500));
            MultiSheetPackingResult looser = complete(layout(1000, 1000, 800, 800, 100));

            // then
            assertThat(scorer.compare(tighter, looser)).isNegative();
        }

        @Test
        void shouldBreakWasteTieByCutLength() {
            // given — identyczne arkusze i formatki, różnią się tylko długością cięcia
            MultiSheetPackingResult shorter = complete(layout(1000, 1000, 900, 900, 100, 200));
            MultiSheetPackingResult longer = complete(layout(1000, 1000, 900, 900, 400, 500));

            // then
            assertThat(scorer.compare(shorter, longer)).isNegative();
        }
    }

    @Nested
    class FewestCuts {

        private final LayoutScorer scorer = new LayoutScorer(OptimizationPriority.FEWEST_CUTS);

        @Test
        void shouldPreferFewerSheetsBeforeCountingCuts() {
            // given
            MultiSheetPackingResult single = complete(layout(1000, 1000, 500, 500, 100, 200, 300, 400));
            MultiSheetPackingResult double_ = complete(layout(1000, 1000, 500, 500, 100),
                    layout(1000, 1000, 500, 500, 100));

            // then — liczba arkuszy jest pierwsza także tutaj; cięcia rozstrzygają dopiero przy remisie
            assertThat(scorer.compare(single, double_)).isNegative();
        }

        @Test
        void shouldPreferFewerCutsEvenWithMoreWaste() {
            // given — mniej cięć, ale gorszy uzysk
            MultiSheetPackingResult fewerCuts = complete(layout(1000, 1000, 500, 500, 1000));
            MultiSheetPackingResult betterFit = complete(layout(1000, 1000, 990, 990, 100, 100, 100));

            // then — przy tym priorytecie wąskim gardłem jest czas przy pile, nie cena płyty
            assertThat(scorer.compare(fewerCuts, betterFit)).isNegative();
        }

        @Test
        void shouldBreakCutCountTieByCutLength() {
            // given — po dwa cięcia w każdym wariancie
            MultiSheetPackingResult shorter = complete(layout(1000, 1000, 500, 500, 100, 100));
            MultiSheetPackingResult longer = complete(layout(1000, 1000, 500, 500, 900, 900));

            // then
            assertThat(scorer.compare(shorter, longer)).isNegative();
        }
    }

    @Nested
    class SmallerSheets {

        private final LayoutScorer scorer = new LayoutScorer(OptimizationPriority.SMALLER_SHEETS);

        @Test
        void shouldPreferSmallerTotalSheetAreaEvenWithMoreSheets() {
            // given — dwie zrzynki kontra jeden pełny format
            MultiSheetPackingResult twoOffcuts = complete(layout(600, 400, 300, 200, 100),
                    layout(600, 400, 300, 200, 100));
            MultiSheetPackingResult oneFullSheet = complete(layout(2800, 2070, 300, 200, 100));

            // then — tu liczy się, ile materiału schodzi z magazynu, a nie ile sztuk
            assertThat(scorer.compare(twoOffcuts, oneFullSheet)).isNegative();
        }

        @Test
        void shouldBreakSheetAreaTieByWaste() {
            // given — to samo pole arkuszy, różny uzysk
            MultiSheetPackingResult tighter = complete(layout(1000, 1000, 900, 900, 100));
            MultiSheetPackingResult looser = complete(layout(1000, 1000, 500, 500, 100));

            // then
            assertThat(scorer.compare(tighter, looser)).isNegative();
        }
    }

    @Nested
    class TiesAndDefaults {

        @Test
        void shouldReportTieForIdenticalMetrics() {
            // given
            MultiSheetPackingResult first = complete(layout(1000, 1000, 900, 900, 100));
            MultiSheetPackingResult second = complete(layout(1000, 1000, 900, 900, 100));

            // when
            LayoutScorer scorer = new LayoutScorer(OptimizationPriority.LEAST_WASTE);

            // then — remis nie zmienia zwycięzcy, dlatego wybór po katalogu heurystyk jest deterministyczny
            assertThat(scorer.compare(first, second)).isZero();
            assertThat(scorer.isBetter(second, first)).isFalse();
        }

        @Test
        void shouldTreatAnyCandidateAsBetterThanNoWinnerYet() {
            // given
            MultiSheetPackingResult candidate = incomplete(layout(1000, 1000, 100, 100, 9000));

            // then
            assertThat(new LayoutScorer(OptimizationPriority.LEAST_WASTE).isBetter(candidate, null)).isTrue();
        }

        @Test
        void shouldFallBackToDefaultPriorityWhenNoneGiven() {
            // given
            LayoutScorer scorer = new LayoutScorer(null);
            MultiSheetPackingResult single = complete(layout(1000, 1000, 100, 100, 100));
            MultiSheetPackingResult double_ = complete(layout(1000, 1000, 990, 990, 100),
                    layout(1000, 1000, 990, 990, 100));

            // then — domyślny LEAST_WASTE stawia liczbę arkuszy przed uzyskiem
            assertThat(scorer.priority()).isEqualTo(OptimizationPriority.defaultPriority());
            assertThat(scorer.compare(single, double_)).isNegative();
        }

        @Test
        void shouldExposeComparatorUsableForPickingBestVariant() {
            // given
            MultiSheetPackingResult worst = incomplete(layout(1000, 1000, 900, 900, 100));
            MultiSheetPackingResult middle = complete(layout(1000, 1000, 500, 500, 100));
            MultiSheetPackingResult best = complete(layout(1000, 1000, 900, 900, 100));

            // when
            Comparator<MultiSheetPackingResult> comparator =
                    new LayoutScorer(OptimizationPriority.LEAST_WASTE).comparator();

            // then
            assertThat(List.of(worst, middle, best).stream().min(comparator)).contains(best);
        }
    }

    /** Rozkrój kompletny — wszystkie formatki znalazły materiał. */
    private static MultiSheetPackingResult complete(SheetLayout... layouts) {
        return new MultiSheetPackingResult(List.of(layouts), List.of());
    }

    /** Rozkrój z jedną formatką bez materiału — reprezentant całej klasy wariantów niewykonalnych. */
    private static MultiSheetPackingResult incomplete(SheetLayout... layouts) {
        return new MultiSheetPackingResult(List.of(layouts),
                List.of(new PanelSpec(500, 400, true, "U702", "Bez materiału")));
    }

    /**
     * Buduje rozkrój arkusza o zadanych metrykach: pole arkusza z jego wymiarów, pole zużyte z jednej formatki,
     * a długość i liczba cięć z przekazanych odcinków.
     */
    private static SheetLayout layout(int sheetWidth, int sheetHeight, int panelWidth, int panelHeight,
                                      int... cutLengths) {
        StockSheetSpec stockSpec =
                new StockSheetSpec(sheetWidth, sheetHeight, "U702", "Biały", 18, 1, SheetOrigin.NEW_SHEET);
        PanelPlacement placement =
                new PanelPlacement(new PanelSpec(panelWidth, panelHeight, true, "U702", "Formatka"), 0, 0, false);
        List<CutSegment> cuts = new ArrayList<>();
        for (int index = 0; index < cutLengths.length; index++) {
            cuts.add(new CutSegment(CutAxis.SPLIT_X, index, 0, cutLengths[index], 0));
        }
        return new SheetLayout(stockSpec, CutNode.root(sheetWidth, sheetHeight), List.of(placement), cuts, KERF_MM);
    }
}
