package pl.lucki.furniture_api.domain.board;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.front.FrontCalcFactory;
import pl.lucki.furniture_api.domain.board.util.BoardCalculator;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportModelEnum;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.WREATH_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;

@Service
@RequiredArgsConstructor
public class BoardService {
    private static final ModelMapper modelMapper = createModelMapper();
    private static final String DASH = "_";

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    public Set<BoardDto> getAllBoards(CabinetRequest cabinetRequest, List<ComponentDto> componentList, ScrapedElementFacade scrapedElementFacade) {
        List<BoardDto> boardList = new ArrayList<>();
        calcFurnitureSide(cabinetRequest, boardList);
        calcFurnitureWreath(cabinetRequest, boardList, componentList);
        getFactoryAndCalcFront(cabinetRequest, boardList, componentList, scrapedElementFacade);
        if (cabinetRequest.isNeedBacks()) {//todo jesli hdf to naciecia w płycie? jesli tak to zmieni sie glebokosc plyt i szuflad - wzdłuż 10 cm wycięcia (znaezc wycene uslugi)
            calcFurnitureHDF(cabinetRequest, boardList);
        }
        Set<BoardDto> boardSet = sumDuplicatesAndCastToSet(boardList);
        assignPriceInfoToBoards(boardSet, scrapedElementFacade);
        return boardSet;
    }

    /**
     * dodanie cen do plyt
     * kategoria jest:thickness a kluczem : color_isVarnished
     *
     * @param boardSet             - set plyt
     * @param scrapedElementFacade - serwis do pobierania cen
     */
    private void assignPriceInfoToBoards(Set<BoardDto> boardSet, ScrapedElementFacade scrapedElementFacade) {
        boardSet.forEach(board ->
        {
            board.setScrapedElement(scrapedElementFacade.getScrapedElementById(board.getMaterial() + DASH + board.getBoardThickness(), board.getColor() + DASH + board.isVarnished()));
            if (board.getScrapedElement().getPrice() != null) {
                board.setTotalPrice(BigDecimal.valueOf(board.getSideX()).divide(new BigDecimal(1000), 3, RoundingMode.HALF_UP)
                                .multiply(BigDecimal.valueOf(board.getSideY()).divide(new BigDecimal(1000), 3, RoundingMode.HALF_UP))
                                .multiply(new BigDecimal(board.getQuantity()))
                                .multiply(board.getScrapedElement().getPrice())
                                .setScale(2, RoundingMode.HALF_UP));

            }
        });
    }

    private Set<BoardDto> sumDuplicatesAndCastToSet(List<BoardDto> boardList) {
        Set<BoardDto> boardSet = new TreeSet<>();
        boardList.stream().filter(board -> boardSet.stream()
                .noneMatch(item -> item.equals(board))).forEach(board -> {
            BoardDto mapped = BoardDto.builder().build();
            modelMapper.map(board, mapped);
            mapped.setQuantity(boardList.stream()
                    .filter(currentBoard -> currentBoard.equals(board))
                    .mapToInt(BoardDto::getQuantity)
                    .sum());
            boardSet.add(mapped);
        });
        return boardSet;
    }

    private void getFactoryAndCalcFront(CabinetRequest cabinetRequest,
                                        List<BoardDto> boardList,
                                        List<ComponentDto> componentList,
                                        ScrapedElementFacade scrapedElementFacade) {
        FrontCalcFactory.createStrategy(cabinetRequest.getFrontType())
                .calc(cabinetRequest, boardList, componentList, scrapedElementFacade);
    }


    private void calcFurnitureHDF(CabinetRequest cabinetRequest, List<BoardDto> boardList) {
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .sideX(BoardCalculator.calcBackHDF(cabinetRequest.getHeight()))
                .sideY(BoardCalculator.calcBackHDF(cabinetRequest.getWidth()))
                .boardThickness(HDF_THICKNESS.getDistance())
                .color("white")
                .material(MaterialTypeEnum.HDF.name())
                .boardName(HDF_NAME.getKey())
                .build();

        boardList.add(board);
    }

    private void calcFurnitureSide(CabinetRequest cabinetRequest, List<BoardDto> boardList) {
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(2)
                .sideX(BoardCalculator.calcSideHeight(cabinetRequest.getHeight(), 2))
                .sideY(BoardCalculator.calcSideDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardName(SIDE_NAME.getKey())
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private void calcFurnitureWreath(CabinetRequest cabinetRequest, List<BoardDto> boardList, List<ComponentDto> componentList) {
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(BoardCalculator.calcWreathWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                .sideX(BoardCalculator.calcWreathDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .boardName(WREATH_NAME.getKey())
                .build();
        boardList.add(board);
        boardList.add(board);

        calcFurnitureShelf(cabinetRequest, boardList, componentList);
    }

    private void calcFurnitureShelf(CabinetRequest cabinetRequest, List<BoardDto> boardList, List<ComponentDto> componentList) {
        for (int i = 0; i < cabinetRequest.getShelfQuantity(); i++) {
            componentList.add(ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.getKey())
                    .model(ShelfSupportModelEnum.STANDARD.getName())
                    .quantity(4)
                    .build());

            BoardDto build = BoardDto.builder()
                    .quantity(1)
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(BoardCalculator.calcInternalShelfWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                    .sideX(BoardCalculator.calcInternalShelfDepth(cabinetRequest.getDepth(), cabinetRequest.getMaterialRequest().getFrontBoardThickness(), 1, cabinetRequest.isNeedBacks()))
                    .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                    .color(cabinetRequest.getMaterialRequest().getBoxColor())
                    .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                    .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                    .boardName(SHELF_NAME.getKey())
                    .build();
            boardList.add(build);
        }
    }

}
