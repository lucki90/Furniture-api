package pl.lucki.furniture_api.domain.job.cutting;

import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;

import java.util.List;

/**
 * Wynik kalkulacji rozkroju: prace cięcia, komponenty odpadu oraz surowe układy arkuszy.
 *
 * <p>Układy arkuszy są tu po to, żeby warstwy wyżej (wizualizacja, magazyn zrzynek, raporty) nie musiały liczyć
 * rozkroju drugi raz. Wycena ich nie używa — to dodatkowe wyjście, nie zamiennik dla dwóch pierwszych list.</p>
 *
 * @param cuttingJobs     prace cięcia
 * @param wasteComponents komponenty odpadu arkuszowego
 * @param sheetLayouts    układy formatek na arkuszach, w kolejności zużycia arkuszy
 */
public record CuttingCalculationResult(
        List<CuttingDto> cuttingJobs,
        List<SheetWasteDto> wasteComponents,
        List<SheetLayout> sheetLayouts
) {

    /**
     * Pusty wynik — brak prac, odpadu i układów.
     */
    public static CuttingCalculationResult empty() {
        return new CuttingCalculationResult(List.of(), List.of(), List.of());
    }
}
