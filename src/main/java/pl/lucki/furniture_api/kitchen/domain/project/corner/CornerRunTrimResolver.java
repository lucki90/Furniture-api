package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopDepthResolver;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthConstants;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrims.CornerCountertopJoint;

/**
 * Wyznacza przycięcia przebiegów blatu i cokołu w narożnikach, tak aby kwadrat narożny nie był liczony
 * wielokrotnie.
 *
 * <p>Narożnik łączy przebiegi tylko wtedy, gdy właściciel (poziom BASE, {@link CornerOwnershipResolver}) ma szafkę
 * stojącą w narożniku, a ściana dostawiona ma podparcie blatu w strefie narożnej: ramię szafki L właściciela albo
 * najbliższą szafkę nie dalej niż sięgają szafki właściciela wzdłuż ściany dostawionej, powiększone o luz narożny.</p>
 *
 * <ul>
 *   <li>Ramię szafki L właściciela jest wirtualnym podparciem blatu ściany dostawionej, więc blat nad ramieniem
 *   powstaje także bez szafek tej ściany.</li>
 *   <li>Blat przechodzący (żeński; wybór użytkownika z {@link CornerJointConfig}, bez niego właściciel) dochodzi do
 *   ściany w narożniku. Blat drugiej ściany (męski) przy łyżwie wchodzi za front blatu przechodzącego na głębokość
 *   wcięcia ({@link CornerGeometrySettings#lyzwaRecessMm()}), przy listwie kończy się na jego froncie, a przy cięciu
 *   45° też dochodzi do ściany (oba blaty są wtedy pełnymi prostokątami).</li>
 *   <li>Cokoły zamykają narożnik w płaszczyznach cokołów: cokół właściciela zaczyna się na płaszczyźnie cokołu
 *   wzdłuż ściany dostawionej (ramię szafki L albo najbliższa szafka sąsiada), a cokół ściany dostawionej dochodzi do
 *   płaszczyzny cokołu właściciela. Płaszczyzna cokołu leży o cofnięcie cokołu za frontem szafki.</li>
 * </ul>
 *
 * <p>Narożnik bez połączenia nie zmienia przebiegów. Spójne z frontendem dla blatu:
 * {@code resolveCornerCountertopTrims()} w {@code service/corner-layout/corner-run-trims.ts}.</p>
 */
@Component
@RequiredArgsConstructor
public class CornerRunTrimResolver {

    /**
     * Tolerancja dopasowania szafki ściany dostawionej do strefy narożnej (zaokrąglenia pozycji).
     */
    static final int CORNER_ZONE_TOLERANCE_MM = 1;

    private final CornerFootprintFactory footprintFactory;
    private final CornerOwnershipResolver ownershipResolver;

    public CornerRunTrims resolve(
            List<ProjectWallRequest> walls,
            WallTopology topology,
            CornerGeometrySettings settings) {
        Map<Integer, WallRunTrims> trims = new HashMap<>();
        List<CornerCountertopJoint> joints = new ArrayList<>();

        for (WallCorner corner : topology.corners()) {
            List<CornerFootprint> base = footprintFactory.footprints(corner, walls, CornerLevel.BASE, settings);
            CornerSides sides = CornerSides.of(corner, ownershipResolver.resolve(corner, base).ownerWallIndex());
            joinCountertops(walls, base, corner, sides, settings, trims).ifPresent(joints::add);
            joinPlinths(walls, base, sides, settings, trims);
        }
        return new CornerRunTrims(trims, joints);
    }

    private Optional<CornerCountertopJoint> joinCountertops(
            List<ProjectWallRequest> walls,
            List<CornerFootprint> base,
            WallCorner corner,
            CornerSides sides,
            CornerGeometrySettings settings,
            Map<Integer, WallRunTrims> trims) {
        ProjectWallRequest owner = walls.get(sides.ownerIndex());
        ProjectWallRequest partner = walls.get(sides.partnerIndex());
        if (!countertopEnabled(owner) || !countertopEnabled(partner)) {
            return Optional.empty();
        }
        Predicate<CornerFootprint> withCountertop = footprint ->
                KitchenCabinetZoneResolver.requiresCountertop(footprint.cabinet());
        List<CornerFootprint> ownerAtCorner = ownerAtCorner(base, sides, withCountertop);
        Optional<CornerFootprint> ownerArm = ownerAtCorner.stream()
                .filter(CornerRunTrimResolver::hasPartnerWallArm)
                .findFirst();
        CornerFootprint partnerNearest = partnerNearest(base, sides, withCountertop);
        if (ownerAtCorner.isEmpty()
                || (ownerArm.isEmpty() && !partnerInCornerZone(ownerAtCorner, partnerNearest, sides, settings))) {
            return Optional.empty();
        }

        ownerArm.ifPresent(arm -> update(trims, sides.partnerIndex(), wallTrims -> wallTrims.withCountertopSupport(
                sides.partnerEnd(), partner.getWidthMm(), partnerAxisExtentMm(List.of(arm), sides))));
        int passingWallIndex = trimJoinedCountertops(walls, corner, passThroughSides(corner, sides), settings, trims);
        return Optional.of(new CornerCountertopJoint(corner, passingWallIndex));
    }

