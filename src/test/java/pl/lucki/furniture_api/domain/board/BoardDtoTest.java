package pl.lucki.furniture_api.domain.board;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for BoardDto equals/hashCode contract.
 * Critical: quantity and totalPrice are excluded from equality —
 * this is what enables correct board aggregation (merging identical boards).
 */
class BoardDtoTest {

    private static BoardDto.BoardDtoBuilder baseBoard() {
        return BoardDto.builder()
                .boardName("SIDE_NAME")
                .material("CHIPBOARD")
                .boardThickness(18)
                .sideX(400)
                .sideY(720)
                .veneerX(1)
                .veneerY(0)
                .color("RAL 9016")
                .veneerColor("White")
                .varnished(false);
    }

    @Test
    void boardsWithSameFieldsButDifferentQuantity_shouldBeEqual() {
        BoardDto board1 = baseBoard().quantity(1).build();
        BoardDto board2 = baseBoard().quantity(5).build();

        assertThat(board1).isEqualTo(board2);
        assertThat(board1).hasSameHashCodeAs(board2);
    }

    @Test
    void boardsWithSameFieldsButDifferentTotalPrice_shouldBeEqual() {
        BoardDto board1 = baseBoard().totalPrice(BigDecimal.valueOf(100)).build();
        BoardDto board2 = baseBoard().totalPrice(BigDecimal.valueOf(999)).build();

        assertThat(board1).isEqualTo(board2);
        assertThat(board1).hasSameHashCodeAs(board2);
    }

    @Test
    void equalsContract_excludesQuantityAndTotalPrice() {
        // Identical boards except quantity and price can serve as Set keys,
        // enabling deduplication and merging in aggregation services.
        BoardDto board1 = baseBoard().quantity(3).totalPrice(BigDecimal.valueOf(50)).build();
        BoardDto board2 = baseBoard().quantity(7).totalPrice(BigDecimal.valueOf(120)).build();

        assertThat(board1.equals(board2)).isTrue();
        assertThat(board1.hashCode()).isEqualTo(board2.hashCode());
    }

    @Test
    void boardsWithDifferentMaterial_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().material("CHIPBOARD").build();
        BoardDto board2 = baseBoard().material("MDF_LAMINATED").build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void boardsWithDifferentDimensions_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().sideX(400).sideY(720).build();
        BoardDto board2 = baseBoard().sideX(600).sideY(720).build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void boardsWithDifferentThickness_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().boardThickness(18).build();
        BoardDto board2 = baseBoard().boardThickness(16).build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void boardsWithDifferentColor_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().color("RAL 9016").build();
        BoardDto board2 = baseBoard().color("RAL 7016").build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void boardsWithDifferentVeneer_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().veneerX(1).veneerY(0).build();
        BoardDto board2 = baseBoard().veneerX(0).veneerY(1).build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void boardsWithDifferentBoardName_shouldNotBeEqual() {
        BoardDto board1 = baseBoard().boardName("SIDE_NAME").build();
        BoardDto board2 = baseBoard().boardName("SHELF_NAME").build();

        assertThat(board1).isNotEqualTo(board2);
    }

    @Test
    void sameBoard_shouldEqualItself() {
        BoardDto board = baseBoard().quantity(2).build();

        assertThat(board).isEqualTo(board);
        assertThat(board.hashCode()).isEqualTo(board.hashCode());
    }
}
