package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Pojedyncze cięcie gilotynowe — przechodzi przez całą bieżącą strefę wzdłuż jednej osi.
 *
 * <p>Znaczenie {@code coord} zależy od osi: dla {@link CutAxis#SPLIT_X} jest to stała współrzędna X linii cięcia
 * (a {@code from}/{@code to} to zakres Y), dla {@link CutAxis#SPLIT_Y} odwrotnie. Dzięki temu długość rzazu wynika
 * wprost z zakresu i nie trzeba jej przechowywać osobno.</p>
 *
 * <p>Rzaz o grubości {@code kerf} leży bezpośrednio za linią cięcia i należy do materiału usuniętego — w bilansie
 * pól arkusza liczy się jako {@link #length()} razy grubość rzazu.</p>
 *
 * @param axis  oś, wzdłuż której przebiega cięcie
 * @param coord stała współrzędna linii cięcia w milimetrach
 * @param from  początek cięcia w milimetrach, na osi prostopadłej do {@code coord}
 * @param to    koniec cięcia w milimetrach, na osi prostopadłej do {@code coord}
 * @param depth głębokość w drzewie cięć: {@code 0} to cięcie dzielące cały arkusz
 */
public record CutSegment(CutAxis axis, int coord, int from, int to, int depth) {

    public CutSegment {
        if (to <= from) {
            throw new IllegalArgumentException("Cięcie musi mieć dodatnią długość, otrzymano zakres [%d, %d]"
                    .formatted(from, to));
        }
        if (depth < 0) {
            throw new IllegalArgumentException("Głębokość cięcia nie może być ujemna, otrzymano: " + depth);
        }
    }

    /** Długość rzazu w milimetrach — podstawa zarówno wyceny cięcia, jak i bilansu pól arkusza. */
    public int length() {
        return to - from;
    }

    /** Pole materiału usuniętego przez ten rzaz, przy zadanej grubości ostrza. */
    public long kerfArea(int kerfMm) {
        return (long) length() * kerfMm;
    }
}
