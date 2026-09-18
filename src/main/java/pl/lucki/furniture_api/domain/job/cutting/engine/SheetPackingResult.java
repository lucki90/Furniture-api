package pl.lucki.furniture_api.domain.job.cutting.engine;

import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;

import java.util.List;

/**
 * Wynik pakowania jednego arkusza: gotowy rozkrój plus formatki, które się na nim nie zmieściły.
 *
 * <p>Niedopasowane formatki wracają w tej samej kolejności, w jakiej packer je odrzucił, żeby kolejny arkusz zaczął
 * od największej z nich i nie trzeba było sortować listy drugi raz.</p>
 *
 * @param layout   rozkrój arkusza; może nie zawierać ani jednej formatki, gdy żadna się nie mieściła
 * @param unplaced formatki do rozłożenia na kolejnych arkuszach
 */
public record SheetPackingResult(SheetLayout layout, List<PanelSpec> unplaced) {

    public SheetPackingResult {
        unplaced = List.copyOf(unplaced);
    }
}
