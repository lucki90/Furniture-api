package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Data;

/**
 * Wynik kalkulacji blendy górnej dla jednej ściany. Blenda górna biegnie nad wszystkimi szafkami wiszącymi; jeśli jej
 * długość przekracza 2800 mm, zostaje podzielona na segmenty (każdy ≤ 2800 mm).
 */
@Data
@Builder
public class UpperFillerResponse {

    /**
     * Czy blenda górna istnieje (false gdy upperFillerHeightMm = 0 lub brak szafek wiszących).
     */
    private boolean enabled;

    /**
     * Łączna długość blendy górnej (mm).
     */
    private int totalLengthMm;

    /**
     * Wysokość blendy górnej (mm) = upperFillerHeightMm z ustawień.
     */
    private int heightMm;

    /**
     * Liczba segmentów (1 gdy ≤ 2800 mm, >1 gdy dłuższa).
     */
    private int segmentCount;

    /**
     * True gdy blenda została podzielona na więcej niż 1 segment.
     */
    private boolean wasSplit;

    /**
     * Lista segmentów (każdy ≤ 2800 mm długości).
     */
    private List<UpperFillerSegmentDto> segments;

    /**
     * Łączny koszt wszystkich segmentów.
     */
    private BigDecimal totalCost;
}
