package pl.lucki.furniture_api.kitchen.domain.project.corner;

import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.api.dto.request.CornerJointRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerPassThrough;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;

/**
 * Jedyne miejsce fallbacków połączenia blatów w narożniku.
 *
 * <p>Kolejność źródeł typu złącza:</p>
 * <ol>
 *   <li>{@code cornerJoint.type} w konfiguracji blatu ściany B (LEFT/RIGHT) narożnika,</li>
 *   <li>starsza podpowiedź {@code WallConnectionRequest.cornerJointType}: {@code MITER_JOINT} oznaczało łyżwę,
 *   {@code ALUMINUM_STRIP} — listwę,</li>
 *   <li>łyżwa.</li>
 * </ol>
 *
 * <p>Blat przechodzący wynika z {@code cornerJoint.passThrough}; brak albo {@link CornerPassThrough#AUTO} zostawia
 * decyzję regule z układu narożnika.</p>
 *
 * <p>Spójne z frontendem: {@code resolveCornerJointConfig()} w {@code service/corner-layout/corner-joint-config.ts}.</p>
 */
public final class CornerJointConfigResolver {

    private CornerJointConfigResolver() {
    }

    public static CornerJointConfig resolve(
            int wallIndexA,
            int wallIndexB,
            @Nullable ProjectWallRequest wallB,
            @Nullable CountertopJointType legacyHint) {
        CornerJointRequest joint = cornerJointOf(wallB);
        CornerJointType type = joint != null && joint.getType() != null
                ? joint.getType()
                : fromLegacyHint(legacyHint);
        return new CornerJointConfig(type, passThroughWallIndex(joint, wallIndexA, wallIndexB));
    }

    private static CornerJointType fromLegacyHint(@Nullable CountertopJointType legacyHint) {
        return legacyHint == CountertopJointType.ALUMINUM_STRIP
                ? CornerJointType.ALUMINUM_STRIP
                : CornerJointType.LYZWA;
    }

    @Nullable
    private static Integer passThroughWallIndex(@Nullable CornerJointRequest joint, int wallIndexA, int wallIndexB) {
        CornerPassThrough passThrough = joint != null ? joint.getPassThrough() : null;
        if (passThrough == CornerPassThrough.THIS_WALL) {
            return wallIndexB;
        }
        if (passThrough == CornerPassThrough.NEIGHBOR) {
            return wallIndexA;
        }
        return null;
    }

    @Nullable
    private static CornerJointRequest cornerJointOf(@Nullable ProjectWallRequest wall) {
        CountertopRequest countertop = wall != null ? wall.getCountertop() : null;
        return countertop != null ? countertop.getCornerJoint() : null;
    }
}
