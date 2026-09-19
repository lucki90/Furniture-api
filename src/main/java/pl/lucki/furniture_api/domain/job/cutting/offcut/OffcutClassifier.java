package pl.lucki.furniture_api.domain.job.cutting.offcut;

import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.OffcutCandidate;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;

import java.util.List;
import java.util.Objects;

/**
 * Dzieli resztki po rozkroju na zrzynki warte zachowania i odpad, którego nie opłaca się odkładać.
 *
 * <p>Wejściem są wolne liście drzewa cięć, więc każda zrzynka jest z definicji prostokątem wyciętym gilotynowo —
 * klasyfikator niczego nie przycina ani nie scala, tylko przepuszcza resztki przez próg
 * {@link OffcutPolicy}. Resztka, która progu nie przeszła, nie znika z bilansu: nadal liczy się jako odpad
 * arkusza ({@link SheetLayout#wasteArea()}), po prostu nie trafia na magazyn.</p>
 *
 * <p>Klasyfikator celowo zna wyłącznie model rozkroju, a nie silnik — dzięki temu magazyn zrzynek można podpiąć,
 * nie wiążąc go z tym, jak powstał układ formatek.</p>
 */
public class OffcutClassifier {

    private final OffcutPolicy policy;

    public OffcutClassifier(OffcutPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "Próg użyteczności zrzynki jest wymagany");
    }

    /**
     * Zrzynki z jednego arkusza, w kolejności obchodzenia drzewa cięć.
     *
     * <p>Klucz materiałowy bierzemy z arkusza źródłowego — zrzynka jest zawsze z tego samego materiału, koloru
     * i grubości co płyta, z której ją odcięto.</p>
     */
    public List<OffcutCandidate> classify(SheetLayout layout) {
        return layout.freeRectangles().stream()
                .filter(free -> policy.isUseful(free.width(), free.height()))
                .map(free -> toCandidate(layout, free))
                .toList();
    }

    /** Zrzynki z całego zlecenia, arkusz po arkuszu. */
    public List<OffcutCandidate> classify(List<SheetLayout> layouts) {
        return layouts.stream()
                .map(this::classify)
                .flatMap(List::stream)
                .toList();
    }

    private OffcutCandidate toCandidate(SheetLayout layout, CutNode free) {
        return new OffcutCandidate(layout.stockSpec(), free.x(), free.y(), free.width(), free.height());
    }
}
