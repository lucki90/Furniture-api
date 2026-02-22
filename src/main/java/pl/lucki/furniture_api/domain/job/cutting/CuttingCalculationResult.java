package pl.lucki.furniture_api.domain.job.cutting;

import java.util.List;

/**
 * Result of cutting calculation containing both cutting jobs and waste components.
 *
 * @param cuttingJobs     list of cutting job DTOs
 * @param wasteComponents list of sheet waste component DTOs
 */
public record CuttingCalculationResult(
        List<CuttingDto> cuttingJobs,
        List<SheetWasteDto> wasteComponents
) {

    /**
     * Creates an empty result with no jobs or waste.
     */
    public static CuttingCalculationResult empty() {
        return new CuttingCalculationResult(List.of(), List.of());
    }
}
