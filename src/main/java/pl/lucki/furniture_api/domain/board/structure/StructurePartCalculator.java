package pl.lucki.furniture_api.domain.board.structure;

import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Interface for calculating a specific part of cabinet structure. Implementations handle individual structural elements
 * like sides, wreaths, shelves, etc.
 */
@FunctionalInterface
public interface StructurePartCalculator {

    /**
     * Calculates boards for a specific structural part of the cabinet.
     *
     * @param context the board calculation context containing all necessary data
     */
    void calculate(BoardCalculationContext context);
}
