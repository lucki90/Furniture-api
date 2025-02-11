package pl.lucki.furniture_api.domain.board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.MaterialRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.ONE_DOOR;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @InjectMocks
    private BoardService boardService;

    @Mock
    private ScrapedElementFacade scrapedElementFacade;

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
                        .boxVeneerColor("red")
                        .boxBoardThickness(18)
                        .boxColor("white")
                        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
                        .frontMaterial(MaterialTypeEnum.MDF)
                        .frontColor("white")
                        .frontVeneerColor("black") //jest lakierowana wiec nie powinno byc null w odpowiedzi
                        .frontBoardThickness(18)
                        .build())
                .build();

        List<ComponentDto> componentList = new ArrayList<>();
        ScrapedElementDto scrapedElementDto = new ScrapedElementDto();
        scrapedElementDto.setPrice(BigDecimal.valueOf(100));
        scrapedElementDto.setUnit("m2");

        when(scrapedElementFacade.getScrapedElementById(anyString(), anyString())).thenReturn(scrapedElementDto);

        // Wywołanie metody
        Set<BoardDto> result = boardService.getAllBoards(cabinetRequest, componentList, scrapedElementFacade);

        // Asercje
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(5, result.size());
        assertTrue(result.contains(prepareBoardResult(1, 744, 596, 18,
                0, 0, "BoardNameEnum.FRONT_NAME",
                "white", null, "MDF", true, BigDecimal.valueOf(100),
                "m2", new BigDecimal("44.34"))));
        assertTrue(result.contains(prepareBoardResult(2, 514, 563, 18,
                0, 1, "BoardNameEnum.SHELF_NAME",
                "white", "red", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("57.88"))));
        assertTrue(result.contains(prepareBoardResult(2, 516, 564, 18,
                0, 1, "BoardNameEnum.WREATH_NAME",
                "white", "red", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("57.88"))));
        assertTrue(result.contains(prepareBoardResult(2, 748, 516, 18,
                1, 2, "BoardNameEnum.SIDE_NAME",
                "white", "red", "CHIPBOARD", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("77.19"))));
        assertTrue(result.contains(prepareBoardResult(1, 595, 595, 3,
                0, 0, "BoardNameEnum.HDF",
                "white", null, "HDF", false, BigDecimal.valueOf(100),
                "m2", new BigDecimal("35.40"))));
        verify(scrapedElementFacade, times(result.size())).getScrapedElementById(anyString(), anyString());
    }


    @Test
    void testAssignPriceInfoToBoards() {
        // Arrange
        Set<BoardDto> boards = new HashSet<>();
        BoardDto board = BoardDto.builder()
                .quantity(1)
                .sideX(1000)
                .sideY(2000)
                .boardThickness(18)
                .color("white")
                .material("MDF")
                .build();
        boards.add(board);

        when(scrapedElementFacade.getScrapedElementById(anyString(), anyString()))
                .thenReturn(ScrapedElementDto.builder().price(BigDecimal.TEN).build());

        // Act
        boardService.assignPriceInfoToBoards(boards, scrapedElementFacade);

        // Assert
        BoardDto updatedBoard = boards.iterator().next();
        assertNotNull(updatedBoard.getTotalPrice());
        assertEquals(new BigDecimal("20.00"), updatedBoard.getTotalPrice());
    }

    @Test
    void testSumDuplicatesAndCastToSet() {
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

        // Act
        Set<BoardDto> result = boardService.sumDuplicatesAndCastToSet(boardList);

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
                .scrapedElement(ScrapedElementDto.builder().price(price).unit(unit).build())
                .totalPrice(totalPrice)
                .build();
    }
}
