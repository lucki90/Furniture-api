package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.ShelfSupportComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerComponent;
import pl.lucki.furniture_api.domain.component.veneer.VeneerModelEnum;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.exception.GeneralFreeStandingCabinetException;
import pl.lucki.furniture_api.domain.front.FrontCalcFactory;
import pl.lucki.furniture_api.domain.jobs.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.util.BoardCalculator;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static pl.lucki.furniture_api.domain.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.util.BoardNameEnum.WREATH_NAME;
import static pl.lucki.furniture_api.domain.util.StandardDimensionsEnum.HDF_THICKNESS;

@Slf4j
@Service
@RequiredArgsConstructor
public class FreeStandingCabinetService {
    private static final ModelMapper modelMapper = createModelMapper();
    private final ScrapedElementFacade scrapedElementFacade;

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    /*todo
     * Dodanie bazy, slownik i zapisywanie cen pobranych przez scraping
     * otwory do wiercenia, puszki, trasowania
     * uchwyty meblowe
     * nóżki ? zawieszki?
     * ilosc konfirmatów // mimosrodow // ilosc srubek i jakie // kołkow // lameli
     * informacje o dobrych praktykach projektowania
     * potrzebne przyrządy
     * linki do krótkich filmików jak wykonac dana czynnosc
     * koszt szacunkowy
     */

    private static final int MIN_HEIGHT = 100;
    private static final int MAX_HEIGHT = 2600;
    private static final int MIN_WIDTH = 100;
    private static final int MAX_WIDTH = 1000;
    private static final int MIN_DEPTH = 100;
    private static final int MAX_DEPTH = 1000;

    private final OptimalCuttingCalculator optimalCuttingCalculator = new OptimalCuttingCalculator();

