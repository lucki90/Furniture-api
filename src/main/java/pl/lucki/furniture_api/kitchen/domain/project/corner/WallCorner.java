package pl.lucki.furniture_api.kitchen.domain.project.corner;

import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;

/**
 * Narożnik łączący ścianę A (MAIN albo CORNER_LEFT/CORNER_RIGHT) ze ścianą B (LEFT albo RIGHT).
 *
 * <p>Indeksy odnoszą się do listy ścian aktualnego requestu. Końce ścian są podane w widoku z wnętrza kuchni:
 * {@code L_CORNER_LEFT} łączy {@code A.START} z {@code B.END}, a {@code L_CORNER_RIGHT} łączy {@code A.END}
 * z {@code B.START}.</p>
 *
 * @param wallIndexA     indeks ściany A
 * @param endA           koniec ściany A stykający się z narożnikiem
 * @param wallIndexB     indeks ściany B
 * @param endB           koniec ściany B stykający się z narożnikiem
 * @param connectionType typ połączenia
 * @param jointType      sposób łączenia blatów w narożniku
 */
public record WallCorner(
        int wallIndexA,
        WallEnd endA,
        int wallIndexB,
        WallEnd endB,
        WallConnectionType connectionType,
        CountertopJointType jointType) {

    /**
     * Czy narożnik leży na wskazanym końcu ściany.
     */
    public boolean touches(int wallIndex, WallEnd end) {
        return (wallIndexA == wallIndex && endA == end) || (wallIndexB == wallIndex && endB == end);
    }

    /**
     * Połączenie w formacie requestu — dla serwisów, które przyjmują {@link WallConnectionRequest}.
     */
    public WallConnectionRequest toConnectionRequest() {
        return WallConnectionRequest.builder()
                .wallIndexA(wallIndexA)
                .wallIndexB(wallIndexB)
                .connectionType(connectionType)
                .cornerJointType(jointType)
                .build();
    }
}
