package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;

import java.util.Comparator;

/**
 * Funkcja celu rozkroju — rozstrzyga, który z wariantów wygenerowanych przez heurystyki jest lepszy.
 *
 * <p>Porównujemy <b>wyłącznie metryki</b> z {@link MultiSheetPackingResult}, nigdy współrzędnych formatek. Dzięki temu
 * wynik nie zależy od tego, która heurystyka go wyprodukowała, a zmiana polityk pakowania nie wymaga dotykania funkcji
 * celu.</p>
 *
 * <p>Rozkrój z formatkami bez materiału przegrywa z każdym kompletnym, niezależnie od priorytetu i metryk: rozkrój,
 * którego nie da się wykonać w całości, nie jest „tańszą" wersją wykonalnego. Dopiero wśród wariantów o tym samym
 * statusie kompletności decyduje porządek leksykograficzny wybranego {@link OptimizationPriority}, a gdy i ten daje
 * remis — nie zmieniamy kolejności, więc przy stabilnym sortowaniu wygrywa wariant napotkany wcześniej. To właśnie
 * czyni wybór deterministycznym: katalog heurystyk ma ustaloną kolejność, a remisy jej nie naruszają.</p>
 */
public class LayoutScorer {

    private final OptimizationPriority priority;

    public LayoutScorer(OptimizationPriority priority) {
        this.priority = priority == null ? OptimizationPriority.defaultPriority() : priority;
    }

    /** Priorytet, według którego ten scorer porównuje warianty. */
    public OptimizationPriority priority() {
        return priority;
    }

    /**
     * Porównuje dwa warianty rozkroju.
     *
     * @return wartość ujemną, gdy {@code first} jest lepszy, dodatnią, gdy lepszy jest {@code second}, zero przy remisie
     */
    public int compare(MultiSheetPackingResult first, MultiSheetPackingResult second) {
        return comparator().compare(first, second);
    }

    /** Czy {@code candidate} jest ściśle lepszy od dotychczas najlepszego — remis zostawia zwycięzcę bez zmian. */
    public boolean isBetter(MultiSheetPackingResult candidate, MultiSheetPackingResult best) {
        return best == null || compare(candidate, best) < 0;
    }

    /** Komparator „od najlepszego", gotowy do sortowania i {@code min} na strumieniu wariantów. */
    public Comparator<MultiSheetPackingResult> comparator() {
        Comparator<MultiSheetPackingResult> byCompleteness =
                Comparator.comparingInt(result -> result.allPlaced() ? 0 : 1);
        return byCompleteness.thenComparing(priorityComparator());
    }

    /** Porządek leksykograficzny właściwy dla wybranego priorytetu. */
    private Comparator<MultiSheetPackingResult> priorityComparator() {
        return switch (priority) {
            case LEAST_WASTE -> Comparator.comparingInt(MultiSheetPackingResult::sheetCount)
                    .thenComparingLong(MultiSheetPackingResult::totalWasteArea)
                    .thenComparingLong(MultiSheetPackingResult::totalCutLength);
            case FEWEST_CUTS -> Comparator.comparingInt(MultiSheetPackingResult::sheetCount)
                    .thenComparingInt(MultiSheetPackingResult::totalCutCount)
                    .thenComparingLong(MultiSheetPackingResult::totalCutLength);
            case SMALLER_SHEETS -> Comparator.comparingLong(MultiSheetPackingResult::totalSheetArea)
                    .thenComparingLong(MultiSheetPackingResult::totalWasteArea);
        };
    }
}
