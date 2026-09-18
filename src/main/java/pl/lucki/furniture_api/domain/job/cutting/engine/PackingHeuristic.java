package pl.lucki.furniture_api.domain.job.cutting.engine;

import java.util.List;

import static pl.lucki.furniture_api.domain.job.cutting.engine.FreeRectPolicy.BEST_AREA_FIT;
import static pl.lucki.furniture_api.domain.job.cutting.engine.FreeRectPolicy.BEST_SHORT_SIDE_FIT;
import static pl.lucki.furniture_api.domain.job.cutting.engine.FreeRectPolicy.FIRST_FIT;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SortPolicy.AREA_DESC;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SortPolicy.HEIGHT_DESC;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SortPolicy.LONGER_SIDE_DESC;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SplitPolicy.LONGER_AXIS;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SplitPolicy.SHORTER_AXIS;
import static pl.lucki.furniture_api.domain.job.cutting.engine.SplitPolicy.SPLIT_X_FIRST;

/**
 * Jeden wariant strategii pakowania — komplet trzech decyzji, jakie packer podejmuje przy każdej formatce.
 *
 * <p>Żadna pojedyncza heurystyka nie wygrywa na wszystkich zestawach formatek, więc optymalizator przelicza rozkrój
 * całym katalogiem i wybiera najlepszy wynik wg funkcji celu. Kluczowe jest to, że katalog jest <b>stały i
 * uporządkowany</b>, a same polityki nie korzystają z losowości ani zegara — te same formatki zawsze dają ten sam
 * rozkrój, niezależnie od przebiegu.</p>
 *
 * <p>Pełna siatka trzech polityk to 27 kombinacji; katalog wymienia 12, dobranych tak, żeby każda wartość każdej
 * polityki była reprezentowana, a czas liczenia nie rósł bez realnego zysku na uzysku. Kombinacje są wypisane wprost,
 * a nie generowane pętlą, bo to sama treść decyzji — lista ma być czytelna i stabilna przy przeglądzie kodu.</p>
 *
 * @param sortPolicy     kolejność układania formatek
 * @param freeRectPolicy wybór wolnego prostokąta dla formatki
 * @param splitPolicy    oś pierwszego cięcia po ułożeniu formatki
 */
public record PackingHeuristic(SortPolicy sortPolicy, FreeRectPolicy freeRectPolicy, SplitPolicy splitPolicy) {

    /** Stała, uporządkowana lista wariantów przeliczanych przez optymalizator. */
    public static final List<PackingHeuristic> CATALOG = List.of(
            new PackingHeuristic(AREA_DESC, BEST_AREA_FIT, SHORTER_AXIS),
            new PackingHeuristic(AREA_DESC, BEST_AREA_FIT, LONGER_AXIS),
            new PackingHeuristic(AREA_DESC, BEST_SHORT_SIDE_FIT, SHORTER_AXIS),
            new PackingHeuristic(AREA_DESC, FIRST_FIT, SPLIT_X_FIRST),
            new PackingHeuristic(LONGER_SIDE_DESC, BEST_AREA_FIT, SHORTER_AXIS),
            new PackingHeuristic(LONGER_SIDE_DESC, BEST_AREA_FIT, LONGER_AXIS),
            new PackingHeuristic(LONGER_SIDE_DESC, BEST_SHORT_SIDE_FIT, SHORTER_AXIS),
            new PackingHeuristic(LONGER_SIDE_DESC, FIRST_FIT, SPLIT_X_FIRST),
            new PackingHeuristic(HEIGHT_DESC, BEST_AREA_FIT, SHORTER_AXIS),
            new PackingHeuristic(HEIGHT_DESC, BEST_AREA_FIT, LONGER_AXIS),
            new PackingHeuristic(HEIGHT_DESC, BEST_SHORT_SIDE_FIT, SHORTER_AXIS),
            new PackingHeuristic(HEIGHT_DESC, FIRST_FIT, SPLIT_X_FIRST));

    public PackingHeuristic {
        if (sortPolicy == null || freeRectPolicy == null || splitPolicy == null) {
            throw new IllegalArgumentException("Heurystyka wymaga kompletu trzech polityk");
        }
    }
}
