package pl.lucki.furniture_api.kitchen.domain.project.history;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectExtraCostItem;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Wersja projektu — utrwalony stan encji (pola projektu, ściany z konfiguracją dodatków, szafki z kolumnami i
 * {@code configuration_json}, koszty). Zapisywana jako JSON w {@code kitchen_project_snapshot}; odczyt odtwarza encje
 * i przechodzi przez bieżący mapper odpowiedzi, więc zgodność starszych wersji rozstrzyga to samo miejsce co dla
 * żywych projektów. Ustawienia wyceny (rabat, cena ręczna, notatki) nie są częścią wersji.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectSnapshot(
        int schemaVersion,
        String name,
        String description,
        String clientName,
        String clientPhone,
        String clientEmail,
        Integer plinthHeightMm,
        Integer countertopThicknessMm,
        Integer upperFillerHeightMm,
        Integer roomWidthMm,
        Integer roomDepthMm,
        FrontGrainDirectionEnum frontGrainDirection,
        SideGrainDirectionEnum sideGrainDirection,
        PanelGrainDirectionEnum panelGrainDirection,
        BigDecimal totalCost,
        BigDecimal totalBoardsCost,
        BigDecimal totalComponentsCost,
        BigDecimal totalJobsCost,
        List<ProjectExtraCostItem> extraCostItems,
        List<WallSnapshot> walls) {

    public static final int SCHEMA_VERSION = 1;

    public int cabinetCount() {
        return walls == null ? 0 : walls.stream().mapToInt(wall -> wall.cabinets().size()).sum();
    }

    public int wallCount() {
        return walls == null ? 0 : walls.size();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WallSnapshot(
            WallTypeEnum wallType,
            Integer widthMm,
            Integer heightMm,
            BigDecimal wallCost,
            Integer islandDepthMm,
            IslandAdjacentSideEnum adjacentToWall,
            Boolean leftSidePanelEnabled,
            Boolean rightSidePanelEnabled,
            Boolean backBlendaEnabled,
            String plinthConfigJson,
            String countertopConfigJson,
            List<CabinetSnapshot> cabinets) {

        public WallSnapshot {
            cabinets = cabinets != null ? List.copyOf(cabinets) : List.of();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CabinetSnapshot(
            Integer positionX,
            Integer positionY,
            KitchenCabinetTypeEnum cabinetType,
            Integer widthMm,
            Integer heightMm,
            Integer depthMm,
            String boxMaterialCode,
            Integer boxThicknessMm,
            String boxColorCode,
            String frontMaterialCode,
            Integer frontThicknessMm,
            String frontColorCode,
            String configurationJson,
            String openingType,
            BigDecimal boardsCost,
            BigDecimal componentsCost,
            BigDecimal jobsCost,
            BigDecimal totalCost,
            PositioningMode positioningMode,
            Integer gapFromCountertopMm,
            Integer gapFromAnchorMm,
            Boolean blockUpperAbove,
            Integer gapBeforeMm,
            CabinetSideEnum cabinetSide,
            Integer displayOrder) {

        /** Konfiguracja szafki bez kosztów — do wykrywania zmian treści projektu. */
        public CabinetSnapshot withoutCosts() {
            return new CabinetSnapshot(positionX, positionY, cabinetType, widthMm, heightMm, depthMm,
                    boxMaterialCode, boxThicknessMm, boxColorCode, frontMaterialCode, frontThicknessMm, frontColorCode,
                    configurationJson, openingType, null, null, null, null, positioningMode, gapFromCountertopMm,
                    gapFromAnchorMm, blockUpperAbove, gapBeforeMm, cabinetSide, displayOrder);
        }
    }
}
