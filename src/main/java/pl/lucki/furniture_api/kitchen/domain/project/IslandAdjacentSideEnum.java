package pl.lucki.furniture_api.kitchen.domain.project;

/**
 * Strona wyspy przylegająca do ściany pomieszczenia (peninsula).
 * Dotyczy tylko ścian typu {@link WallTypeEnum#ISLAND}.
 *
 * <p>Gdy {@code adjacentToWall != NONE}, wyspa jest w formie peninsula przyklejonej do ściany
 * wskazanym bokiem. Na tym boku:</p>
 * <ul>
 *   <li>blat nie ma wysunięcia (overhang = 0),</li>
 *   <li>cokół jest pomijany,</li>
 *   <li>panel boczny / blenda tylna nie są renderowane,</li>
 *   <li>odstęp do ściany nie jest walidowany przez clearance check.</li>
 * </ul>
 */
public enum IslandAdjacentSideEnum {
    /**
     * Wyspa wolnostojąca — brak kontaktu ze ścianami pomieszczenia.
     */
    NONE,

    /**
     * Wyspa przyklejona lewym bokiem do ściany.
     */
    LEFT,

    /**
     * Wyspa przyklejona prawym bokiem do ściany.
     */
    RIGHT,

    /**
     * Wyspa przyklejona tyłem do ściany (peninsula klasyczna).
     */
    BACK
}
