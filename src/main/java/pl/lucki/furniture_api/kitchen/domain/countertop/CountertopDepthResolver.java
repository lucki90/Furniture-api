package pl.lucki.furniture_api.kitchen.domain.countertop;

import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.DEFAULT_COUNTERTOP_DEPTH_MM;
import static pl.lucki.furniture_api.kitchen.domain.countertop.CountertopConstants.STANDARD_BASE_CABINET_DEPTH_MM;

import java.util.List;
import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;

/**
 * Głębokość blatu ściany: ręczna z konfiguracji albo największa głębokość szafek z blatem, nie mniejsza niż 600 mm.
 * Wspólna reguła kalkulacji blatu i przycięć przebiegów w narożnikach.
 */
public final class CountertopDepthResolver {

    private CountertopDepthResolver() {
    }

    public static int depthMm(List<ProjectCabinetRequest> cabinets, @Nullable CountertopRequest config) {
        if (config != null && config.getManualDepthMm() != null) {
            return config.getManualDepthMm();
        }
        int maxCabinetDepth = cabinets.stream()
                .filter(KitchenCabinetZoneResolver::requiresCountertop)
                .mapToInt(ProjectCabinetRequest::getDepth)
                .max()
                .orElse(STANDARD_BASE_CABINET_DEPTH_MM);
        return Math.max(DEFAULT_COUNTERTOP_DEPTH_MM, maxCabinetDepth);
    }
}
