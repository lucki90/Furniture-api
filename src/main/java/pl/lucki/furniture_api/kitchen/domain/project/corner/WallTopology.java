package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import java.util.Optional;

/**
 * Połączenia ścian projektu wyliczone z typów ścian przez {@link WallTopologyResolver}.
 *
 * @param corners narożniki projektu (w kolejności: narożnik lewy, narożnik prawy)
 */
public record WallTopology(List<WallCorner> corners) {

    public WallTopology {
        corners = List.copyOf(corners);
    }

    public static WallTopology empty() {
        return new WallTopology(List.of());
    }

    /**
     * Narożnik na danym końcu ściany albo pusty wynik, gdy ten koniec nie styka się z inną ścianą.
     */
    public Optional<WallCorner> cornerAt(int wallIndex, WallEnd end) {
        return corners.stream()
                .filter(corner -> corner.touches(wallIndex, end))
                .findFirst();
    }
}
