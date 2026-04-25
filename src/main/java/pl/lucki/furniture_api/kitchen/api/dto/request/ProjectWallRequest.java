package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Request dla pojedynczej ściany w projekcie kuchni. Zawiera typ ściany, wymiary, szafki oraz konfigurację blatu i
 * cokołu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectWallRequest {

    @NotNull(message = "ex.wall.type.required")
    private WallTypeEnum wallType;

    @Min(value = 500, message = "ex.wall.width.min")
    @Max(value = 10000, message = "ex.wall.width.max")
    private int widthMm;

    /**
     * Wysokość ściany / wzniesienie wyspy (mm). Bean Validation tylko hard-bound (min 600 mm),
     * bo dla wyspy {@link WallTypeEnum#ISLAND} sensowna wartość to ~850–1100 mm,
     * a dla ścian zabudowy 1500–3500 mm. Pełna walidacja zależna od typu ściany jest w
     * {@code PlacementValidator.validateForWall(ProjectWallRequest)}.
     */
    @Min(value = 600, message = "ex.wall.height.min")
    @Max(value = 3500, message = "ex.wall.height.max")
    private int heightMm;

    @Valid
    private List<ProjectCabinetRequest> cabinets;

    /**
     * Konfiguracja blatu dla tej ściany. Jeśli null - używane są wartości domyślne (blat włączony, laminat 38mm).
     */
    @Valid
    private CountertopRequest countertop;

    /**
     * Konfiguracja cokołu dla tej ściany. Jeśli null - używane są wartości domyślne (cokół włączony, nóżki 100mm).
     */
    @Valid
    private PlinthRequest plinth;

    /**
     * Lista blend (paneli wypełniających) dla tej ściany. Blendy są dodawane ręcznie przez użytkownika.
     */
    @Valid
    private List<FillerPanelRequest> fillerPanels;

    // ============ Wyspa (tylko gdy wallType == ISLAND) ============

    /**
     * Głębokość wyspy w mm (wymiar prostopadły do {@code widthMm}). Tylko dla {@link WallTypeEnum#ISLAND}.
     * Dla 1-stronnej wyspy min 600mm, dla 2-stronnej (szafki FRONT+BACK) min 900mm — walidowane
     * w {@code PlacementValidator.validateIslandLayout}. Null dla innych typów ścian.
     */
    @Min(value = 600, message = "ex.island.depth.min")
    @Max(value = 1500, message = "ex.island.depth.max")
    private Integer islandDepthMm;

    /**
     * Strona wyspy przylegająca do ściany (peninsula). Null/NONE = wyspa wolnostojąca. Na wskazanym boku
     * pomijany jest cokół, overhang blatu, panel boczny i walidacja clearance. Tylko dla ISLAND.
     */
    private IslandAdjacentSideEnum adjacentToWall;

    /**
     * Czy lewy bok wyspy ma panel boczny (SIDE_PLATE_TO_FLOOR). Gdy true — cokół omija lewy bok.
     * Ignorowane gdy {@code adjacentToWall == LEFT}. Tylko dla ISLAND.
     */
    private Boolean leftSidePanelEnabled;

    /**
     * Czy prawy bok wyspy ma panel boczny (SIDE_PLATE_TO_FLOOR). Gdy true — cokół omija prawy bok.
     * Ignorowane gdy {@code adjacentToWall == RIGHT}. Tylko dla ISLAND.
     */
    private Boolean rightSidePanelEnabled;

    /**
     * Czy tylna strona 1-stronnej wyspy ma dekoracyjną blendę (widoczne plecy). Ignorowane gdy
     * wyspa jest 2-stronna (szafki BACK obecne) lub {@code adjacentToWall == BACK}. Tylko dla ISLAND.
     */
    private Boolean backBlendaEnabled;
}
