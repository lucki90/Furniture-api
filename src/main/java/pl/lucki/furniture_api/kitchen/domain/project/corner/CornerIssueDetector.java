package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandednessEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Wykrywa problemy geometrii narożników na podstawie pozycji z requestu.
 *
 * <p>Błędy (nie zależą od właściciela narożnika):</p>
 * <ul>
 *   <li>{@link CornerIssueCodes#CORNER_CABINET_DUPLICATE} — szafki narożne z obu ścian w jednym narożniku,</li>
 *   <li>{@link CornerIssueCodes#CABINETS_OVERLAP_CROSS_WALL} — bryły szafek z dwóch ścian nachodzą na siebie.</li>
 * </ul>
 * <p>Ostrzeżenia: szafka stojąca przed frontem szafki sąsiedniej ściany (zasłonięty front, za mały luz), reguły
 * szafki typu B (ślepa część, zasłonięcie, strona mechanizmu) oraz szafka narożna poza końcem ściany.</p>
 *
 * <p>Spójne z frontendem: {@code detectCornerIssues()} w {@code service/corner-layout/corner-issues.detector.ts}.</p>
 */
@Component
@RequiredArgsConstructor
public class CornerIssueDetector {

    /**
     * Zapas na szczeliny frontów w książkowej szerokości ślepego narożnika {@code S = 580 − 50 + X + Y + 4}
     * ({@code _docs/_cabinets_doc/06-base-corner.md}).
     */
    static final int BLIND_CORNER_FRONT_RESERVE_MM = 4;

    private final CornerFootprintFactory footprintFactory;
    private final CornerOwnershipResolver ownershipResolver;

    public List<CornerIssue> detect(
            List<ProjectWallRequest> walls,
            WallTopology topology,
            CornerGeometrySettings settings) {
        IssueCollector collector = new IssueCollector();
        for (WallCorner corner : topology.corners()) {
            for (CornerLevel level : CornerLevel.values()) {
                List<CornerFootprint> footprints = footprintFactory.footprints(corner, walls, level, settings);
                CornerOwnership ownership = ownershipResolver.resolve(corner, footprints);
                detectCrossWallConflicts(corner, footprints, level, collector);
                detectBlindCornerIssues(ownership, footprints, level, settings, collector);
                detectFacingIssues(corner, footprints, settings, collector);
            }
        }
        detectCornerCabinetsAwayFromWallEnds(walls, settings, collector);
        return collector.issues();
    }

    private void detectCrossWallConflicts(
            WallCorner corner,
            List<CornerFootprint> footprints,
            CornerLevel level,
            IssueCollector collector) {
        for (CornerFootprint onA : onWall(footprints, corner.wallIndexA())) {
            for (CornerFootprint onB : onWall(footprints, corner.wallIndexB())) {
                if (onA.isCornerCabinetAtCorner() && onB.isCornerCabinetAtCorner()) {
                    collector.add(pairIssue(CornerIssueCodes.CORNER_CABINET_DUPLICATE, onA, onB, level));
                } else if (onA.overlaps(onB)) {
                    collector.add(pairIssue(CornerIssueCodes.CABINETS_OVERLAP_CROSS_WALL, onA, onB, level));
                }
            }
        }
    }

    private void detectBlindCornerIssues(
            CornerOwnership ownership,
            List<CornerFootprint> footprints,
            CornerLevel level,
            CornerGeometrySettings settings,
            IssueCollector collector) {
        CornerFootprint blind = ownership.ownerCornerCabinet();
        if (blind == null || !blind.isBlindCornerCabinet() || ownership.hasCornerCabinetsOnBothWalls()) {
            return;
        }

        Optional<CornerFootprint> covering = footprints.stream()
                .filter(footprint -> footprint.wallIndex() != blind.wallIndex())
                .filter(footprint -> !footprint.overlaps(blind))
                .filter(footprint -> footprint.nearEdgeMm() <= blind.reachMm() + settings.cornerClearanceMm())
                .min(Comparator.comparingInt(CornerFootprint::nearEdgeMm));

        if (covering.isEmpty()) {
            collector.add(warning(CornerIssueCodes.BLIND_UNCOVERED, args(
                    "cabinetId", blind.cabinetId(),
                    "wallType", blind.wallType().name(),
                    "level", level.name())));
        } else {
            detectBlindPartTooShort(blind, covering.get(), collector);
        }
        detectHandednessMismatch(blind, collector);
    }

    private void detectBlindPartTooShort(CornerFootprint blind, CornerFootprint covering, IssueCollector collector) {
        CornerCabinetRequest cornerRequest = blind.cabinet().getCornerRequest();
        CornerHandleTypeEnum handleType = cornerRequest.getCornerHandleType() != null
                ? cornerRequest.getCornerHandleType()
                : CornerHandleTypeEnum.SCREWED;
        int requiredMm = covering.reachMm() + handleType.getFillerWidthMm() + BLIND_CORNER_FRONT_RESERVE_MM
                - blind.nearEdgeMm();
        int widthMm = blind.cabinet().getWidth();
        int openingFrontMm = cornerRequest.getFrontUchylnyWidthMm() != null && cornerRequest.getFrontUchylnyWidthMm() > 0
                ? cornerRequest.getFrontUchylnyWidthMm()
                : widthMm / 2;
        int actualMm = widthMm - openingFrontMm;
        if (actualMm < requiredMm) {
            collector.add(warning(CornerIssueCodes.BLIND_PART_TOO_SHORT, args(
                    "cabinetId", blind.cabinetId(),
                    "wallType", blind.wallType().name(),
                    "requiredMm", String.valueOf(requiredMm),
                    "actualMm", String.valueOf(actualMm))));
        }
    }

    /**
     * Front otwierany szafki typu B leży po stronie przeciwnej do narożnika: przy narożniku na początku ściany —
     * po prawej, przy narożniku na końcu ściany — po lewej. Sprawdzane tylko dla mechanizmów z jawną stroną.
     */
    private void detectHandednessMismatch(CornerFootprint blind, IssueCollector collector) {
        CornerCabinetRequest cornerRequest = blind.cabinet().getCornerRequest();
        CornerMechanismTypeEnum mechanism = cornerRequest.getMechanism();
        CornerHandednessEnum actual = cornerRequest.getHandedness();
        if (actual == null || !(mechanism.isMagicCorner() || mechanism.isLeMans())) {
            return;
        }
        CornerHandednessEnum expected = blind.wallEnd() == WallEnd.START
                ? CornerHandednessEnum.RIGHT
                : CornerHandednessEnum.LEFT;
        if (actual != expected) {
            collector.add(warning(CornerIssueCodes.HANDEDNESS_MISMATCH, args(
                    "cabinetId", blind.cabinetId(),
                    "wallType", blind.wallType().name(),
                    "expected", expected.name(),
                    "actual", actual.name())));
        }
    }

    /**
     * Szafka {@code standing} stoi przed frontem szafki {@code front}, gdy zaczyna się za jej zasięgiem, a front
     * leży w pasie zajmowanym przez bok szafki {@code standing}. Szafki narożne mają własne reguły.
     */
    private void detectFacingIssues(
            WallCorner corner,
            List<CornerFootprint> footprints,
            CornerGeometrySettings settings,
            IssueCollector collector) {
        for (CornerFootprint onA : onWall(footprints, corner.wallIndexA())) {
            for (CornerFootprint onB : onWall(footprints, corner.wallIndexB())) {
                if (onA.overlaps(onB)) {
                    continue;
                }
                detectStandingInFront(onA, onB, settings, collector);
                detectStandingInFront(onB, onA, settings, collector);
            }
        }
    }

    private void detectStandingInFront(
            CornerFootprint front,
            CornerFootprint standing,
            CornerGeometrySettings settings,
            IssueCollector collector) {
        boolean standsInFront = standing.nearEdgeMm() >= front.reachMm() && front.nearEdgeMm() < standing.reachMm();
        if (!standsInFront || front.isCornerCabinet() || standing.isCornerCabinet()) {
            return;
        }
        int gapMm = standing.nearEdgeMm() - front.reachMm();
        if (gapMm < settings.cornerClearanceMm()) {
            collector.add(warning(CornerIssueCodes.CLEARANCE_TOO_SMALL, args(
                    "cabinetId", standing.cabinetId(),
                    "wallType", standing.wallType().name(),
                    "requiredMm", String.valueOf(front.reachMm() + settings.cornerClearanceMm()),
                    "actualMm", String.valueOf(standing.nearEdgeMm()))));
        }
        if (gapMm < front.cabinet().getDepth()) {
            collector.add(warning(CornerIssueCodes.FRONT_BLOCKED, args(
                    "cabinetId", front.cabinetId(),
                    "wallType", front.wallType().name(),
                    "blockingCabinetId", standing.cabinetId(),
                    "blockingWallType", standing.wallType().name())));
        }
    }

    private void detectCornerCabinetsAwayFromWallEnds(
            List<ProjectWallRequest> walls,
            CornerGeometrySettings settings,
            IssueCollector collector) {
        for (ProjectWallRequest wall : walls) {
            if (wall.getWallType() == WallTypeEnum.ISLAND || wall.getCabinets() == null) {
                continue;
            }
            for (ProjectCabinetRequest cabinet : wall.getCabinets()) {
                if (cabinet.getKitchenCabinetType() != KitchenCabinetTypeEnum.CORNER_CABINET) {
                    continue;
                }
                int fromStartMm = CornerFootprintFactory.startWithEnclosureMm(cabinet, settings);
                int fromEndMm = wall.getWidthMm() - CornerFootprintFactory.endWithEnclosureMm(cabinet, settings);
                int offsetMm = Math.min(fromStartMm, fromEndMm);
                if (offsetMm >= CornerReachResolver.reachMm(cabinet, settings)) {
                    collector.add(warning(CornerIssueCodes.CORNER_CABINET_NOT_AT_CORNER, args(
                            "cabinetId", cabinet.getCabinetId(),
                            "wallType", wall.getWallType().name(),
                            "offsetMm", String.valueOf(offsetMm))));
                }
            }
        }
    }

    private static List<CornerFootprint> onWall(List<CornerFootprint> footprints, int wallIndex) {
        return footprints.stream().filter(footprint -> footprint.wallIndex() == wallIndex).toList();
    }

    private static CornerIssue pairIssue(String code, CornerFootprint onA, CornerFootprint onB, CornerLevel level) {
        return new CornerIssue(code, CornerIssueSeverity.ERROR, args(
                "cabinetId1", onA.cabinetId(),
                "wallType1", onA.wallType().name(),
                "cabinetId2", onB.cabinetId(),
                "wallType2", onB.wallType().name(),
                "level", level.name()));
    }

    private static CornerIssue warning(String code, Map<String, String> arguments) {
        return new CornerIssue(code, CornerIssueSeverity.WARNING, arguments);
    }

    private static Map<String, String> args(String... keysAndValues) {
        Map<String, String> arguments = new LinkedHashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            arguments.put(keysAndValues[i], keysAndValues[i + 1]);
        }
        return arguments;
    }

    /**
     * Zbiera problemy bez powtórzeń: zabudowa pełnej wysokości jest sprawdzana na obu poziomach, więc ten sam
     * problem (bez względu na poziom) jest zgłaszany raz.
     */
    private static final class IssueCollector {

        private final List<CornerIssue> issues = new ArrayList<>();
        private final Set<String> keys = new HashSet<>();

        void add(CornerIssue issue) {
            Map<String, String> identity = new LinkedHashMap<>(issue.arguments());
            identity.remove("level");
            if (keys.add(issue.code() + identity)) {
                issues.add(issue);
            }
        }

        List<CornerIssue> issues() {
            return List.copyOf(issues);
        }
    }
}
