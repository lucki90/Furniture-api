package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.drawer.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.drawer.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.dto.FurnitureComponent;
import pl.lucki.furniture_api.domain.util.BoardCalculator;
import pl.lucki.furniture_api.domain.util.ComponentNameEnum;
import pl.lucki.furniture_api.domain.util.FrontTypeEnum;
import pl.lucki.furniture_api.domain.util.HingeCalculator;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.FRONT_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.WREATH_NAME;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.HDF_THICKNESS;

@Service
@RequiredArgsConstructor
public class FreeStandingCabinetService {
    private DrawerCalcInterface drawerCalc;
    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    /*todo
     * uchwyty meblowe
     * nóżki ? zawieszki?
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
        calcFurnitureWreath(cabinetRequest, boardList, componentList);
        if (FrontTypeEnum.OPEN.equals(cabinetRequest.getFrontType())) {//TODO strategia

        } else if (FrontTypeEnum.DRAWER.equals(cabinetRequest.getFrontType())) {
            drawerCalc = new AntaroBlumDrawerCalc();
            drawerCalc.calc(cabinetRequest, boardList, componentList);
        } else {
            calcFurnitureFront(cabinetRequest, boardList, componentList);
        }

        if (cabinetRequest.isNeedBacks()) {
            calcFurnitureHDF(cabinetRequest, boardList);
        }

        Set<FurnitureBoard> boardSet = new HashSet<>();
        for (FurnitureBoard furnitureBoard : boardList) {
            FurnitureBoard mapped = FurnitureBoard.builder().build();
            modelMapper.map(furnitureBoard, mapped);
            mapped.setQuantity(Collections.frequency(boardList, furnitureBoard) * furnitureBoard.getQuantity());
            boardSet.add(mapped);
        }

        Set<FurnitureComponent> componentSet = new HashSet<>();
        componentList.forEach(component -> {
            FurnitureComponent mapped = FurnitureComponent.builder().build();
            modelMapper.map(component, mapped);
            mapped.setQuantity(Collections.frequency(componentList, component) * component.getQuantity());
            componentSet.add(mapped);
        });

        return CabinetResponse.builder()
                .boardList(boardSet)
                .componentList(componentSet)
                .build();
    }

    private void calcFurnitureHDF(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .quantity(1)
                .sideX(BoardCalculator.calcBackHDF(cabinetRequest.getHeight()))
                .sideY(BoardCalculator.calcBackHDF(cabinetRequest.getWidth()))
                .boardThickness(HDF_THICKNESS.getDistance())
                .color("biały")
                .boardName(HDF_NAME.getName())
                .build();

        boardList.add(board);
    }

    private static void calcFurnitureSide(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(2)
                .sideX(BoardCalculator.calcSideHeight(cabinetRequest.getHeight(), 2))
                .sideY(BoardCalculator.calcSideDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardName(SIDE_NAME.getName())
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private static void calcFurnitureWreath(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList, List<FurnitureComponent> componentList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(BoardCalculator.calcWreathWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                .sideX(BoardCalculator.calcWreathDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .boardName(WREATH_NAME.getName())
                .build();
        boardList.add(board);
        boardList.add(board);

        calcFurnitureShelf(cabinetRequest, boardList, componentList);
    }

    private static void calcFurnitureShelf(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList, List<FurnitureComponent> componentList) {
        componentList.add(FurnitureComponent.builder()
                .componentName(ComponentNameEnum.SHELF_SUPPORT.getName())
                .quantity(4 * cabinetRequest.getShelfQuantity())
                .build());

        for (int i = 0; i < cabinetRequest.getShelfQuantity(); i++) {
            FurnitureBoard build = FurnitureBoard.builder()
                    .quantity(1)
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(BoardCalculator.calcInternalShelfWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                    .sideX(BoardCalculator.calcInternalShelfDepth(cabinetRequest.getDepth(), cabinetRequest.getMaterialRequest().getFrontBoardThickness(), 1, cabinetRequest.isNeedBacks()))
                    .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                    .color(cabinetRequest.getMaterialRequest().getBoxColor())
                    .boardName(SHELF_NAME.getName())
                    .build();
            boardList.add(build);
        }
    }

    private static void calcFurnitureFront(CabinetRequest cabinetRequest, List<FurnitureBoard> resultBordList, List<FurnitureComponent> componentList) {
        FurnitureBoard frontBoard = FurnitureBoard.builder()
                .quantity(1)
                .veneerX(2)
                .veneerY(2)
                .boardThickness(cabinetRequest.getMaterialRequest().getFrontBoardThickness())
                .sideX(BoardCalculator.calcInternalFrontHeight(cabinetRequest.getHeight(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                .sideY(FrontTypeEnum.ONE_FRONT.equals(cabinetRequest.getFrontType()) ?
                        BoardCalculator.calcInternalSingleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2) //TODO do poprawki, jak lakierowany, to licz bez oklein
                        : BoardCalculator.calcInternalDoubleFrontWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 2))
                .color(cabinetRequest.getMaterialRequest().getFrontColor())
                .painted(MaterialTypeEnum.MDF.equals(cabinetRequest.getMaterialRequest().getFrontMaterial()))
                .boardName(FRONT_NAME.getName())
                .build();

        IntStream.range(0, (FrontTypeEnum.ONE_FRONT.equals(cabinetRequest.getFrontType()) ? 1 : 2))
                .mapToObj(i -> frontBoard)
                .forEach(resultBordList::add);

        componentList.add(FurnitureComponent.builder()
                .componentName(ComponentNameEnum.HINGE.getName())
                .quantity(IntStream.range(0, (FrontTypeEnum.ONE_FRONT.equals(cabinetRequest.getFrontType()) ? 1 : 2))
                        .map(i -> HingeCalculator.hingeQuantityCalc(frontBoard.getSideX(), frontBoard.getSideY(),
                                cabinetRequest.getMaterialRequest().getFrontBoardThickness(), cabinetRequest.getMaterialRequest().getFrontMaterial()))
                        .sum())
                .build());
    }

}
