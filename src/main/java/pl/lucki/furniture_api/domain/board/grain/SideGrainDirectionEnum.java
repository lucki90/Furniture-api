package pl.lucki.furniture_api.domain.board.grain;

/** Kierunek słoja boków szafki. */
public enum SideGrainDirectionEnum {
    ALONG_HEIGHT(GrainAxis.ALONG_SIDE_X),
    ALONG_DEPTH(GrainAxis.ALONG_SIDE_Y),
    ANY(GrainAxis.ANY);

    private final GrainAxis axis;

    SideGrainDirectionEnum(GrainAxis axis) {
        this.axis = axis;
    }

    public GrainAxis axis() {
        return axis;
    }
}
