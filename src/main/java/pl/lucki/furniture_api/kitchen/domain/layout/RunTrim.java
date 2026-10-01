package pl.lucki.furniture_api.kitchen.domain.layout;

import org.springframework.lang.Nullable;

/**
 * Wymuszone końce przebiegu elementu ciągłego wzdłuż ściany (blat, cokół), w mm od START ściany.
 *
 * <p>Wartość {@code null} oznacza koniec wyznaczony z szafek. Przycięcia wynikają z narożników projektu: przebieg
 * ściany-właściciela narożnika dochodzi do ściany, a przebieg ściany dostawionej kończy się na krawędzi elementu
 * właściciela.</p>
 *
 * @param startMm wymuszony początek przebiegu przy START ściany
 * @param endMm   wymuszony koniec przebiegu przy END ściany
 */
public record RunTrim(@Nullable Integer startMm, @Nullable Integer endMm) {

    public static final RunTrim NONE = new RunTrim(null, null);

    public RunTrim withStartMm(int value) {
        return new RunTrim(value, endMm);
    }

    public RunTrim withEndMm(int value) {
        return new RunTrim(startMm, value);
    }

    public boolean isNone() {
        return startMm == null && endMm == null;
    }

    public int startOr(int computedMm) {
        return startMm != null ? startMm : computedMm;
    }

    public int endOr(int computedMm) {
        return endMm != null ? endMm : computedMm;
    }
}
