package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;

import java.util.List;

/**
 * Rozkrój całego zlecenia — arkusze w kolejności cięcia plus formatki, dla których zabrakło materiału.
 *
 * <p>Metryki nie są przechowywane, tylko sumowane z arkuszy, żeby nie mogły rozjechać się z rzeczywistym układem.
 * To one są wejściem funkcji celu: wariant rozkroju porównujemy po liczbie arkuszy, odpadzie, długości i liczbie
 * cięć — nigdy po samych współrzędnych formatek.</p>
 *
 * <p>Niepuste {@link #unplaced()} oznacza, że pula arkuszy się wyczerpała albo któraś formatka nie mieści się na
 * żadnym dostępnym arkuszu. Taki wynik jest poprawny i policzalny — decyzję, czy dokupić materiał, czy odrzucić
 * zlecenie, podejmuje warstwa wyżej.</p>
 *
 * @param layouts  rozkroje kolejnych arkuszy; każdy zawiera co najmniej jedną formatkę
 * @param unplaced formatki, których nie udało się nigdzie ułożyć
 */
public record MultiSheetPackingResult(List<SheetLayout> layouts, List<PanelSpec> unplaced) {

    public MultiSheetPackingResult {
        layouts = List.copyOf(layouts);
        unplaced = List.copyOf(unplaced);
    }

    /** Czy każda formatka ze zlecenia znalazła miejsce — warunek konieczny, by rozkrój dało się wykonać. */
    public boolean allPlaced() {
        return unplaced.isEmpty();
    }

    /** Liczba arkuszy do pocięcia — pierwsze kryterium funkcji celu. */
    public int sheetCount() {
        return layouts.size();
    }

    /** Pole wszystkich zużytych arkuszy; przy niejednorodnej puli nie wynika z samej ich liczby. */
    public long totalSheetArea() {
        return layouts.stream().mapToLong(SheetLayout::sheetArea).sum();
    }

    /** Pole formatek — licznik uzysku całego zlecenia. */
    public long totalUsedArea() {
        return layouts.stream().mapToLong(SheetLayout::usedArea).sum();
    }

    /** Wszystko, co nie stało się formatką: resztki, naddatki wokół formatek oraz rzazy. */
    public long totalWasteArea() {
        return layouts.stream().mapToLong(SheetLayout::wasteArea).sum();
    }

    /** Suma długości rzazów w milimetrach — podstawa wyceny cięcia. */
    public long totalCutLength() {
        return layouts.stream().mapToLong(SheetLayout::cutLength).sum();
    }

    /** Liczba cięć na wszystkich arkuszach — miara pracochłonności rozkroju. */
    public int totalCutCount() {
        return layouts.stream().mapToInt(SheetLayout::cutCount).sum();
    }

    /** Udział pola formatek w polu zużytych arkuszy, w zakresie {@code 0.0}–{@code 1.0}; {@code 0.0} dla pustego wyniku. */
    public double utilization() {
        long sheetArea = totalSheetArea();
        return sheetArea == 0 ? 0.0 : (double) totalUsedArea() / sheetArea;
    }
}
