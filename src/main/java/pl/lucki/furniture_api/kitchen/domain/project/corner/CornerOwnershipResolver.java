package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Wyznacza właściciela narożnika z geometrii: ścianę, której szafka narożna stoi w narożniku. Bez szafki narożnej
 * właścicielem jest ściana A (MAIN albo CORNER_LEFT/CORNER_RIGHT). Gdy szafki narożne stoją po obu stronach,
 * właścicielem pozostaje ściana A, a konflikt zgłasza detektor problemów.
 *
 * <p>Spójne z frontendem: {@code resolveCornerOwnership()} w
 * {@code service/corner-layout/corner-ownership.resolver.ts}.</p>
 */
@Component
public class CornerOwnershipResolver {

    public CornerOwnership resolve(WallCorner corner, List<CornerFootprint> footprints) {
        List<CornerFootprint> cornerCabinetsAtCorner = footprints.stream()
                .filter(CornerFootprint::isCornerCabinetAtCorner)
                .sorted(Comparator.comparingInt(CornerFootprint::nearEdgeMm))
                .toList();

        CornerFootprint onWallA = firstOnWall(cornerCabinetsAtCorner, corner.wallIndexA());
        CornerFootprint onWallB = firstOnWall(cornerCabinetsAtCorner, corner.wallIndexB());
        if (onWallB != null && onWallA == null) {
            return new CornerOwnership(corner.wallIndexB(), onWallB, cornerCabinetsAtCorner);
        }
        return new CornerOwnership(corner.wallIndexA(), onWallA, cornerCabinetsAtCorner);
    }

    private static CornerFootprint firstOnWall(List<CornerFootprint> footprints, int wallIndex) {
        return footprints.stream()
                .filter(footprint -> footprint.wallIndex() == wallIndex)
                .findFirst()
                .orElse(null);
    }
}
