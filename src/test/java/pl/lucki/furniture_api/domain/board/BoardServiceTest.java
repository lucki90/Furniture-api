package pl.lucki.furniture_api.domain.board;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @InjectMocks
    private BoardService boardService;

    @Mock
    private ScrapedElementFacade scrapedElementFacade;

    @Test
    void testGetAllBoards_WhenNeedBacksIsTrue() {
        // Arrange
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .cabinetType(CabinetTypeEnum.STANDARD)
                .height(200)
                .width(100)
                .depth(50)
                .shelfQuantity(2)
                .needBacks(true)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .boxColor("white")
                        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
                        .build())
                .build();

        List<ComponentDto> componentList = new ArrayList<>();
        BoardCalculatorInterface boardCalculator = Mockito.mock(BoardCalculatorInterface.class);

        when(scrapedElementFacade.getScrapedElementById(anyString(), anyString()))
                .thenReturn(ScrapedElementDto.builder().price(BigDecimal.TEN).build());

        // Act
        Set<BoardDto> result = boardService.getAllBoards(cabinetRequest, componentList, scrapedElementFacade);

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().anyMatch(board -> "HDF".equals(board.getMaterial())));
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
        assertEquals(new BigDecimal("200.00"), updatedBoard.getTotalPrice());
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

    @Test
    void testCalcFurnitureSide() {
        // Arrange
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .height(200)
                .depth(50)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .boxColor("white")
                        .boxMaterial(MaterialTypeEnum.MDF)
                        .build())
                .build();
        List<BoardDto> boardList = new ArrayList<>();
        BoardCalculatorInterface boardCalculator = Mockito.mock(BoardCalculatorInterface.class);

        when(boardCalculator.sideHeight(200)).thenReturn(200);
        when(boardCalculator.sideDepth(eq(50), anyInt(), eq(false))).thenReturn(50);

        // Act
        boardService.calcFurnitureSide(cabinetRequest, boardList, boardCalculator);

        // Assert
        assertEquals(2, boardList.size());
        assertEquals("white", boardList.get(0).getColor());
    }
}
