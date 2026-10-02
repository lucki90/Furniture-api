package pl.lucki.furniture_api.domain.board.grain;

/**
 * Grupa płyt, dla której użytkownik ustawia kierunek słoja.
 *
 * <p>Grupa wyznacza też znaczenie osi płyty: fronty mają {@code sideX} = wysokość i {@code sideY} = szerokość,
 * boki {@code sideX} = wysokość i {@code sideY} = głębokość, a płyty poziome (wieńce, półki)
 * {@code sideX} = głębokość i {@code sideY} = szerokość szafki. {@link #NONE} to płyty ukryte — słój bez
 * znaczenia.</p>
 */
public enum GrainGroup {
    FRONT,
    SIDE,
    PANEL,
    NONE
}
