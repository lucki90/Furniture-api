package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;

/**
 * Zwycięski rozkrój wraz z informacją, skąd się wziął.
 *
 * <p>Obok samego układu niesiemy heurystykę i priorytet, bo bez nich wynik jest nie do wyjaśnienia: przy tym samym
 * zestawie formatek zmiana priorytetu daje inny rozkrój i trzeba umieć pokazać, która decyzja za tym stoi.</p>
 *
 * @param layout    najlepszy rozkrój znaleziony w katalogu
 * @param heuristic heurystyka, która go wyprodukowała
 * @param priority  funkcja celu użyta przy porównaniu wariantów
 */
public record CuttingOptimizationResult(MultiSheetPackingResult layout, PackingHeuristic heuristic,
                                        OptimizationPriority priority) {

    public CuttingOptimizationResult {
        if (layout == null || heuristic == null || priority == null) {
            throw new IllegalArgumentException("Wynik optymalizacji wymaga rozkroju, heurystyki i priorytetu");
        }
    }

    /** Czy wszystkie formatki znalazły materiał — skrót do metryki zwycięskiego rozkroju. */
    public boolean allPlaced() {
        return layout.allPlaced();
    }
}
