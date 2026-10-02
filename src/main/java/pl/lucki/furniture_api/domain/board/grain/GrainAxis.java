package pl.lucki.furniture_api.domain.board.grain;

/**
 * Kierunek słoja w osiach formatki ({@code sideX} × {@code sideY}).
 *
 * <p>Wymiar wzdłuż słoja trafia przy rozkroju na długą oś arkusza (2800 mm), a w zamówieniu płyt do kolumny
 * „Długość – kierunek słoja”. {@link #ANY} oznacza formatkę, którą wolno obracać.</p>
 */
public enum GrainAxis {
    ALONG_SIDE_X,
    ALONG_SIDE_Y,
    ANY
}
