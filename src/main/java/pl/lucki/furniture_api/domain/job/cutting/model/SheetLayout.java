package pl.lucki.furniture_api.domain.job.cutting.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rozkrój jednego arkusza — ułożone formatki, wykonane cięcia i wynikające z nich metryki.
 *
 * <p>Metryki nie są przechowywane, tylko liczone z drzewa i list, żeby nie mogły rozjechać się z rzeczywistym
 * układem. Podstawowy niezmiennik, którego pilnują testy packera, brzmi: suma pól wszystkich liści plus pole
 * wszystkich rzazów równa się polu arkusza.</p>
 *
 * <p>Odpad ({@link #wasteArea()}) liczymy jak serwis referencyjny — jako wszystko, co nie stało się formatką,
 * czyli resztki <b>razem</b> z materiałem zjedzonym przez rzazy. Samo pole wolnych prostokątów jest dostępne
 * osobno jako {@link #freeArea()}, bo to z niego powstają zrzynki.</p>
 *
 * @param stockSpec  arkusz źródłowy, na którym pracował packer
 * @param root       korzeń drzewa cięć obejmujący całą powierzchnię arkusza
 * @param placements formatki ułożone na arkuszu, w kolejności układania
 * @param cuts       cięcia w kolejności wykonywania
 * @param kerfMm     grubość rzazu użyta przy tym rozkroju, w milimetrach
 */
public record SheetLayout(StockSheetSpec stockSpec, CutNode root, List<PanelPlacement> placements,
                          List<CutSegment> cuts, int kerfMm) {

    public SheetLayout {
        if (kerfMm < 0) {
            throw new IllegalArgumentException("Grubość rzazu nie może być ujemna, otrzymano: " + kerfMm);
        }
        placements = List.copyOf(placements);
        cuts = List.copyOf(cuts);
    }

    public long sheetArea() {
        return stockSpec.area();
    }

    /** Pole faktycznie wyciętych formatek — licznik uzysku. */
    public long usedArea() {
        return placements.stream().mapToLong(PanelPlacement::area).sum();
    }

    /** Suma długości rzazów w milimetrach — podstawa wyceny cięcia, zastępuje heurystykę obwodową. */
    public long cutLength() {
        return cuts.stream().mapToLong(CutSegment::length).sum();
    }

    public int cutCount() {
        return cuts.size();
    }

    /** Pole materiału usuniętego przez piłę. */
    public long kerfArea() {
        return cuts.stream().mapToLong(segment -> segment.kerfArea(kerfMm)).sum();
    }

    /** Pole wolnych prostokątów, z których mogą powstać zrzynki. */
    public long freeArea() {
        return freeRectangles().stream().mapToLong(CutNode::area).sum();
    }

    /** Wszystko, co nie stało się formatką: resztki, naddatki wokół formatek oraz rzazy. */
    public long wasteArea() {
        return sheetArea() - usedArea();
    }

    /** Udział pola formatek w polu arkusza, w zakresie {@code 0.0}–{@code 1.0}. */
    public double utilization() {
        return (double) usedArea() / sheetArea();
    }

    /** Wolne liście drzewa cięć — wejście dla klasyfikatora zrzynek. */
    public List<CutNode> freeRectangles() {
        List<CutNode> freeLeaves = new ArrayList<>();
        root.collectFreeLeaves(freeLeaves);
        return freeLeaves;
    }

    /** Czy na arkuszu nie ułożono ani jednej formatki — taki arkusz nie powinien trafić do wyniku. */
    public boolean isEmpty() {
        return placements.isEmpty();
    }
}
