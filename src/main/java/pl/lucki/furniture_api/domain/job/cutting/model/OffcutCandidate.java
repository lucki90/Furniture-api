package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Zrzynka uznana za użyteczną — wolny prostokąt, który po rozkroju warto zachować zamiast policzyć jako odpad.
 *
 * <p>Klucz materiałowy (materiał, kolor, grubość) bierzemy z arkusza źródłowego, żeby nie duplikować go w dwóch
 * miejscach: zrzynka jest zawsze z tego samego materiału co arkusz, z którego została odcięta.</p>
 *
 * <p>W obecnej wersji kandydaci są tylko wyliczani i raportowani — magazyn zrzynek nie zapisuje ich nigdzie
 * (implementacja no-op). Dzięki temu włączenie realnego magazynu nie zmienia kontraktu tego typu.</p>
 *
 * @param source arkusz, z którego pochodzi zrzynka
 * @param x      odległość lewej krawędzi zrzynki od lewej krawędzi arkusza w milimetrach
 * @param y      odległość dolnej krawędzi zrzynki od dolnej krawędzi arkusza w milimetrach
 * @param width  szerokość zrzynki w milimetrach
 * @param height wysokość zrzynki w milimetrach
 */
public record OffcutCandidate(StockSheetSpec source, int x, int y, int width, int height) {

    public OffcutCandidate {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Wymiary zrzynki muszą być dodatnie, otrzymano: %d x %d"
                    .formatted(width, height));
        }
    }

    public long area() {
        return (long) width * height;
    }

    public String material() {
        return source.material();
    }

    public String color() {
        return source.color();
    }

    public int thickness() {
        return source.thickness();
    }

    /** Zamienia zrzynkę w arkusz źródłowy — wejście dla przyszłego magazynu, który poda ją z powrotem do packera. */
    public StockSheetSpec toStockSheet() {
        return new StockSheetSpec(width, height, source.material(), source.color(), source.thickness(),
                1, SheetOrigin.OFFCUT);
    }
}
