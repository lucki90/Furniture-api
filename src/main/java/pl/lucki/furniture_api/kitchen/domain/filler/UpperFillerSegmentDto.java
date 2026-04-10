package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

/**
 * Jeden segment blendy górnej (maks. 2800 mm długości). Blenda górna może być podzielona na kilka segmentów gdy ściana
 * jest szersza niż 2800 mm.
 */
@Data
@Builder
public class UpperFillerSegmentDto {

    /**
     * Numer segmentu (0 = pierwszy od lewej).
     */
    private int segmentIndex;

    /**
     * Pozycja X lewej krawędzi segmentu (mm od lewej krawędzi ściany).
     */
    private int positionX;

    /**
     * Długość segmentu (mm, maks. 2800).
     */
    private int lengthMm;

    /**
     * Wysokość segmentu = upperFillerHeightMm z ustawień użytkownika.
     */
    private int heightMm;

    /**
     * Czy segment wymaga łącznika do poprzedniego (true dla segmentów od 2. wzwyż).
     */
    private boolean requiresJoint;

    /**
     * Koszt materiału (płyta 18mm).
     */
    private BigDecimal materialCost;

    /**
     * Koszt cięcia (obwód × stawka).
     */
    private BigDecimal cuttingCost;

    /**
     * Suma kosztów segmentu.
     */
    private BigDecimal totalCost;
}
