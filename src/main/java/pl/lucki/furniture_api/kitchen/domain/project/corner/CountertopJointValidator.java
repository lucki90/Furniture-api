package pl.lucki.furniture_api.kitchen.domain.project.corner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopDepthResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrims.CornerCountertopJoint;

/**
 * Ostrzeżenia połączeń blatów w narożnikach, w których blaty się łączą ({@link CornerRunTrims#countertopJoints()}):
 * <ul>
 *   <li>{@link CornerIssueCodes#COUNTERTOP_JOINT_MATERIAL_MISMATCH} — blaty różnią się materiałem, grubością albo
 *   kolorem,</li>
 *   <li>{@link CornerIssueCodes#COUNTERTOP_JOINT_DEPTH_MISMATCH} — cięcie 45° przy różnych głębokościach blatów
 *   (przekątna nie wypada w narożniku frontów).</li>
 * </ul>
 *
 * <p>Ostrzeżenia nie blokują kalkulacji. Spójne z frontendem: {@code detectCountertopJointIssues()} w
 * {@code service/corner-layout/countertop-joint-issues.ts}.</p>
 */
public final class CountertopJointValidator {

    private static final CountertopRequest DEFAULT_COUNTERTOP = CountertopRequest.builder().build();

    private CountertopJointValidator() {
    }

    public static List<LayoutWarningResponse> validate(List<ProjectWallRequest> walls, CornerRunTrims runTrims) {
        List<LayoutWarningResponse> warnings = new ArrayList<>();
        for (CornerCountertopJoint joint : runTrims.countertopJoints()) {
            ProjectWallRequest wallA = walls.get(joint.corner().wallIndexA());
            ProjectWallRequest wallB = walls.get(joint.corner().wallIndexB());
            CountertopRequest countertopA = countertopOf(wallA);
            CountertopRequest countertopB = countertopOf(wallB);
            if (!sameMaterial(countertopA, countertopB)) {
                warnings.add(warning(CornerIssueCodes.COUNTERTOP_JOINT_MATERIAL_MISMATCH, Map.of(
                        "wallType1", wallA.getWallType().name(),
                        "wallType2", wallB.getWallType().name())));
            }
            int depthA = CountertopDepthResolver.depthMm(cabinets(wallA), countertopA);
            int depthB = CountertopDepthResolver.depthMm(cabinets(wallB), countertopB);
            if (joint.corner().joint().type() == CornerJointType.MITER_45 && depthA != depthB) {
                warnings.add(warning(CornerIssueCodes.COUNTERTOP_JOINT_DEPTH_MISMATCH, Map.of(
                        "wallType1", wallA.getWallType().name(),
                        "depthMm1", String.valueOf(depthA),
                        "wallType2", wallB.getWallType().name(),
                        "depthMm2", String.valueOf(depthB))));
            }
        }
        return warnings;
    }

    private static boolean sameMaterial(CountertopRequest a, CountertopRequest b) {
        return a.getMaterialType() == b.getMaterialType()
                && a.getThicknessMm() == b.getThicknessMm()
                && Objects.equals(a.getColorCode(), b.getColorCode());
    }

    private static LayoutWarningResponse warning(String code, Map<String, String> arguments) {
        return LayoutWarningResponse.builder().code(code).arguments(arguments).build();
    }

    private static CountertopRequest countertopOf(ProjectWallRequest wall) {
        CountertopRequest countertop = wall.getCountertop();
        return countertop != null ? countertop : DEFAULT_COUNTERTOP;
    }

    private static List<ProjectCabinetRequest> cabinets(@Nullable ProjectWallRequest wall) {
        return wall != null && wall.getCabinets() != null ? wall.getCabinets() : List.of();
    }
}
