package pl.lucki.furniture_api.domain.board.grain;

/** Kierunek słoja płyt w płaszczyźnie frontu (drzwi, fronty szuflad, blendy, front ślepy). */
public enum FrontGrainDirectionEnum {
    ALONG_HEIGHT(GrainAxis.ALONG_SIDE_X),
    ALONG_WIDTH(GrainAxis.ALONG_SIDE_Y),
    ANY(GrainAxis.ANY);

    private final GrainAxis axis;

    FrontGrainDirectionEnum(GrainAxis axis) {
        this.axis = axis;
    }

    public GrainAxis axis() {
        return axis;
    }
}
