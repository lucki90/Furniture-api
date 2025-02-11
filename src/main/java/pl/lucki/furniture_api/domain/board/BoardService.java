package pl.lucki.furniture_api.domain.board;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalcFactory;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.front.FrontCalcFactory;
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
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.TOP_WREATH_NAME;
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
        BoardCalculatorInterface boardCalculator = BoardCalcFactory.getCalculator(cabinetRequest.getCabinetType());

        calcFurnitureSide(cabinetRequest, boardList, boardCalculator);
        calcFurnitureWreath(cabinetRequest, boardList, componentList, boardCalculator);
        getFactoryAndCalcFront(cabinetRequest, boardList, componentList, scrapedElementFacade, boardCalculator);
        if (cabinetRequest.isNeedBacks()) {
            calcFurnitureHDF(cabinetRequest, boardList, boardCalculator);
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
    public void assignPriceInfoToBoards(Set<BoardDto> boardSet, ScrapedElementFacade scrapedElementFacade) {
        boardSet.forEach(board ->
        {
            board.setScrapedElement(scrapedElementFacade.getScrapedElementById(board.getMaterial() + DASH + board.getBoardThickness(), board.getColor() + DASH + board.isVarnished()));
            if (board.getScrapedElement().getPrice() != null) {
                board.setTotalPrice(BigDecimal.valueOf(board.getSideX()).divide(new BigDecimal(1000), 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(board.getSideY()).divide(new BigDecimal(1000), 2, RoundingMode.HALF_UP))
                        .multiply(new BigDecimal(board.getQuantity()))
                        .multiply(board.getScrapedElement().getPrice())
                        .setScale(2, RoundingMode.HALF_UP));

            }
        });
    }

    public Set<BoardDto> sumDuplicatesAndCastToSet(List<BoardDto> boardList) {
        Set<BoardDto> existsBoards = new TreeSet<>();
        handleDuplicates(boardList, existsBoards);
        return existsBoards;
    }

    public Set<BoardDto> sumDuplicates(Collection<BoardDto> newBoards, Set<BoardDto> existsBoards) {
        handleDuplicates(newBoards, existsBoards);
        return existsBoards;
    }

    private static void handleDuplicates(Collection<BoardDto> newBoards, Set<BoardDto> existsBoards) {
        for (BoardDto newBoard : newBoards) {
            // Szukamy czy w existsBoards już istnieje taki sam element
            Optional<BoardDto> existingBoard = existsBoards.stream()
                    .filter(item -> item.equals(newBoard))
                    .findFirst();

            if (existingBoard.isPresent()) {
                // Jeśli istnieje, zwiększamy quantity
                existingBoard.get().setQuantity(existingBoard.get().getQuantity() + newBoard.getQuantity());
            } else {
                // Jeśli nie istnieje, dodajemy nowy element
                existsBoards.add(newBoard.copy());
            }
        }
    }

    private void getFactoryAndCalcFront(CabinetRequest cabinetRequest,
                                        List<BoardDto> boardList,
                                        List<ComponentDto> componentList,
                                        ScrapedElementFacade scrapedElementFacade,
                                        BoardCalculatorInterface boardCalculator) {
        FrontCalcFactory.createStrategy(cabinetRequest.getFrontType())
                .calc(cabinetRequest, boardList, componentList, scrapedElementFacade, boardCalculator);
    }


    private void calcFurnitureHDF(CabinetRequest cabinetRequest, List<BoardDto> boardList, BoardCalculatorInterface boardCalculator) {
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .sideX(boardCalculator.backHeightHDF(cabinetRequest))
                .sideY(boardCalculator.backWidthHDF(cabinetRequest))
                .boardThickness(HDF_THICKNESS.getDistance())
                .color("white")
                .material(MaterialTypeEnum.HDF.name())
                .boardName(HDF_NAME.getKey())
                .build();

        boardList.add(board);
    }

    public void calcFurnitureSide(CabinetRequest cabinetRequest, List<BoardDto> boardList, BoardCalculatorInterface boardCalculator) {
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(2)
                .sideX(boardCalculator.sideHeight(cabinetRequest))
                .sideY(boardCalculator.sideDepth(cabinetRequest))
                .boardName(SIDE_NAME.getKey())
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private void calcFurnitureWreath(CabinetRequest cabinetRequest, List<BoardDto> boardList, List<ComponentDto> componentList, BoardCalculatorInterface boardCalculator) {
        BoardDto wreath = BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(boardCalculator.wreathWidth(cabinetRequest))
                .sideX(boardCalculator.wreathDepth(cabinetRequest))
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .boardName(WREATH_NAME.getKey())
                .build();
        boardList.add(wreath);

        if (cabinetRequest.isCoveredWithCounterTop()) {
            BoardDto topWreath = BoardDto.builder()
                    .quantity(2)
                    .veneerY(2)
                    .veneerX(0)
                    .sideY(boardCalculator.wreathWidth(cabinetRequest))
                    .sideX(80)
                    .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                    .color(cabinetRequest.getMaterialRequest().getBoxColor())
                    .veneerColor(cabinetRequest.getMaterialRequest().getBoxVeneerColor())
                    .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                    .boardName(TOP_WREATH_NAME.getKey())
                    .build();
            boardList.add(topWreath);
        } else {
            boardList.add(wreath);
        }

        calcFurnitureShelf(cabinetRequest, boardList, componentList, boardCalculator);
    }

    private void calcFurnitureShelf(CabinetRequest cabinetRequest, List<BoardDto> boardList, List<ComponentDto> componentList, BoardCalculatorInterface boardCalculator) {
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
                    .sideY(boardCalculator.shelfWidth(cabinetRequest))
                    .sideX(boardCalculator.shelfDepth(cabinetRequest))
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
