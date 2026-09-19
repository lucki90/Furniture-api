package pl.lucki.furniture_api.domain.job.cutting.offcut;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.job.cutting.model.OffcutCandidate;

import java.util.List;

/**
 * Domyślny magazyn zrzynek — liczy je, ale nigdzie nie zapisuje.
 *
 * <p>Odwzorowuje dzisiejszy stan systemu: resztki fizycznie zostają w warsztacie, lecz aplikacja ich nie
 * ewidencjonuje, więc żaden rozkrój nie może na nie liczyć. Bean istnieje po to, żeby szew był domknięty od
 * pierwszego dnia — silnik zawsze ma komu zgłosić zrzynki i nie potrzebuje gałęzi „a jeśli magazynu nie ma”.</p>
 */
@Component
public class NoOpOffcutInventory implements OffcutInventoryPort {

    @Override
    public void report(List<OffcutCandidate> offcuts) {
        // Magazyn zrzynek nie jest jeszcze wdrożony — świadomie nic nie robimy.
    }
}
