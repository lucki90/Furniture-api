package pl.lucki.furniture_api.domain.board.grain;

import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

/**
 * Kierunki słoja trzech grup płyt.
 *
 * <p>W requestach i ustawieniach pola mogą być puste (brak nadpisania). Ustawienia efektywne, z kompletem pól,
 * buduje wyłącznie {@link GrainDirectionResolver}.</p>
 */
public record GrainDirections(
        FrontGrainDirectionEnum front,
        SideGrainDirectionEnum side,
        PanelGrainDirectionEnum panel) {

    /** Słój frontów i boków pionowo, płyt poziomych wzdłuż szerokości szafki. */
    public static final GrainDirections DEFAULT = new GrainDirections(
            FrontGrainDirectionEnum.ALONG_HEIGHT,
            SideGrainDirectionEnum.ALONG_HEIGHT,
            PanelGrainDirectionEnum.ALONG_WIDTH);

    /**
     * Kierunek słoja płyty o danej nazwie. Nazwa spoza {@link BoardNameEnum} (np. pusta) oznacza płytę bez
     * znaczenia dla słoja. Brakujące pole grupy przyjmuje wartość z {@link #DEFAULT}.
     */
    public GrainAxis axisFor(String boardName) {
        if (boardName == null) {
            return GrainAxis.ANY;
        }
        try {
            return axisFor(BoardNameEnum.valueOf(boardName));
        } catch (IllegalArgumentException e) {
            return GrainAxis.ANY;
        }
    }

    public GrainAxis axisFor(BoardNameEnum boardName) {
        return switch (boardName.grainGroup()) {
            case FRONT -> (front != null ? front : DEFAULT.front).axis();
            case SIDE -> (side != null ? side : DEFAULT.side).axis();
            case PANEL -> (panel != null ? panel : DEFAULT.panel).axis();
            case NONE -> GrainAxis.ANY;
        };
    }
}
