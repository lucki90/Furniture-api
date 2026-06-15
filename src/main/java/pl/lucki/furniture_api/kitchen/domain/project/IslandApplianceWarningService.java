package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@Service
public class IslandApplianceWarningService {

    public List<String> collectWarnings(ProjectWallRequest wallRequest) {
        if (wallRequest == null || wallRequest.getWallType() != WallTypeEnum.ISLAND
                || wallRequest.getCabinets() == null) {
            return List.of();
        }

        Set<String> warnings = new LinkedHashSet<>();
        for (ProjectCabinetRequest cabinet : wallRequest.getCabinets()) {
            KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
            if (type == null) {
                continue;
            }
            if (type == KitchenCabinetTypeEnum.BASE_SINK) {
                warnings.add("warning.island.sink.plumbing");
            }
            if (type == KitchenCabinetTypeEnum.BASE_COOKTOP) {
                warnings.add("warning.island.cooktop.hood");
            }
            if (type == KitchenCabinetTypeEnum.BASE_DISHWASHER) {
                warnings.add("warning.island.dishwasher.plumbing");
            }
        }
        return List.copyOf(warnings);
    }
}
