package pl.lucki.furniture_api.domain.board.grain;

/**
 * Kierunek słoja płyt poziomych: wieńców, półek, listew cargo i blendy okapu.
 *
 * <p>Dla płyt L-shape szafki narożnej „szerokość” to oś {@code sideY}, tak jak w pozostałych płytach poziomych.</p>
 */
public enum PanelGrainDirectionEnum {
    ALONG_WIDTH(GrainAxis.ALONG_SIDE_Y),
    ALONG_DEPTH(GrainAxis.ALONG_SIDE_X),
    ANY(GrainAxis.ANY);

    private final GrainAxis axis;

    PanelGrainDirectionEnum(GrainAxis axis) {
        this.axis = axis;
    }

    public GrainAxis axis() {
        return axis;
    }
}
