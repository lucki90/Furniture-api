package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;

import java.util.Comparator;
import java.util.List;

/**
 * Kolejność, w jakiej packer próbuje układać formatki na arkuszu.
 *
 * <p>Kolejność ma większy wpływ na uzysk niż sam wybór wolnego prostokąta: duże formatki ułożone jako pierwsze
 * zostawiają regularne reszty, a drobiazg dokładany na końcu wypełnia to, co zostało. Dlatego każda z trzech polityk
 * trafia do katalogu heurystyk i jest sprawdzana osobno.</p>
 *
 * <p>Każdy komparator jest domknięty wspólnym łańcuchem rozstrzygającym remisy, żeby wynik sortowania nie zależał od
 * kolejności formatek na wejściu — to warunek powtarzalności całego rozkroju.</p>
 */
public enum SortPolicy {

    /** Od największego pola — klasyczny punkt wyjścia, najlepszy przy mocno zróżnicowanych formatkach. */
    AREA_DESC(Comparator.comparingLong(PanelSpec::area).reversed()),

    /** Od najdłuższego boku — sprzyja formatkom podłużnym, które inaczej blokują arkusz w poprzek. */
    LONGER_SIDE_DESC(Comparator.comparingInt(PanelSpec::maxSide).reversed()),

    /** Od najwyższej formatki — układa poziome pasy, dobrze działa przy wielu elementach tej samej wysokości. */
    HEIGHT_DESC(Comparator.comparingInt(PanelSpec::height).reversed());

    private final Comparator<PanelSpec> comparator;

    SortPolicy(Comparator<PanelSpec> primary) {
        this.comparator = primary.thenComparing(tieBreak());
    }

    public Comparator<PanelSpec> comparator() {
        return comparator;
    }

    /** Zwraca nową listę formatek w kolejności układania; lista wejściowa pozostaje nietknięta. */
    public List<PanelSpec> sort(List<PanelSpec> panels) {
        return panels.stream().sorted(comparator).toList();
    }

    /**
     * Rozstrzyga remisy kryterium głównego.
     *
     * <p>Jest metodą statyczną, a nie stałą, bo stałe pola enuma są inicjalizowane dopiero po jego wartościach —
     * konstruktor sięgający po pole statyczne dostałby {@code null}.</p>
     */
    private static Comparator<PanelSpec> tieBreak() {
        return Comparator.comparingLong(PanelSpec::area).reversed()
                .thenComparing(Comparator.comparingInt(PanelSpec::maxSide).reversed())
                .thenComparing(Comparator.comparingInt(PanelSpec::width).reversed())
                .thenComparing(PanelSpec::boardRef, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(PanelSpec::label, Comparator.nullsLast(Comparator.naturalOrder()));
    }
}
