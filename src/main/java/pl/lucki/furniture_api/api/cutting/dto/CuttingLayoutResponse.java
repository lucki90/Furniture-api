package pl.lucki.furniture_api.api.cutting.dto;

import java.util.List;

/**
 * Odpowiedź wizualizacji rozkroju gilotynowego.
 *
 * @param sheets            rozkroje kolejnych arkuszy
 * @param sheetCount        liczba zużytych arkuszy
 * @param totalCutLengthMm  łączna długość cięć w milimetrach
 * @param totalCutCount     łączna liczba cięć
 * @param totalSheetAreaMm2 łączne pole arkuszy w milimetrach kwadratowych
 * @param totalUsedAreaMm2  łączne pole formatek w milimetrach kwadratowych
 * @param totalWasteAreaMm2 łączne pole wolnych resztek w milimetrach kwadratowych; nie obejmuje pola rzazu,
 *                          które raportuje osobno {@code totalKerfAreaMm2}
 * @param totalKerfAreaMm2  łączne pole materiału usuniętego przez rzaz
 * @param utilization       wykorzystanie arkuszy w zakresie {@code 0.0}–{@code 1.0}
 */
public record CuttingLayoutResponse(
        List<SheetDto> sheets,
        int sheetCount,
        long totalCutLengthMm,
        int totalCutCount,
        long totalSheetAreaMm2,
        long totalUsedAreaMm2,
        long totalWasteAreaMm2,
        long totalKerfAreaMm2,
        double utilization
) {

    public CuttingLayoutResponse {
        sheets = List.copyOf(sheets);
    }

    /**
     * Rozkrój pojedynczego arkusza wraz z metrykami.
     *
     * @param wasteAreaMm2 pole wolnych prostokątów z {@code offcuts}; nie obejmuje pola rzazu
     * @param kerfAreaMm2  pole materiału usuniętego przez wszystkie cięcia na tym arkuszu
     */
    public record SheetDto(
            int index,
            int width,
            int height,
            String material,
            String color,
            int thicknessMm,
            String origin,
            int kerfMm,
            List<PlacementDto> placements,
            List<CutDto> cuts,
            List<OffcutDto> offcuts,
            long usedAreaMm2,
            long wasteAreaMm2,
            long kerfAreaMm2,
            long cutLengthMm,
            int cutCount,
            double utilization
    ) {

        public SheetDto {
            placements = List.copyOf(placements);
            cuts = List.copyOf(cuts);
            offcuts = List.copyOf(offcuts);
        }
    }

    /** Formatka ułożona na arkuszu. */
    public record PlacementDto(
            int x,
            int y,
            int width,
            int height,
            boolean rotated,
            String boardRef,
            String label
    ) {
    }

    /** Jedno cięcie gilotynowe. */
    public record CutDto(
            String axis,
            int coord,
            int from,
            int to,
            int length,
            int depth
    ) {
    }

    /** Wolny prostokąt po rozkroju; użyteczny może trafić do magazynu zrzynek. */
    public record OffcutDto(
            int x,
            int y,
            int width,
            int height,
            long areaMm2,
            boolean useful
    ) {
    }
}
