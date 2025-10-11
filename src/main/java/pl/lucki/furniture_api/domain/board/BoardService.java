package pl.lucki.furniture_api.domain.board;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalcFactory;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcFactory;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportModelEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.MaterialRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SHELF_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.TOP_WREATH_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.WREATH_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoardService {

    private static final String DASH = "_";
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);
    private static final BigDecimal MILLION = BigDecimal.valueOf(1_000_000); // mm^2 -> m^2
    private static final String DEFAULT_HDF_COLOR = "white";
    private static final int TOP_WREATH_SIDE_X_MM = 80;

    // Klucz cache jako rekord (immutowalny, z poprawnym equals/hashCode)
    private static record PriceKey(String category, String key) {
        static PriceKey of(BoardDto b) {
            String category = b.getMaterial() + DASH + b.getBoardThickness();
            String key = b.getColor() + DASH + b.isVarnished();
            return new PriceKey(category, key);
        }
    }

    public Set<BoardDto> getAllBoards(CabinetRequest cabinetRequest,
                                      List<ComponentDto> componentList,
                                      ScrapedElementFacade scrapedElementFacade) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(componentList, "componentList cannot be null");
        Objects.requireNonNull(scrapedElementFacade, "scrapedElementFacade cannot be null");
        validateRequest(cabinetRequest);

        try {
            log.info("Rozpoczynam generowanie płyt dla szafki: {}", cabinetRequest);
            BoardCalculatorInterface calculator = BoardCalcFactory.getCalculator(cabinetRequest.getCabinetType());
            List<BoardDto> boards = new ArrayList<>();

            calcFurnitureSide(cabinetRequest, boards, calculator);
            calcFurnitureWreath(cabinetRequest, boards, componentList, calculator);
            calculateFront(cabinetRequest, boards, componentList, scrapedElementFacade, calculator);
            if (cabinetRequest.isNeedBacks()) {
                calcFurnitureHDF(cabinetRequest, boards, calculator);
            }

            Set<BoardDto> merged = mergeDuplicates(boards);
            assignPriceInfoToBoards(merged, scrapedElementFacade);
            log.info("Wygenerowano {} płyt.", merged.size());
            return Set.copyOf(merged);
        } catch (BoardServiceException e) {
            throw e;
        } catch (RuntimeException e) {
            throw logAndWrap("Błąd podczas generowania płyt", e);
        }
    }

    public void assignPriceInfoToBoards(Set<BoardDto> boardSet,
                                        ScrapedElementFacade scrapedElementFacade) {
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(scrapedElementFacade, "scrapedElementFacade cannot be null");
        if (boardSet.isEmpty()) {
            return;
        }

        Map<PriceKey, ScrapedElementDto> cache = new ConcurrentHashMap<>(Math.max(16, boardSet.size()));

        for (BoardDto board : boardSet) {
            try {
                PriceKey pk = PriceKey.of(board);

                ScrapedElementDto scraped = cache.computeIfAbsent(
                        pk, k -> scrapedElementFacade.getScrapedElementById(k.category(), k.key())
                );

                board.setScrapedElement(scraped);

                if (scraped != null && scraped.getPrice() != null) {
                    BigDecimal areaM2 = computeAreaM2(board.getSideX(), board.getSideY());
                    BigDecimal total = areaM2
                            .multiply(BigDecimal.valueOf(board.getQuantity()))
                            .multiply(scraped.getPrice())
                            .setScale(2, RoundingMode.HALF_UP);
                    board.setTotalPrice(total);
                }
            } catch (Exception ex) {
                log.warn("Nie udało się przypisać ceny do płyty '{}': {}", board.getBoardName(), ex.getMessage());
            }
        }
    }

    public Set<BoardDto> sumDuplicatesAndCastToSet(List<BoardDto> boardList) {
        Objects.requireNonNull(boardList, "boardList cannot be null");
        return mergeDuplicates(boardList);
    }

    public Set<BoardDto> sumDuplicates(Collection<BoardDto> newBoards, Set<BoardDto> existing) {
        Objects.requireNonNull(newBoards, "newBoards cannot be null");
        Objects.requireNonNull(existing, "existing cannot be null");
        List<BoardDto> all = new ArrayList<>(existing.size() + newBoards.size());
        all.addAll(existing);
        all.addAll(newBoards);
        Set<BoardDto> merged = mergeDuplicates(all);
        existing.clear();
        existing.addAll(merged);
        log.debug("Zsumowano duplikaty płyt, wynikowy rozmiar: {}", existing.size());
        return existing;
    }

    private Set<BoardDto> mergeDuplicates(Collection<BoardDto> boards) {
        Map<BoardDto, BoardDto> map = new HashMap<>();
        for (BoardDto b : boards) {
            BoardDto existing = map.get(b);
            if (existing == null) {
                map.put(b, b.copy());
            } else {
                existing.setQuantity(existing.getQuantity() + b.getQuantity());
            }
        }
        return new TreeSet<>(map.values());
    }

    private void calculateFront(CabinetRequest cabinetRequest,
                                List<BoardDto> boardList,
                                List<ComponentDto> componentList,
                                ScrapedElementFacade scrapedElementFacade,
                                BoardCalculatorInterface calculator) {
        FrontCalcFactory.createStrategy(cabinetRequest.getFrontType())
                .calc(cabinetRequest, boardList, componentList, scrapedElementFacade, calculator);
    }

    private void calcFurnitureHDF(CabinetRequest cabinetRequest,
                                  List<BoardDto> boardList,
                                  BoardCalculatorInterface calculator) {
        boardList.add(BoardDto.builder()
                .quantity(1)
                .sideX(calculator.backHeightHDF(cabinetRequest))
                .sideY(calculator.backWidthHDF(cabinetRequest))
                .boardThickness(HDF_THICKNESS.getDistance())
                .color(DEFAULT_HDF_COLOR)
                .material(MaterialTypeEnum.HDF.name())
                .boardName(HDF_NAME.getKey())
                .build());
    }

    public void calcFurnitureSide(CabinetRequest cabinetRequest,
                                  List<BoardDto> boardList,
                                  BoardCalculatorInterface calculator) {
        MaterialRequest m = materialReq(cabinetRequest);
        boardList.add(BoardDto.builder()
                .quantity(2)
                .veneerX(1)
                .veneerY(2)
                .sideX(calculator.sideHeight(cabinetRequest))
                .sideY(calculator.sideDepth(cabinetRequest))
                .boardName(SIDE_NAME.getKey())
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial().name())
                .build());
    }

    private void calcFurnitureWreath(CabinetRequest cabinetRequest,
                                     List<BoardDto> boardList,
                                     List<ComponentDto> componentList,
                                     BoardCalculatorInterface calculator) {
        if (cabinetRequest.isCoveredWithCounterTop()) {
            addStandardWreath(cabinetRequest, boardList, calculator, 1);
            addTopWreaths(cabinetRequest, boardList, calculator);
        } else {
            addStandardWreath(cabinetRequest, boardList, calculator, 2);
        }
        calcFurnitureShelf(cabinetRequest, boardList, componentList, calculator);
    }

    private void addTopWreaths(CabinetRequest cabinetRequest,
                               List<BoardDto> boardList,
                               BoardCalculatorInterface calculator) {
        MaterialRequest m = materialReq(cabinetRequest);
        boardList.add(BoardDto.builder()
                .quantity(2)
                .veneerY(2)
                .veneerX(0)
                .sideY(calculator.wreathWidth(cabinetRequest))
                .sideX(TOP_WREATH_SIDE_X_MM)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial().name())
                .boardName(TOP_WREATH_NAME.getKey())
                .build());
    }

    private void addStandardWreath(CabinetRequest cabinetRequest,
                                   List<BoardDto> boardList,
                                   BoardCalculatorInterface calculator,
                                   int quantity) {
        MaterialRequest m = materialReq(cabinetRequest);
        boardList.add(BoardDto.builder()
                .quantity(quantity)
                .veneerY(1)
                .veneerX(0)
                .sideY(calculator.wreathWidth(cabinetRequest))
                .sideX(calculator.wreathDepth(cabinetRequest))
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial().name())
                .boardName(WREATH_NAME.getKey())
                .build());
    }

    private void calcFurnitureShelf(CabinetRequest cabinetRequest,
                                    List<BoardDto> boardList,
                                    List<ComponentDto> componentList,
                                    BoardCalculatorInterface calculator) {
        int shelfQuantity = cabinetRequest.getShelfQuantity();
        if (shelfQuantity <= 0) {
            return;
        }
        componentList.add(ShelfSupportComponent.builder()
                .category(ComponentCategoryEnum.SHELF_SUPPORT.getKey())
                .model(ShelfSupportModelEnum.STANDARD.getName())
                .quantity(shelfQuantity * 4)
                .build());

        MaterialRequest m = materialReq(cabinetRequest);
        int shelfWidth = calculator.shelfWidth(cabinetRequest);
        int shelfDepth = calculator.shelfDepth(cabinetRequest);

        for (int i = 0; i < shelfQuantity; i++) {
            boardList.add(BoardDto.builder()
                    .quantity(1)
                    .veneerY(1)
                    .veneerX(0)
                    .sideY(shelfWidth)
                    .sideX(shelfDepth)
                    .boardThickness(m.getBoxBoardThickness())
                    .color(m.getBoxColor())
                    .veneerColor(m.getBoxVeneerColor())
                    .material(m.getBoxMaterial().name())
                    .boardName(SHELF_NAME.getKey())
                    .build());
        }
    }

    private BigDecimal computeAreaM2(int sideXmm, int sideYmm) {
        // (mm * mm) / 1_000_000 = m2
        return BigDecimal.valueOf((long) sideXmm * (long) sideYmm)
                .divide(MILLION, 4, RoundingMode.HALF_UP);
    }

    private void validateRequest(CabinetRequest req) {
        if (req.getShelfQuantity() < 0) {
            throw new BoardServiceException("Shelf quantity < 0");
        }
        if (req.getMaterialRequest() == null) {
            throw new BoardServiceException("MaterialRequest is null");
        }
    }

    private MaterialRequest materialReq(CabinetRequest req) {
        MaterialRequest m = req.getMaterialRequest();
        if (m == null) {
            throw new BoardServiceException("MaterialRequest is null");
        }
        return m;
    }

    private BoardServiceException logAndWrap(String msg, Exception e) {
        log.error("{}: {}", msg, e.getMessage(), e);
        return new BoardServiceException(msg, e);
    }
}