    /**
     * Blat przechodzący (żeński) dochodzi do ściany. Blat drugiej ściany (męski) kończy się w odległości od narożnika:
     * głębokość blatu przechodzącego minus wcięcie (łyżwa), głębokość blatu przechodzącego (listwa) albo 0 (cięcie 45°).
     *
     * @return indeks ściany z blatem przechodzącym
     */
    private static int trimJoinedCountertops(
            List<ProjectWallRequest> walls,
            WallCorner corner,
            CornerSides countertopSides,
            CornerGeometrySettings settings,
            Map<Integer, WallRunTrims> trims) {
        ProjectWallRequest passing = walls.get(countertopSides.ownerIndex());
        ProjectWallRequest joining = walls.get(countertopSides.partnerIndex());
        int passingDepthMm = CountertopDepthResolver.depthMm(cabinets(passing), passing.getCountertop());
        int joiningEndMm = switch (corner.joint().type()) {
            case MITER_45 -> 0;
            case LYZWA -> Math.max(0, passingDepthMm - settings.lyzwaRecessMm());
            case ALUMINUM_STRIP -> passingDepthMm;
        };
        update(trims, countertopSides.ownerIndex(), wallTrims ->
                wallTrims.withCountertop(countertopSides.ownerEnd(), passing.getWidthMm(), 0));
        update(trims, countertopSides.partnerIndex(), wallTrims ->
                wallTrims.withCountertop(countertopSides.partnerEnd(), joining.getWidthMm(), joiningEndMm));
        return countertopSides.ownerIndex();
    }

    /**
     * Strony blatu: ściana wybrana przez użytkownika jako przechodząca, bez wyboru — właściciel narożnika.
     */
    private static CornerSides passThroughSides(WallCorner corner, CornerSides ownerSides) {
        Integer passThroughWallIndex = corner.joint().passThroughWallIndex();
        return passThroughWallIndex != null ? CornerSides.of(corner, passThroughWallIndex) : ownerSides;
    }

    private void joinPlinths(
            List<ProjectWallRequest> walls,
            List<CornerFootprint> base,
            CornerSides sides,
            CornerGeometrySettings settings,
            Map<Integer, WallRunTrims> trims) {
        ProjectWallRequest owner = walls.get(sides.ownerIndex());
        ProjectWallRequest partner = walls.get(sides.partnerIndex());
        if (!plinthEnabled(owner) || !plinthEnabled(partner)) {
            return;
        }
        Predicate<CornerFootprint> withPlinth = footprint ->
                KitchenCabinetZoneResolver.requiresPlinth(footprint.cabinet());
        List<CornerFootprint> ownerAtCorner = ownerAtCorner(base, sides, withPlinth);
        CornerFootprint partnerNearest = partnerNearest(base, sides, withPlinth);
        if (ownerAtCorner.isEmpty() || !partnerInCornerZone(ownerAtCorner, partnerNearest, sides, settings)) {
            return;
        }

        int ownerSetbackMm = plinthSetbackMm(owner);
        CornerFootprint ownerCornerCabinet = ownerAtCorner.get(0);
        int ownerPlaneMm = plinthPlaneMm(ownerCornerCabinet, ownerSetbackMm);
        // Wzdłuż ściany dostawionej przy narożniku stoi ramię szafki L właściciela albo najbliższa szafka sąsiada.
        int partnerPlaneMm = ownerAtCorner.stream()
                .filter(CornerRunTrimResolver::hasPartnerWallArm)
                .findFirst()
                .map(armCabinet -> plinthPlaneMm(armCabinet, ownerSetbackMm))
                .orElseGet(() -> plinthPlaneMm(partnerNearest, plinthSetbackMm(partner)));

        update(trims, sides.ownerIndex(), wallTrims ->
                wallTrims.withPlinth(sides.ownerEnd(), owner.getWidthMm(), partnerPlaneMm));
        update(trims, sides.partnerIndex(), wallTrims ->
                wallTrims.withPlinth(sides.partnerEnd(), partner.getWidthMm(), ownerPlaneMm));
    }

