package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.util.BoardCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.WREATH_NAME;

@Service
@RequiredArgsConstructor
public class FreeStandingCabinetService {

    public CabinetResponse calculateInternal(CabinetRequest cabinetRequest) {
        List<FurnitureBoard> boardList = new ArrayList<>();
        calcFurnitureSide(cabinetRequest, boardList);
        calcFurnitureWreath(cabinetRequest, boardList);
        calcFurnitureFront(cabinetRequest, boardList);

        return CabinetResponse.builder()
                .boardList(boardList)
                .build();
    }

    private static void calcFurnitureSide(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .veneerX(1)
                .veneerY(2)
                .sideX(BoardCalculator.calcSide(cabinetRequest.getHeight(), 2))
                .sideY(BoardCalculator.calcSide(cabinetRequest.getDepth(), 1))
                .boardName(SIDE_NAME.getName())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private static void calcFurnitureWreath(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .veneerY(1)
                .veneerX(0)
                .sideY(BoardCalculator.calcWreathWidth(cabinetRequest.getWidth(), 0))
                .sideX(BoardCalculator.calcWreathDepth(cabinetRequest.getDepth(), 1))
                .boardName(WREATH_NAME.getName())
                .build();
        boardList.add(board);
        boardList.add(board);

        for (int i = 0; i < cabinetRequest.getShelfQuantity(); i++) {
            boardList.add(FurnitureBoard.builder()
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(BoardCalculator.calcInternalShelfWidth(cabinetRequest.getWidth(), 0))
                    .sideX(BoardCalculator.calcInternalShelfDepth(cabinetRequest.getDepth(), 1))
                    .boardName(SHELF_NAME.getName())
                    .build());
        }
    }

    private static void calcFurnitureFront(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList) {
        FurnitureBoard frontBoard = FurnitureBoard.builder()
                .veneerX(2)
                .veneerY(2)
                .sideX(BoardCalculator.calcInternalFrontHeight(cabinetRequest.getHeight(), 2))
                .sideY(cabinetRequest.isOneFront() ?
                        BoardCalculator.calcInternalSingleFrontWidth(cabinetRequest.getWidth(), 2)
                        : BoardCalculator.calcInternalDoubleFrontWidth(cabinetRequest.getWidth(), 2))
                .boardName(FRONT_NAME.getName())
                .build();

        IntStream.range(0, (cabinetRequest.isOneFront() ? 1 : 2))
                .mapToObj(i -> frontBoard)
                .forEach(resultBordList::add);

    }

}
