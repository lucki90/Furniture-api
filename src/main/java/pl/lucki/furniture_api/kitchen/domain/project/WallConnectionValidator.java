package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Waliduje listę połączeń ścian {@link WallConnectionRequest} w kontekście konkretnych ścian projektu.
 *
 * <p>Sprawdza:
 * <ul>
 *   <li>Indeksy mieszczą się w zakresie listy ścian</li>
 *   <li>Ściana nie łączy się sama ze sobą (wallIndexA ≠ wallIndexB)</li>
 *   <li>Brak zduplikowanych połączeń (ta sama para indeksów)</li>
 *   <li>Kompatybilność typów ścian z typem połączenia</li>
 * </ul>
 * </p>
 */
@Component
@Slf4j
public class WallConnectionValidator {

    /**
     * Kompatybilne pary (wallTypeA, wallTypeB) dla L_CORNER_LEFT: ściana A musi być pozioma (MAIN, CORNER_LEFT,
     * CORNER_RIGHT), ściana B musi być pionowa lewa (LEFT).
     */
    private static final Set<WallTypeEnum> HORIZONTAL_WALL_TYPES = Set.of(
            WallTypeEnum.MAIN,
            WallTypeEnum.CORNER_LEFT,
            WallTypeEnum.CORNER_RIGHT
    );

    public void validate(List<WallConnectionRequest> connections, List<ProjectWallRequest> walls) {
        if (connections == null || connections.isEmpty()) {
            return;
        }

        validateConnectionCount(connections);

        Set<String> seen = new HashSet<>();
        Set<Integer> usedVerticalWalls = new HashSet<>();
        Map<Integer, Integer> horizontalUsageCount = new HashMap<>();

        for (int i = 0; i < connections.size(); i++) {
            WallConnectionRequest conn = connections.get(i);
            validateIndices(conn, walls.size(), i);
            validateNotSelfLoop(conn, i);
            validateNoDuplicate(conn, seen, i);
            validateTypeCompatibility(conn, walls, i);
            validateProjectTopology(conn, walls, usedVerticalWalls, horizontalUsageCount, i);
        }

        log.debug("Wall connections validated: {} connections OK", connections.size());
    }

    private void validateConnectionCount(List<WallConnectionRequest> connections) {
        if (connections.size() > 2) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.too.many",
                    String.format("Project contains %d wall connections, but a maximum of 2 is supported",
                            connections.size()));
        }
    }

    private void validateIndices(WallConnectionRequest conn, int wallCount, int connIdx) {
        if (conn.getWallIndexA() >= wallCount) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.index.out.of.range",
                    String.format("Connection[%d]: wallIndexA=%d is out of range (walls count=%d)",
                            connIdx, conn.getWallIndexA(), wallCount));
        }
        if (conn.getWallIndexB() >= wallCount) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.index.out.of.range",
                    String.format("Connection[%d]: wallIndexB=%d is out of range (walls count=%d)",
                            connIdx, conn.getWallIndexB(), wallCount));
        }
    }

    private void validateNotSelfLoop(WallConnectionRequest conn, int connIdx) {
        if (conn.getWallIndexA() == conn.getWallIndexB()) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.self.loop",
                    String.format("Connection[%d]: wall cannot connect to itself (index=%d)",
                            connIdx, conn.getWallIndexA()));
        }
    }

    private void validateNoDuplicate(WallConnectionRequest conn, Set<String> seen, int connIdx) {
        // Klucz symetryczny — (0,1) == (1,0)
        int a = Math.min(conn.getWallIndexA(), conn.getWallIndexB());
        int b = Math.max(conn.getWallIndexA(), conn.getWallIndexB());
        String key = a + ":" + b;
        if (!seen.add(key)) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.duplicate",
                    String.format("Connection[%d]: duplicate connection between walls %d and %d",
                            connIdx, conn.getWallIndexA(), conn.getWallIndexB()));
        }
    }

    private void validateTypeCompatibility(
            WallConnectionRequest conn,
            List<ProjectWallRequest> walls,
            int connIdx) {

        WallTypeEnum typeA = walls.get(conn.getWallIndexA()).getWallType();
        WallTypeEnum typeB = walls.get(conn.getWallIndexB()).getWallType();
        WallConnectionType connType = conn.getConnectionType();

        boolean valid = switch (connType) {
            case L_CORNER_LEFT -> HORIZONTAL_WALL_TYPES.contains(typeA) && typeB == WallTypeEnum.LEFT;
            case L_CORNER_RIGHT -> HORIZONTAL_WALL_TYPES.contains(typeA) && typeB == WallTypeEnum.RIGHT;
        };

        if (!valid) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.incompatible.types",
                    String.format("Connection[%d]: connectionType=%s is incompatible with wall types (%s, %s)",
                            connIdx, connType, typeA, typeB));
        }
    }

    private void validateProjectTopology(
            WallConnectionRequest conn,
            List<ProjectWallRequest> walls,
            Set<Integer> usedVerticalWalls,
            Map<Integer, Integer> horizontalUsageCount,
            int connIdx) {

        int horizontalIdx = conn.getWallIndexA();
        int verticalIdx = conn.getWallIndexB();
        WallTypeEnum horizontalType = walls.get(horizontalIdx).getWallType();
        WallTypeEnum verticalType = walls.get(verticalIdx).getWallType();

        if (!usedVerticalWalls.add(verticalIdx)) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.wall.reused",
                    String.format(
                            "Connection[%d]: vertical wall index %d (%s) is already used by another connection",
                            connIdx, verticalIdx, verticalType));
        }

        int nextHorizontalUsage = horizontalUsageCount.getOrDefault(horizontalIdx, 0) + 1;
        // Defensive check: currently unreachable because validateConnectionCount() caps the project at 2
        // connections, but we keep the rule here in case that global limit is relaxed in a future phase.
        if (nextHorizontalUsage > 2) {
            throw new KitchenServiceValidationException(
                    "ex.wall.connection.wall.reused",
                    String.format(
                            "Connection[%d]: horizontal wall index %d (%s) exceeds the maximum of 2 connections",
                            connIdx, horizontalIdx, horizontalType));
        }

        horizontalUsageCount.put(horizontalIdx, nextHorizontalUsage);
    }
}
