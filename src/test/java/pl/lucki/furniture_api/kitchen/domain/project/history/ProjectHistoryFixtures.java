package pl.lucki.furniture_api.kitchen.domain.project.history;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Projekty testowe historii: ściana główna z szafkami o podanych typach (szerokość 600, koszt 100 zł każda).
 */
final class ProjectHistoryFixtures {

    static final long PROJECT_ID = 100L;

    private ProjectHistoryFixtures() {
    }

    static KitchenProjectEntity project(int version, String clientName, KitchenCabinetTypeEnum... cabinetTypes) {
        KitchenWallEntity wall = KitchenWallEntity.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3600)
                .heightMm(2600)
                .build();
        int order = 0;
        for (KitchenCabinetTypeEnum type : cabinetTypes) {
            wall.addCabinetPlacement(cabinet(type, order++));
        }
        KitchenProjectEntity project = KitchenProjectEntity.builder()
                .id(PROJECT_ID)
                .name("Kuchnia testowa")
                .clientName(clientName)
                .version(version)
                .totalCost(BigDecimal.valueOf(100L * cabinetTypes.length))
                .walls(new LinkedHashSet<>())
                .build();
        project.addWall(wall);
        return project;
    }

    static KitchenCabinetPlacementEntity cabinet(KitchenCabinetTypeEnum type, int order) {
        return KitchenCabinetPlacementEntity.builder()
                .cabinetType(type)
                .positionX(order * 600)
                .positionY(0)
                .widthMm(600)
                .heightMm(720)
                .depthMm(500)
                .boxMaterialCode("CHIPBOARD")
                .boxThicknessMm(18)
                .boxColorCode("WHITE")
                .configurationJson("{\"kitchenCabinetType\":\"" + type + "\"}")
                .totalCost(BigDecimal.valueOf(100))
                .displayOrder(order)
                .build();
    }
}
