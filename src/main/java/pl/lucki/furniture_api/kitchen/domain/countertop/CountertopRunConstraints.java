package pl.lucki.furniture_api.kitchen.domain.countertop;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.kitchen.domain.layout.RunSpan;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;

/**
 * Ograniczenia przebiegu blatu ściany wynikające z narożników projektu ({@code CornerRunTrimResolver}).
 *
 * <p>Koniec przebiegu wymuszony przez {@link #trim()} leży na złączu narożnym albo przy ścianie, więc nie ma
 * oklejania krawędzi bocznej. Przebieg, który po przycięciu znika, leży w całości pod blatem sąsiedniej ściany.</p>
 *
 * @param trim     wymuszone końce przebiegu
 * @param supports wirtualne podparcia blatu wzdłuż ściany (ramię szafki L sąsiedniej ściany); wyznaczają początek
 *                 i koniec przebiegu tak jak szafki z blatem
 */
public record CountertopRunConstraints(RunTrim trim, List<RunSpan> supports) {

    public static final CountertopRunConstraints NONE = new CountertopRunConstraints(RunTrim.NONE, List.of());

    public CountertopRunConstraints {
        supports = List.copyOf(supports);
    }

    public static CountertopRunConstraints of(RunTrim trim) {
        return new CountertopRunConstraints(trim, List.of());
    }

    public CountertopRunConstraints withTrim(RunTrim value) {
        return new CountertopRunConstraints(value, supports);
    }

    public CountertopRunConstraints withSupport(RunSpan support) {
        List<RunSpan> extended = new ArrayList<>(supports);
        extended.add(support);
        return new CountertopRunConstraints(trim, extended);
    }
}
