package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RectangleTest {

    @Nested
    class RecordBasics {

        @Test
        void shouldCreateRectangleWithCorrectDimensions() {
            // when
            Rectangle rectangle = new Rectangle(100, 200);

            // then
            assertThat(rectangle.width()).isEqualTo(100);
            assertThat(rectangle.height()).isEqualTo(200);
        }

        @Test
        void shouldBeEqualWhenSameDimensions() {
            // given
            Rectangle rect1 = new Rectangle(500, 300);
            Rectangle rect2 = new Rectangle(500, 300);

            // then
            assertThat(rect1).isEqualTo(rect2);
            assertThat(rect1.hashCode()).isEqualTo(rect2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentDimensions() {
            // given
            Rectangle rect1 = new Rectangle(500, 300);
            Rectangle rect2 = new Rectangle(300, 500);

            // then
            assertThat(rect1).isNotEqualTo(rect2);
        }

        @Test
        void shouldHaveCorrectToString() {
            // given
            Rectangle rectangle = new Rectangle(100, 200);

            // then
            assertThat(rectangle.toString()).contains("100", "200");
        }
    }

    @Nested
    class Area {

        @ParameterizedTest
        @CsvSource({
                "100, 200, 20000",
                "500, 500, 250000",
                "1000, 1500, 1500000",
                "1, 1, 1",
                "0, 100, 0"
        })
        void shouldCalculateAreaCorrectly(int width, int height, int expectedArea) {
            // given
            Rectangle rectangle = new Rectangle(width, height);

            // when
            int area = rectangle.area();

            // then
            assertThat(area).isEqualTo(expectedArea);
        }

        @Test
        void shouldCalculateAreaForLargeRectangle() {
            // given - typical furniture board dimensions
            Rectangle rectangle = new Rectangle(2070, 2800);

            // when
            int area = rectangle.area();

            // then
            assertThat(area).isEqualTo(5_796_000);
        }
    }

    @Nested
    class MaxSide {

        @ParameterizedTest
        @CsvSource({
                "100, 200, 200",
                "500, 300, 500",
                "1000, 1000, 1000",
                "1, 999, 999"
        })
        void shouldReturnLongerSide(int width, int height, int expectedMaxSide) {
            // given
            Rectangle rectangle = new Rectangle(width, height);

            // when
            int maxSide = rectangle.maxSide();

            // then
            assertThat(maxSide).isEqualTo(expectedMaxSide);
        }

        @Test
        void shouldReturnSameSideWhenSquare() {
            // given
            Rectangle square = new Rectangle(500, 500);

            // when
            int maxSide = square.maxSide();

            // then
            assertThat(maxSide).isEqualTo(500);
        }
    }
}
