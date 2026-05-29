package pl.lucki.furniture_api.domain.board.structure;

import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Orchestrator for cabinet structural board calculations. Delegates to specialized calculators for each structural part
 * (sides, wreaths, shelves, back panel).
 *
 * <p>This class follows the Single Responsibility Principle by delegating
 * specific calculations to dedicated calculator classes:</p>
 * <ul>
 *   <li>{@link SideCalculator} - for side boards</li>
 *   <li>{@link WreathCalculator} - for wreath boards (top/bottom)</li>
 *   <li>{@link ShelfCalculator} - for shelf boards and supports</li>
 *   <li>{@link SegmentCalculator} - for segmented cabinets (dividers, segment shelves)</li>
 *   <li>{@link BackPanelCalculator} - for HDF back panel(s)</li>
 *   <li>{@link CornerPanelCalculator} - for corner structural panel (L-shaped corner cabinets only)</li>
 *   <li>{@link HoodScreenCalculator} - for internal hood screen panel (UPPER_HOOD only)</li>
 *   <li>{@link CargoStripCalculator} - for dedicated cargo top strips (BASE_CARGO only)</li>
 *   <li>{@link PantryPassagePlinthCalculator} - for attached plinth boards on PANTRY_PASSAGE doors</li>
 *   <li>{@link OvenTrayCalculator} - for BASE_OVEN low drawer tray boards</li>
 *   <li>{@link OvenApronCalculator} - for BASE_OVEN optional apron panel</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CabinetStructureCalculator {

    private final SideCalculator sideCalculator;
    private final WreathCalculator wreathCalculator;
    private final ShelfCalculator shelfCalculator;
    private final SegmentCalculator segmentCalculator;
    private final BackPanelCalculator backPanelCalculator;
    private final CornerPanelCalculator cornerPanelCalculator;
    private final HoodScreenCalculator hoodScreenCalculator;
    private final CargoStripCalculator cargoStripCalculator;
    private final PantryPassagePlinthCalculator pantryPassagePlinthCalculator;
    private final OvenTrayCalculator ovenTrayCalculator;
    private final OvenApronCalculator ovenApronCalculator;
    private final BlindCornerFillerCalculator blindCornerFillerCalculator;

    /**
     * Calculates all structural boards for a cabinet using the calculation context.
     *
     * @param context the board calculation context containing all necessary data
     * @throws BoardServiceException if required data is missing
     */
    public void calculateStructure(BoardCalculationContext context) {
        Objects.requireNonNull(context, "BoardCalculationContext cannot be null");

        CabinetRequest cabinetRequest = context.cabinetRequest();
        validateMaterialRequest(cabinetRequest);

        log.info("Obliczam strukturę szafki typu {}.", cabinetRequest.getCabinetType());

        sideCalculator.calculate(context);
        wreathCalculator.calculate(context);
        cargoStripCalculator.calculate(context);
        pantryPassagePlinthCalculator.calculate(context);

        // Use SegmentCalculator for segmented cabinets, ShelfCalculator for standard cabinets
        if (SegmentCalculator.hasSegments(cabinetRequest)) {
            segmentCalculator.calculate(context);
        } else {
            shelfCalculator.calculate(context);
        }

        backPanelCalculator.calculate(context);
        cornerPanelCalculator.calculate(context);
        blindCornerFillerCalculator.calculate(context);
        hoodScreenCalculator.calculate(context);
        ovenTrayCalculator.calculate(context);
        ovenApronCalculator.calculate(context);
    }

    /**
     * Validates that MaterialRequest and BoxMaterial are present.
     *
     * @param cabinetRequest the cabinet request to validate
     * @throws BoardServiceException if MaterialRequest or BoxMaterial is null
     */
    private void validateMaterialRequest(CabinetRequest cabinetRequest) {
        MaterialRequest m = cabinetRequest.getMaterialRequest();
        if (m == null) {
            throw new BoardServiceException(
                    "ex.cabinet.materialRequest.required",
                    "MaterialRequest is required for structure calculation, cabinetType: "
                            + cabinetRequest.getCabinetType());
        }
        if (m.getBoxMaterial() == null) {
            throw new BoardServiceException(
                    "ex.material.boxMaterial.required",
                    "Box material is required for structure calculation, cabinetType: "
                            + cabinetRequest.getCabinetType());
        }
    }
}
