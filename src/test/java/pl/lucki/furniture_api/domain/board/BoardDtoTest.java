package pl.lucki.furniture_api.domain.board;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("BoardDto")
class BoardDtoTest {

    @Test
    @DisplayName("equals/hashCode should ignore quantity")
    void equalsShouldIgnoreQuantity() {
        BoardDto first = sampleBoard();
        BoardDto second = sampleBoard().toBuilder().quantity(7).build();

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    @DisplayName("equals/hashCode should ignore totalPrice")
    void equalsShouldIgnoreTotalPrice() {
        BoardDto first = sampleBoard();
        BoardDto second = sampleBoard().toBuilder().totalPrice(new BigDecimal("999.99")).build();

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    @DisplayName("equals/hashCode should ignore derived labels")
    void equalsShouldIgnoreDerivedLabels() {
        BoardDto first = sampleBoard().toBuilder()
                .boardNameLabel("Bok")
                .veneerEdgeLabel("przód")
                .build();
        BoardDto second = sampleBoard().toBuilder()
                .boardNameLabel("Side panel")
                .veneerEdgeLabel("front")
                .build();

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    @DisplayName("different material should not be equal")
    void differentMaterialShouldNotBeEqual() {
        assertThat(sampleBoard())
                .isNotEqualTo(sampleBoard().toBuilder().material("MDF").build());
    }

    @Test
    @DisplayName("different dimensions should not be equal")
    void differentDimensionsShouldNotBeEqual() {
        assertThat(sampleBoard())
                .isNotEqualTo(sampleBoard().toBuilder().sideX(501).build())
                .isNotEqualTo(sampleBoard().toBuilder().sideY(701).build())
                .isNotEqualTo(sampleBoard().toBuilder().boardThickness(16).build());
    }

    @Test
    @DisplayName("different color or veneer should not be equal")
    void differentColorOrVeneerShouldNotBeEqual() {
        assertThat(sampleBoard())
                .isNotEqualTo(sampleBoard().toBuilder().color("BLACK").build())
                .isNotEqualTo(sampleBoard().toBuilder().veneerColor("BLACK").build())
                .isNotEqualTo(sampleBoard().toBuilder().veneerX(2).build())
                .isNotEqualTo(sampleBoard().toBuilder().veneerY(1).build());
    }

    @Test
    @DisplayName("different boardName should not be equal")
    void differentBoardNameShouldNotBeEqual() {
        assertThat(sampleBoard())
                .isNotEqualTo(sampleBoard().toBuilder().boardName("FRONT_NAME").build());
    }

    @Test
    @DisplayName("copy should preserve equality contract")
    void copyShouldPreserveEqualityContract() {
        BoardDto original = sampleBoard();
        BoardDto copy = original.copy();

        assertThat(copy).isEqualTo(original);
        assertThat(copy.hashCode()).isEqualTo(original.hashCode());
        assertThat(copy).isNotSameAs(original);
    }

    private BoardDto sampleBoard() {
        return BoardDto.builder()
                .quantity(1)
                .sideX(500)
                .sideY(700)
                .boardThickness(18)
                .veneerX(1)
                .veneerY(0)
                .boardName("SIDE_NAME")
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .varnished(false)
                .totalPrice(BigDecimal.ZERO)
                .build();
    }
}
