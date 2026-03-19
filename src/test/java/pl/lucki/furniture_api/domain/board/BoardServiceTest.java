package pl.lucki.furniture_api.domain.board;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.ONE_DOOR;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.board.pricing.BoardPricingService;
import pl.lucki.furniture_api.domain.board.structure.BackPanelCalculator;
import pl.lucki.furniture_api.domain.board.structure.CabinetStructureCalculator;
import pl.lucki.furniture_api.domain.board.structure.CornerPanelCalculator;
import pl.lucki.furniture_api.domain.board.structure.HoodScreenCalculator;
import pl.lucki.furniture_api.domain.board.structure.OvenApronCalculator;
import pl.lucki.furniture_api.domain.board.structure.OvenTrayCalculator;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.structure.ShelfCalculator;
import pl.lucki.furniture_api.domain.board.structure.SideCalculator;
import pl.lucki.furniture_api.domain.board.structure.WreathCalculator;
import pl.lucki.furniture_api.domain.board.validation.CabinetRequestValidator;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    private BoardService boardService;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private ComponentCatalogService componentCatalogService;

    @Mock
    private DrawerCalcFactory drawerCalcFactory;

    @Spy
    private BoardPricingService pricingService = new BoardPricingService();

    @Spy
    private BoardMergeService mergeService = new BoardMergeService();

    @Spy
    private CabinetRequestValidator validator = new CabinetRequestValidator();

    private CabinetStructureCalculator structureCalculator;

    @BeforeEach
    void setUp() {
        structureCalculator = new CabinetStructureCalculator(
                new SideCalculator(),
                new WreathCalculator(),
                new ShelfCalculator(componentCatalogService),
                new SegmentCalculator(componentCatalogService),
                new BackPanelCalculator(),
                new CornerPanelCalculator(),
                new HoodScreenCalculator(),
                new OvenTrayCalculator(drawerCalcFactory),
                new OvenApronCalculator()
        );

        boardService = new BoardService(
                structureCalculator,
                pricingService,
                mergeService,
                validator,
                drawerCalcFactory,
                componentCatalogService
        );
    }

    @Test
    void testGetAllBoards() {
        // Przygotowanie danych wejściowych
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .cabinetType(CabinetTypeEnum.STANDARD)
                .height(750)
                .width(600)
                .depth(540)
                .shelfQuantity(2)
                .needBacks(true)
                .frontType(ONE_DOOR)
                .varnishedFront(true)
                .materialRequest(MaterialRequest.builder()
                        .boxVeneerColor("RED")
                        .boxBoardThickness(18)
                        .boxColor("WHITE")
                        .boxMaterial("CHIPBOARD")
                        .frontMaterial("MDF")
                        .frontColor("WHITE")
                        .frontVeneerColor("BLACK") //jest lakierowana wiec nie powinno byc null w odpowiedzi
                        .frontBoardThickness(18)
                        .build())
                .build();

        List<ComponentDto> componentList = new ArrayList<>();
        PriceEntryDto priceEntryDto = PriceEntryDto.builder()
                .price(BigDecimal.valueOf(100))
                .unit("m2")
                .build();

        when(priceCatalogFacade.getPrice(any(BoardPriceKey.class))).thenReturn(java.util.Optional.of(priceEntryDto));

        // Wywołanie metody
        Set<BoardDto> result = boardService.getAllBoards(cabinetRequest, componentList, priceCatalogFacade);

        // Asercje
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(5, result.size());
        assertTrue(result.contains(prepareBoardResult(1, 744, 596, 18,
                0, 0, "FRONT_NAME",
                "WHITE", null, "MDF", true, BigDecimal.valueOf(100),
                "m2", new BigDecimal("44.34"))));
        assertTrue(result.contains(prepareBoardResult(2, 514, 563, 18,
                0, 1, "SHELF_NAME",
                "WHITE", "RED", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("57.88"))));
        assertTrue(result.contains(prepareBoardResult(2, 516, 564, 18,
                0, 1, "WREATH_NAME",
                "WHITE", "RED", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("57.88"))));
        assertTrue(result.contains(prepareBoardResult(2, 748, 516, 18,
                1, 2, "SIDE_NAME",
                "WHITE", "RED", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("77.19"))));
        assertTrue(result.contains(prepareBoardResult(1, 745, 595, 3,
                0, 0, "HDF_NAME",
                "WHITE", null, "HDF", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("35.40"))));
        verify(priceCatalogFacade, times(3)).getPrice(any(BoardPriceKey.class));
    }


    @Test
    void testAssignPrices_shouldCalculateTotalPrice() {
        // Arrange
        Set<BoardDto> boards = new HashSet<>();
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .sideX(1000)
                .sideY(2000)
                .boardThickness(18)
                .color("WHITE")
                .material("MDF")
                .build();
        boards.add(board);

        when(priceCatalogFacade.getPrice(any(BoardPriceKey.class)))
                .thenReturn(java.util.Optional.of(PriceEntryDto.builder().price(BigDecimal.TEN).build()));

        // Act - test BoardPricingService directly
        pricingService.assignPrices(boards, priceCatalogFacade);

        // Assert
        BoardDto updatedBoard = boards.iterator().next();
        assertNotNull(updatedBoard.getTotalPrice());
        assertEquals(new BigDecimal("20.00"), updatedBoard.getTotalPrice());
    }

    @Test
    void testMergeToSet_shouldSumDuplicates() {
        // Arrange
        List<BoardDto> boardList = new ArrayList<>();
        BoardDto board1 = BoardDto.builder()
                .boardName("TestBoard")
                .material("MDF")
                .quantity(1)
                .build();
        BoardDto board2 = BoardDto.builder()
                .boardName("TestBoard")
                .material("MDF")
                .quantity(2)
                .build();
        boardList.add(board1);
        boardList.add(board2);

        // Act - test BoardMergeService directly
        Set<BoardDto> result = mergeService.mergeToSet(boardList);

        // Assert
        assertEquals(1, result.size());
        assertEquals(3, result.iterator().next().getQuantity());
    }


    private BoardDto prepareBoardResult(int quantity, int sideX, int sideY, int boardThickness, int veneerX,
            int veneerY, String boardName, String color, String veneerColor, String material,
            boolean varnished, BigDecimal price, String unit, BigDecimal totalPrice) {
        return BoardDto.builder().quantity(quantity).sideX(sideX).sideY(sideY)
                .boardThickness(boardThickness).veneerX(veneerX).veneerY(veneerY).boardName(boardName).color(color)
                .veneerColor(veneerColor).material(material).varnished(varnished)
                .priceEntry(PriceEntryDto.builder().price(price).unit(unit).build())
                .totalPrice(totalPrice)
                .build();
    }
}
