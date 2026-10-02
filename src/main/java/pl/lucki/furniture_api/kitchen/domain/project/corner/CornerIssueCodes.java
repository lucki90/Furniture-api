package pl.lucki.furniture_api.kitchen.domain.project.corner;

/**
 * Kody problemów narożnika. Spójne z frontendem: {@code CORNER_ISSUE_CODES} w
 * {@code service/corner-layout/corner-layout.model.ts}.
 */
public final class CornerIssueCodes {

    /**
     * Bryły szafek z dwóch ścian nachodzą na siebie w narożniku.
     */
    public static final String CABINETS_OVERLAP_CROSS_WALL = "ex.cabinets.overlap.cross.wall";

    /**
     * W jednym narożniku stoją szafki narożne z obu ścian.
     */
    public static final String CORNER_CABINET_DUPLICATE = "ex.corner.cabinet.duplicate";

    /**
     * Szafka narożna nie stoi przy żadnym końcu ściany.
     */
    public static final String CORNER_CABINET_NOT_AT_CORNER = "warning.corner.cabinet.not.at.corner";

    /**
     * Ślepa część szafki typu B jest krótsza niż zasięg szafki sąsiedniej ściany z blendą i zapasem.
     */
    public static final String BLIND_PART_TOO_SHORT = "warning.corner.blind.part.too.short";

    /**
     * Przed ślepą częścią szafki typu B nie stoi szafka sąsiedniej ściany.
     */
    public static final String BLIND_UNCOVERED = "warning.corner.blind.uncovered";

    /**
     * Front szafki jest zasłonięty przez szafkę sąsiedniej ściany stojącą tuż przed nim.
     */
    public static final String FRONT_BLOCKED = "warning.corner.front.blocked";

    /**
     * Szafka sąsiedniej ściany stoi bliżej frontu niż wymaga luz narożny.
     */
    public static final String CLEARANCE_TOO_SMALL = "warning.corner.clearance.too.small";

    /**
     * Strona mechanizmu Magic Corner / Le Mans nie pasuje do strony narożnika.
     */
    public static final String HANDEDNESS_MISMATCH = "warning.corner.handedness.mismatch";

    /**
     * Blaty łączone w narożniku różnią się materiałem, grubością albo kolorem.
     */
    public static final String COUNTERTOP_JOINT_MATERIAL_MISMATCH = "warning.countertop.joint.material.mismatch";

    /**
     * Cięcie 45° przy różnych głębokościach blatów łączonych w narożniku.
     */
    public static final String COUNTERTOP_JOINT_DEPTH_MISMATCH = "warning.countertop.joint.depth.mismatch";

    private CornerIssueCodes() {
    }
}