    /**
     * Szafki właściciela stojące w narożniku, od najbliższej narożnika.
     */
    private static List<CornerFootprint> ownerAtCorner(
            List<CornerFootprint> footprints,
            CornerSides sides,
            Predicate<CornerFootprint> filter) {
        return footprints.stream()
                .filter(footprint -> footprint.wallIndex() == sides.ownerIndex())
                .filter(filter)
                .filter(footprint -> footprint.nearEdgeMm() < footprint.reachMm())
                .sorted(Comparator.comparingInt(CornerFootprint::nearEdgeMm))
                .toList();
    }

    @Nullable
    private static CornerFootprint partnerNearest(
            List<CornerFootprint> footprints,
            CornerSides sides,
            Predicate<CornerFootprint> filter) {
        return footprints.stream()
                .filter(footprint -> footprint.wallIndex() == sides.partnerIndex())
                .filter(filter)
                .min(Comparator.comparingInt(CornerFootprint::nearEdgeMm))
                .orElse(null);
    }

    /**
     * Najbliższa szafka ściany dostawionej stoi w strefie narożnej szafek właściciela.
     */
    private static boolean partnerInCornerZone(
            List<CornerFootprint> ownerAtCorner,
            @Nullable CornerFootprint partnerNearest,
            CornerSides sides,
            CornerGeometrySettings settings) {
        if (partnerNearest == null) {
            return false;
        }
        int occupancyMm = partnerAxisExtentMm(ownerAtCorner, sides);
        return partnerNearest.nearEdgeMm() <= occupancyMm + settings.cornerClearanceMm() + CORNER_ZONE_TOLERANCE_MM;
    }

    /**
     * Jak daleko od narożnika sięgają szafki właściciela wzdłuż ściany dostawionej (ramię szafki L albo zasięg).
     */
    private static int partnerAxisExtentMm(List<CornerFootprint> ownerFootprints, CornerSides sides) {
        return ownerFootprints.stream()
                .flatMap(footprint -> footprint.rects().stream())
                .mapToInt(rect -> sides.ownerIsWallA() ? rect.vMax() : rect.uMax())
                .max()
                .orElse(0);
    }

    private static boolean hasPartnerWallArm(CornerFootprint footprint) {
        return footprint.rects().size() > 1;
    }

    /**
     * Odległość płaszczyzny cokołu szafki od jej ściany: zasięg (korpus i front) minus cofnięcie cokołu.
     */
    private static int plinthPlaneMm(CornerFootprint footprint, int setbackMm) {
        return Math.max(0, footprint.reachMm() - setbackMm);
    }

    private static boolean countertopEnabled(ProjectWallRequest wall) {
        CountertopRequest countertop = wall.getCountertop();
        return countertop == null || countertop.isEnabled();
    }

    private static boolean plinthEnabled(ProjectWallRequest wall) {
        PlinthRequest plinth = wall.getPlinth();
        return plinth == null || plinth.isEnabled();
    }

    private static int plinthSetbackMm(ProjectWallRequest wall) {
        PlinthRequest plinth = wall.getPlinth();
        return plinth != null ? plinth.getSetbackMm() : PlinthConstants.DEFAULT_SETBACK_MM;
    }

    private static List<ProjectCabinetRequest> cabinets(ProjectWallRequest wall) {
        return wall.getCabinets() != null ? wall.getCabinets() : List.of();
    }

    private static void update(Map<Integer, WallRunTrims> trims, int wallIndex, UnaryOperator<WallRunTrims> change) {
        trims.put(wallIndex, change.apply(trims.getOrDefault(wallIndex, WallRunTrims.NONE)));
    }

    /**
     * Strony narożnika: ściana-właściciel i ściana dostawiona z ich końcami w narożniku.
     */
    private record CornerSides(int ownerIndex, WallEnd ownerEnd, int partnerIndex, WallEnd partnerEnd,
            boolean ownerIsWallA) {

        static CornerSides of(WallCorner corner, int ownerIndex) {
            boolean ownerIsWallA = ownerIndex == corner.wallIndexA();
            return ownerIsWallA
                    ? new CornerSides(corner.wallIndexA(), corner.endA(), corner.wallIndexB(), corner.endB(), true)
                    : new CornerSides(corner.wallIndexB(), corner.endB(), corner.wallIndexA(), corner.endA(), false);
        }
    }
}
