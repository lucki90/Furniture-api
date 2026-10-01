package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import org.springframework.lang.Nullable;

/**
 * Właściciel narożnika na jednym poziomie: ściana, która „przechodzi” przez narożnik.
 *
 * @param ownerWallIndex         indeks ściany-właściciela
 * @param ownerCornerCabinet     szafka narożna właściciela stojąca w narożniku albo {@code null}
 * @param cornerCabinetsAtCorner wszystkie szafki narożne stojące w narożniku (więcej niż jedna oznacza konflikt)
 */
public record CornerOwnership(
        int ownerWallIndex,
        @Nullable CornerFootprint ownerCornerCabinet,
        List<CornerFootprint> cornerCabinetsAtCorner) {

    public CornerOwnership {
        cornerCabinetsAtCorner = List.copyOf(cornerCabinetsAtCorner);
    }

    /**
     * Czy w narożniku stoją szafki narożne z obu ścian.
     */
    public boolean hasCornerCabinetsOnBothWalls() {
        return cornerCabinetsAtCorner.stream().map(CornerFootprint::wallIndex).distinct().count() > 1;
    }
}
