package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.project.WallConnectionType;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Wyznacza narożniki projektu wyłącznie z typów ścian.
 *
 * <p>Nie korzysta z indeksów przysłanych w {@code connections}: kolejność ścian nie jest stabilna (projekt po
 * ponownym wczytaniu wraca z listą posortowaną po typie ściany), a połączenia nie są zapisywane. Przysłane
 * połączenia są jedynie starszą podpowiedzią sposobu łączenia blatu ({@code cornerJointType}); połączenie blatów
 * rozstrzyga {@link CornerJointConfigResolver}.</p>
 *
 * <p>Reguły (widok z wnętrza kuchni):</p>
 * <ul>
 *   <li>LEFT łączy się z MAIN, a gdy jej brak — z pierwszą CORNER_LEFT: {@code A.START ↔ B.END},</li>
 *   <li>RIGHT łączy się z MAIN, a gdy jej brak — z pierwszą CORNER_RIGHT: {@code A.END ↔ B.START}.</li>
 * </ul>
 *
 * <p>Spójne z frontendem: {@code resolveWallTopology()} w {@code service/corner-layout/wall-topology.resolver.ts}.</p>
 */
@Component
public class WallTopologyResolver {

    private static final List<CornerRule> CORNER_RULES = List.of(
            new CornerRule(WallTypeEnum.LEFT, WallTypeEnum.CORNER_LEFT, WallConnectionType.L_CORNER_LEFT,
                    WallEnd.START, WallEnd.END),
            new CornerRule(WallTypeEnum.RIGHT, WallTypeEnum.CORNER_RIGHT, WallConnectionType.L_CORNER_RIGHT,
                    WallEnd.END, WallEnd.START));

    public WallTopology resolve(List<ProjectWallRequest> walls, @Nullable List<WallConnectionRequest> hints) {
        if (walls == null || walls.isEmpty()) {
            return WallTopology.empty();
        }

        OptionalInt mainIndex = firstIndexOf(walls, WallTypeEnum.MAIN);
        List<WallCorner> corners = new ArrayList<>();
        for (CornerRule rule : CORNER_RULES) {
            OptionalInt sideIndex = firstIndexOf(walls, rule.sideWallType());
            OptionalInt horizontalIndex = mainIndex.isPresent()
                    ? mainIndex
                    : firstIndexOf(walls, rule.fallbackHorizontalType());
            if (sideIndex.isEmpty() || horizontalIndex.isEmpty()) {
                continue;
            }
            int wallIndexA = horizontalIndex.getAsInt();
            int wallIndexB = sideIndex.getAsInt();
            corners.add(new WallCorner(
                    wallIndexA, rule.endA(),
                    wallIndexB, rule.endB(),
                    rule.connectionType(),
                    CornerJointConfigResolver.resolve(
                            wallIndexA, wallIndexB, walls.get(wallIndexB), legacyJointHint(rule.connectionType(), hints))));
        }
        return new WallTopology(corners);
    }

    private static OptionalInt firstIndexOf(List<ProjectWallRequest> walls, WallTypeEnum type) {
        return IntStream.range(0, walls.size())
                .filter(index -> walls.get(index).getWallType() == type)
                .findFirst();
    }

    @Nullable
    private static CountertopJointType legacyJointHint(WallConnectionType connectionType,
            @Nullable List<WallConnectionRequest> hints) {
        if (hints == null) {
            return null;
        }
        return hints.stream()
                .filter(hint -> hint.getConnectionType() == connectionType)
                .map(WallConnectionRequest::getCornerJointType)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    private record CornerRule(
            WallTypeEnum sideWallType,
            WallTypeEnum fallbackHorizontalType,
            WallConnectionType connectionType,
            WallEnd endA,
            WallEnd endB) {

    }
}
