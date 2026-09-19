package pl.lucki.furniture_api.domain.job.cutting.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Testy wyboru najlepszego rozkroju spośród wariantów z katalogu heurystyk.
 *
 * <p>Sprawdzamy trzy rzeczy, których nie da się zweryfikować na poziomie pojedynczej heurystyki: że wynik jest
 * <b>powtarzalny</b> (ten sam zestaw formatek zawsze daje ten sam rozkrój), że optymalizator faktycznie <b>przelicza
 * cały katalog</b> i nie zwraca wariantu gorszego niż którykolwiek z nich, oraz że <b>priorytet realnie steruje</b>
 * wyborem. Konkretnego zwycięzcy nie utrwalamy — zależy od strojenia polityk pakowania.</p>
 */
class CuttingOptimizerTest {

    private static final int KERF_MM = 4;
    private static final int DETERMINISM_RUNS = 10;

    private final CuttingOptimizer optimizer = new CuttingOptimizer();

    private static StockSheetSpec sheet(int count) {
        return new StockSheetSpec(2800, 2070, "U702", "Biały", 18, count, SheetOrigin.NEW_SHEET);
    }

    /** Zestaw mieszanych formatek — na tyle duży, żeby heurystyki realnie się różniły wynikiem. */
    private static List<PanelSpec> mixedPanels() {
        List<PanelSpec> panels = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            panels.add(new PanelSpec(1300, 900, true, "U702", "Bok " + index));
            panels.add(new PanelSpec(700, 450, true, "U702", "Półka " + index));
            panels.add(new PanelSpec(400, 380, false, "U702", "Front " + index));
        }
        return panels;
    }

    /** Metryki zwycięzcy w formie porównywalnej — rozkroje są strukturami z tożsamościowym equals. */
    private static String fingerprint(CuttingOptimizationResult result) {
        MultiSheetPackingResult layout = result.layout();
        return result.heuristic() + "|" + layout.sheetCount() + "|" + layout.totalUsedArea() + "|"
                + layout.totalWasteArea() + "|" + layout.totalCutLength() + "|" + layout.totalCutCount() + "|"
                + layout.unplaced().size();
    }

    @Nested
    class Determinism {

        @ParameterizedTest
        @EnumSource(OptimizationPriority.class)
        void shouldReturnIdenticalLayoutOnEveryRun(OptimizationPriority priority) {
            // given
            List<StockSheetSpec> pool = List.of(sheet(20));
            List<PanelSpec> panels = mixedPanels();

            // when — ten sam wsad liczony wielokrotnie
            List<String> fingerprints = new ArrayList<>();
            for (int run = 0; run < DETERMINISM_RUNS; run++) {
                fingerprints.add(fingerprint(optimizer.optimize(pool, panels, KERF_MM, priority)));
            }

            // then — bez losowości i bez zegara wynik nie ma prawa się zmienić między przebiegami
            assertThat(fingerprints).containsOnly(fingerprints.get(0));
        }

        @Test
        void shouldNotDependOnOptimizerInstance() {
            // given — klasa jest bezstanowa, więc świeża instancja musi dać ten sam wynik
            List<StockSheetSpec> pool = List.of(sheet(20));
            List<PanelSpec> panels = mixedPanels();

            // when
            CuttingOptimizationResult first = optimizer.optimize(pool, panels, KERF_MM, OptimizationPriority.LEAST_WASTE);
            CuttingOptimizationResult second =
                    new CuttingOptimizer().optimize(pool, panels, KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then
            assertThat(fingerprint(second)).isEqualTo(fingerprint(first));
        }

        @Test
        void shouldNotConsumeInputCollections() {
            // given — listy wejściowe należą do wołającego; optymalizator liczy je 12 razy, więc nie może ich zużyć
            List<StockSheetSpec> pool = new ArrayList<>(List.of(sheet(3)));
            List<PanelSpec> panels = new ArrayList<>(mixedPanels());

            // when
            optimizer.optimize(pool, panels, KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then
            assertThat(pool).hasSize(1);
            assertThat(panels).hasSize(mixedPanels().size());
        }
    }

    @Nested
    class CatalogCoverage {

        @ParameterizedTest
        @EnumSource(OptimizationPriority.class)
        void shouldNeverReturnLayoutWorseThanAnySingleHeuristic(OptimizationPriority priority) {
            // given
            List<StockSheetSpec> pool = List.of(sheet(20));
            List<PanelSpec> panels = mixedPanels();
            LayoutScorer scorer = new LayoutScorer(priority);

            // when
            CuttingOptimizationResult best = optimizer.optimize(pool, panels, KERF_MM, priority);

            // then — to jest cała obietnica optymalizatora: policzyliśmy katalog i nie zostawiliśmy nic lepszego
            MultiSheetPacker packer = new MultiSheetPacker();
            for (PackingHeuristic heuristic : PackingHeuristic.CATALOG) {
                MultiSheetPackingResult candidate = packer.pack(pool, panels, KERF_MM, heuristic);
                assertThat(scorer.compare(best.layout(), candidate)).isLessThanOrEqualTo(0);
            }
        }

        @Test
        void shouldReportHeuristicFromCatalog() {
            // given
            CuttingOptimizationResult result =
                    optimizer.optimize(List.of(sheet(20)), mixedPanels(), KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then — bez tej informacji nie da się wyjaśnić, skąd wziął się konkretny układ
            assertThat(PackingHeuristic.CATALOG).contains(result.heuristic());
        }

        @Test
        void shouldPickFirstCatalogEntryWhenEveryHeuristicTies() {
            // given — atrapa packera oddaje ten sam rozkrój dla każdej heurystyki, więc remis jest pełny
            List<StockSheetSpec> pool = List.of(sheet(20));
            List<PanelSpec> panels = mixedPanels();
            MultiSheetPackingResult sameForEveryHeuristic =
                    new MultiSheetPacker().pack(pool, panels, KERF_MM, PackingHeuristic.CATALOG.get(0));

            MultiSheetPacker packer = mock(MultiSheetPacker.class);
            when(packer.pack(any(), any(), anyInt(), any())).thenReturn(sameForEveryHeuristic);

            // when
            CuttingOptimizationResult result = new CuttingOptimizer(packer)
                    .optimize(pool, panels, KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then — remis nie zmienia zwycięzcy, więc wygrywa wariant napotkany jako pierwszy
            assertThat(result.heuristic()).isEqualTo(PackingHeuristic.CATALOG.get(0));
        }

        @Test
        void shouldPackEveryHeuristicFromCatalog() {
            // given
            MultiSheetPacker packer = mock(MultiSheetPacker.class);
            when(packer.pack(any(), any(), anyInt(), any()))
                    .thenReturn(new MultiSheetPackingResult(List.of(), List.of()));

            // when
            new CuttingOptimizer(packer).optimize(List.of(sheet(20)), mixedPanels(), KERF_MM,
                    OptimizationPriority.LEAST_WASTE);

            // then — katalog ma być przeliczony w całości, wariant po wariancie
            for (PackingHeuristic heuristic : PackingHeuristic.CATALOG) {
                verify(packer).pack(any(), any(), anyInt(), eq(heuristic));
            }
        }
    }

    @Nested
    class Priorities {

        @ParameterizedTest
        @EnumSource(OptimizationPriority.class)
        void shouldPlaceEveryPanelWhenPoolIsLargeEnough(OptimizationPriority priority) {
            // when
            CuttingOptimizationResult result =
                    optimizer.optimize(List.of(sheet(20)), mixedPanels(), KERF_MM, priority);

            // then
            assertThat(result.allPlaced()).isTrue();
            assertThat(result.layout().unplaced()).isEmpty();
            assertThat(result.priority()).isEqualTo(priority);
        }

        @Test
        void shouldFallBackToDefaultPriorityWhenNoneGiven() {
            // when
            CuttingOptimizationResult result = optimizer.optimize(List.of(sheet(20)), mixedPanels(), KERF_MM, null);

            // then
            assertThat(result.priority()).isEqualTo(OptimizationPriority.defaultPriority());
        }

        @Test
        void shouldPreferSmallerSheetsWhenPriorityAsksForIt() {
            // given — zrzynka mieści komplet, pełny format też; pula podaje najpierw zrzynkę
            StockSheetSpec offcut = new StockSheetSpec(1000, 800, "U702", "Biały", 18, 1, SheetOrigin.OFFCUT);
            List<PanelSpec> panels = List.of(new PanelSpec(900, 700, true, "U702", "Front"));

            // when
            CuttingOptimizationResult result = optimizer.optimize(List.of(offcut, sheet(5)), panels, KERF_MM,
                    OptimizationPriority.SMALLER_SHEETS);

            // then — przy tym priorytecie liczy się pole materiału schodzącego z magazynu
            assertThat(result.layout().totalSheetArea()).isEqualTo(offcut.area());
        }
    }

    @Nested
    class ExhaustedPool {

        @Test
        void shouldReportUnplacedPanelsWhenPoolRunsOut() {
            // given — jeden arkusz na zestaw wymagający kilku
            CuttingOptimizationResult result =
                    optimizer.optimize(List.of(sheet(1)), mixedPanels(), KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then — niekompletny rozkrój nadal jest wynikiem; decyzję o nim podejmuje warstwa wyżej
            assertThat(result.allPlaced()).isFalse();
            assertThat(result.layout().unplaced()).isNotEmpty();
            assertThat(result.layout().sheetCount()).isEqualTo(1);
        }

        @Test
        void shouldReturnEmptyLayoutWhenPoolIsEmpty() {
            // given
            List<PanelSpec> panels = mixedPanels();

            // when
            CuttingOptimizationResult result =
                    optimizer.optimize(List.of(), panels, KERF_MM, OptimizationPriority.LEAST_WASTE);

            // then — brak materiału to wciąż poprawny wynik, a nie wyjątek
            assertThat(result.layout().layouts()).isEmpty();
            assertThat(result.layout().unplaced()).containsExactlyElementsOf(panels);
            assertThat(result.heuristic()).isEqualTo(PackingHeuristic.CATALOG.get(0));
        }
    }
}
