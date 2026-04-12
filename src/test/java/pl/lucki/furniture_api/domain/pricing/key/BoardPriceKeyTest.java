package pl.lucki.furniture_api.domain.pricing.key;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@DisplayName("BoardPriceKey Tests")
class BoardPriceKeyTest {

    @Nested
    @DisplayName("Construction validation")
    class ConstructionTests {

        @Test
        @DisplayName("Should create key with valid values")
        void shouldCreateWithValidValues() {
            BoardPriceKey key = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            assertThat(key.material()).isEqualTo("CHIPBOARD");
            assertThat(key.thickness()).isEqualTo(16);
            assertThat(key.color()).isEqualTo("WHITE");
            assertThat(key.varnished()).isFalse();
        }

        @Test
        @DisplayName("Should throw when material is null")
        void shouldThrowWhenMaterialIsNull() {
            assertThatThrownBy(() -> new BoardPriceKey(null, 16, "WHITE", false))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("material cannot be null");
        }

        @Test
        @DisplayName("Should throw when material is blank")
        void shouldThrowWhenMaterialIsBlank() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new BoardPriceKey("   ", 16, "WHITE", false));

            assertEquals("ex.validation.board.price.key.material.blank", exception.getCode());
            assertEquals("material cannot be blank", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should throw when color is null")
        void shouldThrowWhenColorIsNull() {
            assertThatThrownBy(() -> new BoardPriceKey("CHIPBOARD", 16, null, false))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("color cannot be null");
        }

        @Test
        @DisplayName("Should throw when color is blank")
        void shouldThrowWhenColorIsBlank() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new BoardPriceKey("CHIPBOARD", 16, "   ", false));

            assertEquals("ex.validation.board.price.key.color.blank", exception.getCode());
            assertEquals("color cannot be blank", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should throw when thickness is zero")
        void shouldThrowWhenThicknessIsZero() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new BoardPriceKey("CHIPBOARD", 0, "WHITE", false));

            assertEquals("ex.validation.board.price.key.thickness.positive", exception.getCode());
            assertEquals("thickness must be positive", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should throw when thickness is negative")
        void shouldThrowWhenThicknessIsNegative() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new BoardPriceKey("CHIPBOARD", -1, "WHITE", false));

            assertEquals("ex.validation.board.price.key.thickness.positive", exception.getCode());
            assertEquals("thickness must be positive", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("toCategory()")
    class ToCategoryTests {

        @Test
        @DisplayName("Should return 'CHIPBOARD_16' for chipboard 16mm")
        void shouldReturnCategoryForChipboard16() {
            BoardPriceKey key = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            assertThat(key.toCategory()).isEqualTo("CHIPBOARD_16");
        }

        @Test
        @DisplayName("Should return 'MDF_18' for MDF 18mm")
        void shouldReturnCategoryForMdf18() {
            BoardPriceKey key = new BoardPriceKey("MDF", 18, "WHITE", false);
            assertThat(key.toCategory()).isEqualTo("MDF_18");
        }
    }

    @Nested
    @DisplayName("toVariantKey()")
    class ToVariantKeyTests {

        @Test
        @DisplayName("Should return 'WHITE_false' for non-varnished white")
        void shouldReturnVariantKeyNonVarnished() {
            BoardPriceKey key = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            assertThat(key.toVariantKey()).isEqualTo("WHITE_false");
        }

        @Test
        @DisplayName("Should return 'BLACK_true' for varnished black")
        void shouldReturnVariantKeyVarnished() {
            BoardPriceKey key = new BoardPriceKey("MDF", 18, "BLACK", true);
            assertThat(key.toVariantKey()).isEqualTo("BLACK_true");
        }
    }

    @Nested
    @DisplayName("from(BoardDto)")
    class FromBoardDtoTests {

        @Test
        @DisplayName("Should create key from BoardDto")
        void shouldCreateFromBoardDto() {
            BoardDto board = mock(BoardDto.class);
            when(board.getMaterial()).thenReturn("CHIPBOARD");
            when(board.getBoardThickness()).thenReturn(16);
            when(board.getColor()).thenReturn("WHITE");
            when(board.isVarnished()).thenReturn(false);

            BoardPriceKey key = BoardPriceKey.from(board);

            assertThat(key.material()).isEqualTo("CHIPBOARD");
            assertThat(key.thickness()).isEqualTo(16);
            assertThat(key.color()).isEqualTo("WHITE");
            assertThat(key.varnished()).isFalse();
        }

        @Test
        @DisplayName("Should throw when board is null")
        void shouldThrowWhenBoardIsNull() {
            assertThatThrownBy(() -> BoardPriceKey.from(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("Equality")
    class EqualityTests {

        @Test
        @DisplayName("Same values should be equal")
        void sameValuesShouldBeEqual() {
            BoardPriceKey k1 = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            BoardPriceKey k2 = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            assertThat(k1)
                    .isEqualTo(k2)
                    .hasSameHashCodeAs(k2);
        }

        @Test
        @DisplayName("Different thickness should not be equal")
        void differentThicknessShouldNotBeEqual() {
            BoardPriceKey k1 = new BoardPriceKey("CHIPBOARD", 16, "WHITE", false);
            BoardPriceKey k2 = new BoardPriceKey("CHIPBOARD", 18, "WHITE", false);
            assertThat(k1).isNotEqualTo(k2);
        }
    }
}
