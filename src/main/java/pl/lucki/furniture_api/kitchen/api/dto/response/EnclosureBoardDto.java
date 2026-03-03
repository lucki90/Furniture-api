package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pojedyncza płyta generowana przez kalkulację obudowy szafki.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnclosureBoardDto {

    /**
     * Opisowy label płyty (np. "Płyta boczna", "Cokół prostopadły", "Blenda boczna", "Podpora blendy").
     */
    private String label;

    /**
     * Szerokość płyty w mm (dla SIDE_PLATE* = distanceFromWallMm; dla PARALLEL = fillerWidthMm lub supportW).
     */
    private int widthMm;

    /**
     * Wysokość płyty w mm (corpusH, corpusH+plinthH lub corpusH-supportHReduction).
     */
    private int heightMm;

    /**
     * Grubość płyty w mm (standardowo 18 mm).
     */
    private int thicknessMm;

    /**
     * Koszt materiału tej płyty.
     */
    private BigDecimal materialCost;
}
