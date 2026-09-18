package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Arkusz źródłowy dostępny dla silnika rozkroju.
 *
 * <p>Pula arkuszy jest od pierwszej wersji <b>niejednorodna i skończona</b>: dostawca może zwrócić kilka formatów
 * handlowych oraz zrzynki, każdy w ograniczonej liczbie sztuk. Pełny arkusz kupowany „na żądanie” modelujemy jako
 * wysoki {@link #count()}, a nie jako nieskończoność — dzięki temu ta sama pętla packera obsłuży realny magazyn.</p>
 *
 * @param width     szerokość arkusza w milimetrach
 * @param height    wysokość arkusza w milimetrach
 * @param material  materiał płyty, część klucza grupującego
 * @param color     kolor płyty, część klucza grupującego
 * @param thickness grubość płyty w milimetrach, część klucza grupującego
 * @param count     liczba dostępnych sztuk tego arkusza
 * @param origin    pochodzenie arkusza: nowy format handlowy albo odzyskana zrzynka
 */
public record StockSheetSpec(int width, int height, String material, String color, int thickness,
                             int count, SheetOrigin origin) {

    public StockSheetSpec {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Wymiary arkusza muszą być dodatnie, otrzymano: %d x %d"
                    .formatted(width, height));
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Liczba dostępnych arkuszy musi być dodatnia, otrzymano: " + count);
        }
    }

    public long area() {
        return (long) width * height;
    }

    /** Czy formatka o zadanych wymiarach w ogóle zmieści się na tym arkuszu, bez uwzględniania obrotu. */
    public boolean canHold(int panelWidth, int panelHeight) {
        return panelWidth <= width && panelHeight <= height;
    }

    /** Ten sam arkusz z inną liczbą sztuk — używane przy pomniejszaniu dostępnej puli. */
    public StockSheetSpec withCount(int newCount) {
        return new StockSheetSpec(width, height, material, color, thickness, newCount, origin);
    }
}
