package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;

import java.util.List;

/**
 * Wybór najlepszego rozkroju — przelicza zestaw formatek całym katalogiem heurystyk i zostawia zwycięzcę.
 *
 * <p>Żadna pojedyncza heurystyka nie wygrywa na wszystkich zestawach, więc zamiast zgadywać, którą wybrać, liczymy
 * wszystkie warianty z {@link PackingHeuristic#CATALOG} i porównujemy je funkcją celu. Katalog jest stały i
 * uporządkowany, polityki nie korzystają z losowości ani zegara, a {@link LayoutScorer#isBetter} przy remisie zostawia
 * dotychczasowego zwycięzcę — dlatego te same formatki zawsze dają ten sam rozkrój, niezależnie od przebiegu.</p>
 *
 * <p>Klasa jest bezstanowa tak samo jak {@link MultiSheetPacker}: cały stan przebiegu żyje w zmiennych lokalnych
 * {@link #optimize}, więc jedna instancja obsługuje równoległe kalkulacje.</p>
 */
public class CuttingOptimizer {

    private final MultiSheetPacker packer;

    public CuttingOptimizer() {
        this(new MultiSheetPacker());
    }

    public CuttingOptimizer(MultiSheetPacker packer) {
        this.packer = packer;
    }

    /**
     * Liczy rozkrój każdą heurystyką z katalogu i zwraca najlepszy wynik wg podanego priorytetu.
     *
     * @param pool     dostępne arkusze w kolejności ustalonej przez dostawcę materiału
     * @param panels   formatki do ułożenia
     * @param kerfMm   szerokość rzazu piły
     * @param priority funkcja celu; {@code null} oznacza {@link OptimizationPriority#defaultPriority()}
     */
    public CuttingOptimizationResult optimize(List<StockSheetSpec> pool, List<PanelSpec> panels, int kerfMm,
                                              OptimizationPriority priority) {
        LayoutScorer scorer = new LayoutScorer(priority);
        MultiSheetPackingResult best = null;
        PackingHeuristic winner = null;

        for (PackingHeuristic heuristic : PackingHeuristic.CATALOG) {
            MultiSheetPackingResult candidate = packer.pack(pool, panels, kerfMm, heuristic);
            if (scorer.isBetter(candidate, best)) {
                best = candidate;
                winner = heuristic;
            }
        }
        return new CuttingOptimizationResult(best, winner, scorer.priority());
    }
}
