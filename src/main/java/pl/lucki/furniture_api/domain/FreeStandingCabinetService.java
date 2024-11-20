package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;
import pl.lucki.furniture_api.domain.util.BoardCalculator;
import pl.lucki.furniture_api.domain.util.ComponentNameEnum;
import pl.lucki.furniture_api.domain.util.HingeCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.WREATH_NAME;

@Service
@RequiredArgsConstructor
public class FreeStandingCabinetService {
    /*todo
     * obliczanie szuflad
     * ilosc zawiasów
     * uchwyty meblowe
     * nóżki ? zawieszki?
     * pipcie pod polki
     * ilosc konfirmatów // mimosrodow // ilosc srubek i jakie // kołkow // lameli
     * informacje o dobrych praktykach projektowania
     * potrzebne przyrządy
     * linki do krótkich filmików jak wykonac dana czynnosc
     * koszt szacunkowy
     */
    public CabinetResponse calculateInternal(CabinetRequest cabinetRequest) {
        List<FurnitureBoard> boardList = new ArrayList<>();
        List<FurnitureComponent> componentList = new ArrayList<>();
        calcFurnitureSide(cabinetRequest, boardList);
        calcFurnitureWreath(cabinetRequest, boardList);
        calcFurnitureFront(cabinetRequest, boardList, componentList);
        if (cabinetRequest.isNeedBacks()) {
            calcFurnitureHDF(cabinetRequest, boardList);
        }

        return CabinetResponse.builder()
                .boardList(boardList)
                .componentList(componentList)
                .build();
    }

    private void calcFurnitureHDF(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .sideX(BoardCalculator.calcBackHDF(cabinetRequest.getHeight()))
                .sideY(BoardCalculator.calcBackHDF(cabinetRequest.getWidth()))
                .boardName(HDF_NAME.getName())
                .build();

        boardList.add(board);
    }

    private static void calcFurnitureSide(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .veneerX(1)
                .veneerY(2)
                .sideX(BoardCalculator.calcSideHeight(cabinetRequest.getHeight(), 2))
                .sideY(BoardCalculator.calcSideDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardName(SIDE_NAME.getName())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private static void calcFurnitureWreath(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .veneerY(1)
                .veneerX(0)
                .sideY(BoardCalculator.calcWreathWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                .sideX(BoardCalculator.calcWreathDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardName(WREATH_NAME.getName())
                .build();
        boardList.add(board);
        boardList.add(board);

        for (int i = 0; i < cabinetRequest.getShelfQuantity(); i++) {
            boardList.add(FurnitureBoard.builder()
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(BoardCalculator.calcInternalShelfWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                    .sideX(BoardCalculator.calcInternalShelfDepth(cabinetRequest.getDepth(), cabinetRequest.getMaterialRequest().getFrontBoardThickness(), 1, cabinetRequest.isNeedBacks()))
                    .boardName(SHELF_NAME.getName())
                    .build());
        }
    }

    private static void calcFurnitureFront(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList, List<FurnitureComponent> componentList) {
        FurnitureBoard frontBoard = FurnitureBoard.builder()
                .veneerX(2)
                .veneerY(2)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(BoardCalculator.calcInternalFrontHeight(cabinetRequest.getHeight(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                .sideY(cabinetRequest.isOneFront() ?
                        BoardCalculator.calcInternalSingleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2)
                        : BoardCalculator.calcInternalDoubleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                .boardName(FRONT_NAME.getName())
                .build();

        IntStream.range(0, (cabinetRequest.isOneFront() ? 1 : 2))
                .mapToObj(i -> frontBoard)
                .forEach(resultBordList::add);

        componentList.add(FurnitureComponent.builder()
                .componentName(ComponentNameEnum.HINGE.getName())
                .quantity(IntStream.range(0, (cabinetRequest.isOneFront() ? 1 : 2))
                        .map(i -> HingeCalculator.hingeQuantityCalc(frontBoard.getSideX(), frontBoard.getSideY(),
                                cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                        .sum())
                .build());

    }

}
