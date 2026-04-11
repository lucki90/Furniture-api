package pl.lucki.furniture_api.domain.board.front;

import java.util.List;
import java.util.Objects;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

/**
 * Interface for front board calculation strategies. Implementations define how front boards (doors, drawers) are
 * calculated for different cabinet types.
 */
public interface FrontCalcInterface {

    /**
     * Calculates front boards for a cabinet.
     *
     * @param context the board calculation context containing all necessary data
     * @return list of calculated front boards
     */
    List<BoardDto> calcFronts(BoardCalculationContext context);

    /**
     * Creates a front board and adds it to the result list. This is a convenience method for strategies that need to
     * create multiple fronts.
     *
     * @param boardName       the type of front (e.g., FRONT_NAME, DRAWER)
     * @param cabinetRequest  the cabinet configuration
     * @param resultBoardList the list to add the created board to
     * @param height          the front height in mm (must be positive)
     * @param width           the front width in mm (must be positive)
     * @param priceEntryDto   optional price information (can be null)
     * @return the created board
     * @throws BoardServiceException if validation fails
     */
    default BoardDto addFrontToList(
            BoardNameEnum boardName,
            CabinetRequest cabinetRequest,
            List<BoardDto> resultBoardList,
            int height,
            int width,
            PriceEntryDto priceEntryDto) {

        // Validate parameters
        Objects.requireNonNull(boardName, "frontType cannot be null");
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(resultBoardList, "resultBoardList cannot be null");

        if (height <= 0) {
            throw new BoardServiceException(
                    "ex.front.calculation.error",
                    "Front height must be positive, was: " + height + ", boardName: " + boardName);
        }
        if (width <= 0) {
            throw new BoardServiceException(
                    "ex.front.calculation.error",
                    "Front width must be positive, was: " + width + ", boardName: " + boardName);
        }

        MaterialRequest materialRequest = cabinetRequest.getMaterialRequest();
        if (materialRequest == null) {
            throw new BoardServiceException(
                    "ex.cabinet.materialRequest.required",
                    "MaterialRequest is required for front calculation, boardName: " + boardName);
        }
        if (materialRequest.getFrontMaterial() == null) {
            throw new BoardServiceException(
                    "ex.material.frontMaterial.required",
                    "Front material is required, boardName: " + boardName);
        }

        boolean varnishedFront = cabinetRequest.isVarnishedFront();
        int veneerQuantity = varnishedFront ? 0 : 2;
        String veneerColor = veneerQuantity == 0 ? null : materialRequest.getFrontVeneerColor();

        BoardDto front = BoardDto.builder()
                .quantity(1)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(materialRequest.getFrontBoardThickness())
                .sideX(height)
                .sideY(width)
                .color(materialRequest.getFrontColor())
                .veneerColor(veneerColor)
                .material(materialRequest.getFrontMaterial())
                .varnished(varnishedFront)
                .boardName(boardName.name())
                .build();

        if (priceEntryDto != null) {
            front.setPriceEntry(priceEntryDto);
        }

        resultBoardList.add(front);

        return front;
    }

}
