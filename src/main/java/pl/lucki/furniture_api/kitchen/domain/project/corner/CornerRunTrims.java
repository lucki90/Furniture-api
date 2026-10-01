package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.List;
import java.util.Map;
import org.springframework.lang.Nullable;

/**
 * Przycięcia przebiegów ścian projektu w narożnikach i narożniki, w których blaty się łączą.
 *
 * @param trimsByWallIndex przycięcia ścian według indeksu ściany w requeście
 * @param countertopJoints narożniki z połączeniem blatów i ściana, której blat przechodzi przez narożnik
 */
public record CornerRunTrims(
        Map<Integer, WallRunTrims> trimsByWallIndex,
        List<CornerCountertopJoint> countertopJoints) {

    public static final CornerRunTrims NONE = new CornerRunTrims(Map.of(), List.of());

    public CornerRunTrims {
        trimsByWallIndex = Map.copyOf(trimsByWallIndex);
        countertopJoints = List.copyOf(countertopJoints);
    }

    public WallRunTrims trimsFor(int wallIndex) {
        return trimsByWallIndex.getOrDefault(wallIndex, WallRunTrims.NONE);
    }

    /**
     * Indeks ściany, której blat przechodzi przez narożnik; {@code null}, gdy blaty w narożniku się nie łączą.
     */
    @Nullable
    public Integer countertopOwnerOf(WallCorner corner) {
        return countertopJoints.stream()
                .filter(joint -> joint.corner().equals(corner))
                .map(CornerCountertopJoint::ownerWallIndex)
                .findFirst()
                .orElse(null);
    }

    /**
     * Połączenie blatów w narożniku: blat właściciela przechodzi przez kwadrat narożny, blat ściany dostawionej
     * kończy się na jego krawędzi.
     *
     * @param corner         narożnik
     * @param ownerWallIndex indeks ściany, której blat przechodzi przez narożnik
     */
    public record CornerCountertopJoint(WallCorner corner, int ownerWallIndex) {
    }
}