    public CabinetResponse calculateInternal(CabinetRequest cabinetRequest) {
        validate(cabinetRequest);
        List<FurnitureBoard> boardList = new ArrayList<>();
        List<ComponentDto> componentList = new ArrayList<>();
        List<JobDto> jobList = new ArrayList<>();

        calcFurnitureSide(cabinetRequest, boardList);
        calcFurnitureWreath(cabinetRequest, boardList, componentList);

        FrontCalcFactory.createStrategy(cabinetRequest.getFrontType())
                .calc(cabinetRequest, boardList, componentList, scrapedElementFacade);

        if (cabinetRequest.isNeedBacks()) {//todo jesli hdf to naciecia w płycie? jesli tak to zmieni sie glebokosc plyt i szuflad
            calcFurnitureHDF(cabinetRequest, boardList);
        }

        Set<FurnitureBoard> boardSet = new HashSet<>();
        boardList.stream().filter(board -> boardSet.stream()
                .noneMatch(item -> item.equals(board))).forEach(board -> {
            FurnitureBoard mapped = FurnitureBoard.builder().build();
            modelMapper.map(board, mapped);
            mapped.setQuantity(boardList.stream()
                    .filter(currentBoard -> currentBoard.equals(board))
                    .mapToInt(FurnitureBoard::getQuantity)
                    .sum());
            boardSet.add(mapped);
        });
        //dodanie cen do plyt
        //kategoria jest:thickness a kluczem : color_isVarnished
        boardSet.forEach(board ->
        {
            board.setScrapedElement(scrapedElementFacade.getScrapedElementById(board.getMaterial() + "_" + board.getBoardThickness(), board.getColor() + "_" + board.isVarnished()));
            if (board.getScrapedElement().getPrice() != null) {
                board.setTotalPrice(
                        new BigDecimal(board.getSideX() * board.getSideY()).divide(new BigDecimal(1000000), 6, RoundingMode.HALF_UP)
                                .multiply(new BigDecimal(board.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP));

            }
        });
        // wyliczanie okleiny
        //TODO docelowo kolor -> kolor okleiny - Poprawić czystosc kodu
        Map<String, Double> veneerMap = new HashMap<>();
        boardSet.forEach(board -> {
            String key = board.getColor() + "_" + board.getBoardThickness();
            double veneerLength = (((double) board.getVeneerX() * board.getSideX()) + ((double) board.getVeneerY() * board.getSideY()));
            if (veneerLength != 0) {
                veneerMap.put(key, !veneerMap.containsKey(key) ? veneerLength : veneerMap.get(key) + veneerLength);
            }
        });
        veneerMap.forEach((key, length) ->
                componentList.add(VeneerComponent.builder()
                        .category(ComponentCategoryEnum.VENEER.getKey())
                        .model(VeneerModelEnum.getVeneerModelEnum(key).getName())
                        .quantity(length / 1000d) // wyceny sa w metrach
                        .build()));

        Set<ComponentDto> componentSet = new HashSet<>();
        componentList.stream().filter(component -> componentSet.stream()
                        .noneMatch(item -> item.equals(component)))
                .forEach(component -> {
                    ComponentDto mapped = modelMapper.map(component, ComponentDto.class);
                    mapped.setQuantity(componentList.stream()
                            .filter(currentComponent -> currentComponent.equals(component))
                            .mapToDouble(ComponentDto::getQuantity)
                            .sum());
                    componentSet.add(mapped);
                });
        //dodanie cen do komponentow
        componentSet.forEach(componentDto ->
                {
                    componentDto.setScrapedElement(scrapedElementFacade.getScrapedElementById(componentDto.getCategory(), componentDto.getModel()));
                    if (componentDto.getScrapedElement().getPrice() != null) {
                        componentDto.setTotalPrice(componentDto.getScrapedElement().getPrice().multiply(BigDecimal.valueOf(componentDto.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP));
                    }
                }
        );

        //dodanie ciec do listy prac
        jobList.add(optimalCuttingCalculator.calculateToCuttingDto(boardList));
        // konwersja do setu i sumowanie ilosci
        Set<JobDto> jobSet = new HashSet<>();
        jobList.stream().filter(job -> jobSet.stream()
                        .noneMatch(item -> item.equals(job)))
                .forEach(job -> {
                    JobDto mapped = modelMapper.map(job, JobDto.class);
                    mapped.setQuantity(jobList.stream()
                            .filter(currentComponent -> currentComponent.equals(job))
                            .mapToInt(JobDto::getQuantity)
                            .sum());
                    jobSet.add(mapped);
                });
        //dodanie cen do pracy
        jobSet.forEach(jobDto -> {
                    jobDto.setScrapedElement(scrapedElementFacade.getScrapedElementById(jobDto.getCategory(), jobDto.getType()));
                    if (jobDto.getScrapedElement().getPrice() != null) {
                        jobDto.setTotalPrice(jobDto.getScrapedElement().getPrice().multiply(BigDecimal.valueOf(jobDto.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP));
                    }
                }
        );

        //zliczenie kosztow symarycznych
        BigDecimal boardTotalCost = boardSet.stream().map(FurnitureBoard::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal componentTotalCost = componentSet.stream().map(ComponentDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal jobTotalCost = jobSet.stream().map(JobDto::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal summaryCosts = boardTotalCost.add(componentTotalCost).add(jobTotalCost);
        return CabinetResponse.builder()
                .boardList(boardSet)
                .boardTotalCost(boardTotalCost)
                .componentList(componentSet)
                .componentTotalCost(componentTotalCost)
                .jobsList(jobSet)
                .jobTotalCost(jobTotalCost)
                .summaryCosts(summaryCosts)
                .build();
    }

    private void calcFurnitureHDF(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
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

    private void calcFurnitureSide(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .quantity(1)
                .veneerX(1)
                .veneerY(2)
                .sideX(BoardCalculator.calcSideHeight(cabinetRequest.getHeight(), 2))
                .sideY(BoardCalculator.calcSideDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardName(SIDE_NAME.getKey())
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .build();

        boardList.add(board);
        boardList.add(board);
    }

    private void calcFurnitureWreath(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList, List<ComponentDto> componentList) {
        FurnitureBoard board = FurnitureBoard.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(BoardCalculator.calcWreathWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                .sideX(BoardCalculator.calcWreathDepth(cabinetRequest.getDepth(), 1, cabinetRequest.isNeedBacks()))
                .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                .color(cabinetRequest.getMaterialRequest().getBoxColor())
                .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                .boardName(WREATH_NAME.getKey())
                .build();
        boardList.add(board);
        boardList.add(board);

        calcFurnitureShelf(cabinetRequest, boardList, componentList);
    }

    private void calcFurnitureShelf(CabinetRequest cabinetRequest, List<FurnitureBoard> boardList, List<ComponentDto> componentList) {
        for (int i = 0; i < cabinetRequest.getShelfQuantity(); i++) {
            componentList.add(ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.getKey())
                    .quantity(4)
                    .build());

            FurnitureBoard build = FurnitureBoard.builder()
                    .quantity(1)
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(BoardCalculator.calcInternalShelfWidth(cabinetRequest.getWidth(), cabinetRequest.getMaterialRequest().getBoxBoardThickness(), 0))
                    .sideX(BoardCalculator.calcInternalShelfDepth(cabinetRequest.getDepth(), cabinetRequest.getMaterialRequest().getFrontBoardThickness(), 1, cabinetRequest.isNeedBacks()))
                    .boardThickness(cabinetRequest.getMaterialRequest().getBoxBoardThickness())
                    .color(cabinetRequest.getMaterialRequest().getBoxColor())
                    .material(cabinetRequest.getMaterialRequest().getBoxMaterial().name())
                    .boardName(SHELF_NAME.getKey())
                    .build();
            boardList.add(build);
        }
    }

    private void validate(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getHeight() < MIN_HEIGHT || cabinetRequest.getHeight() > MAX_HEIGHT) {
            String msg = String.format("Cabinet height must be between %s and %s mm|actual=%s", MIN_HEIGHT, MAX_HEIGHT, cabinetRequest.getHeight());
            log.error(msg);
            throw new GeneralFreeStandingCabinetException(msg);
        }
        if (cabinetRequest.getWidth() < MIN_WIDTH || cabinetRequest.getWidth() > MAX_WIDTH) {
            String msg = String.format("Cabinet width must be between %s and %s mm|actual=%s", MIN_WIDTH, MAX_WIDTH, cabinetRequest.getWidth());
            throw new GeneralFreeStandingCabinetException(msg);
        }
        if (cabinetRequest.getDepth() < MIN_DEPTH || cabinetRequest.getDepth() > MAX_DEPTH) {
            String msg = String.format("Cabinet boards depth must be between %s and %s mm|actual=%s", MIN_DEPTH, MAX_DEPTH, cabinetRequest.getHeight());
            throw new GeneralFreeStandingCabinetException(msg);
        }
    }

}
