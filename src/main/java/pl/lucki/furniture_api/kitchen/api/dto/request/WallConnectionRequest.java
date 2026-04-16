package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;

/**
 * Opisuje połączenie dwóch ścian w narożniku kuchni.
 *
 * <p>Indeksy wallIndexA i wallIndexB wskazują na pozycje ścian w tablicy {@code walls[]}
 * w {@link MultiWallCalculateRequest}. Kolejność jest umowna — backend interpretuje
 * connectionType i samodzielnie ustala która ściana jest "główną" a która "boczną".</p>
 *
 * <p>Przykład: MAIN (index=0) + LEFT (index=1) → wallIndexA=0, wallIndexB=1, connectionType=L_CORNER_LEFT</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WallConnectionRequest {

    /**
     * Indeks ściany A (zazwyczaj MAIN lub pozioma) w tablicy walls[].
     */
    @Min(value = 0, message = "ex.wall.connection.index.negative")
    private int wallIndexA;

    /**
     * Indeks ściany B (zazwyczaj LEFT/RIGHT lub pionowa) w tablicy walls[].
     */
    @Min(value = 0, message = "ex.wall.connection.index.negative")
    private int wallIndexB;

    /**
     * Typ geometryczny połączenia — określa stronę narożnika i kolejność ścian.
     */
    @NotNull(message = "ex.wall.connection.type.required")
    private WallConnectionType connectionType;

    /**
     * Typ łączenia blatów w tym narożniku.
     * Domyślnie MITER_JOINT (skos 45°) — najbardziej estetyczne.
     */
    @Builder.Default
    private CountertopJointType cornerJointType = CountertopJointType.MITER_JOINT;
}
