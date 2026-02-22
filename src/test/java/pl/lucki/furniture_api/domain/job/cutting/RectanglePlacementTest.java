package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RectanglePlacementTest {

    @Nested
    class RecordBasics {

        @Test
        void shouldCreatePlacementWithCorrectValues() {
            // given
            Rectangle rectangle = new Rectangle(100, 200);

            // when
            RectanglePlacement placement = new RectanglePlacement(rectangle, 50, 100);

            // then
            assertThat(placement.rectangle()).isEqualTo(rectangle);
            assertThat(placement.coordinateX()).isEqualTo(50);
            assertThat(placement.coordinateY()).isEqualTo(100);
        }

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            Rectangle rectangle = new Rectangle(100, 200);
            RectanglePlacement placement1 = new RectanglePlacement(rectangle, 50, 100);
            RectanglePlacement placement2 = new RectanglePlacement(rectangle, 50, 100);

            // then
            assertThat(placement1).isEqualTo(placement2);
            assertThat(placement1.hashCode()).isEqualTo(placement2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentCoordinates() {
            // given
            Rectangle rectangle = new Rectangle(100, 200);
            RectanglePlacement placement1 = new RectanglePlacement(rectangle, 50, 100);
            RectanglePlacement placement2 = new RectanglePlacement(rectangle, 100, 50);

            // then
            assertThat(placement1).isNotEqualTo(placement2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentRectangles() {
            // given
            RectanglePlacement placement1 = new RectanglePlacement(new Rectangle(100, 200), 0, 0);
            RectanglePlacement placement2 = new RectanglePlacement(new Rectangle(200, 100), 0, 0);

            // then
            assertThat(placement1).isNotEqualTo(placement2);
        }
    }

    @Nested
    class RightEdge {

        @ParameterizedTest
        @CsvSource({
                "100, 200, 0, 0, 100",
                "100, 200, 50, 0, 150",
                "500, 300, 100, 200, 600",
                "1000, 500, 500, 0, 1500"
        })
        void shouldCalculateRightEdgeCorrectly(int width, int height, int x, int y, int expectedRightEdge) {
            // given
            Rectangle rectangle = new Rectangle(width, height);
            RectanglePlacement placement = new RectanglePlacement(rectangle, x, y);

            // when
            int rightEdge = placement.rightEdge();

            // then
            assertThat(rightEdge).isEqualTo(expectedRightEdge);
        }

        @Test
        void shouldCalculateRightEdgeAtOrigin() {
            // given
            Rectangle rectangle = new Rectangle(300, 400);
            RectanglePlacement placement = new RectanglePlacement(rectangle, 0, 0);

            // when
            int rightEdge = placement.rightEdge();

            // then
            assertThat(rightEdge).isEqualTo(300);
        }
    }

    @Nested
    class TopEdge {

        @ParameterizedTest
        @CsvSource({
                "100, 200, 0, 0, 200",
                "100, 200, 0, 50, 250",
                "500, 300, 100, 200, 500",
                "1000, 500, 0, 1000, 1500"
        })
        void shouldCalculateTopEdgeCorrectly(int width, int height, int x, int y, int expectedTopEdge) {
            // given
            Rectangle rectangle = new Rectangle(width, height);
            RectanglePlacement placement = new RectanglePlacement(rectangle, x, y);

            // when
            int topEdge = placement.topEdge();

            // then
            assertThat(topEdge).isEqualTo(expectedTopEdge);
        }

        @Test
        void shouldCalculateTopEdgeAtOrigin() {
            // given
            Rectangle rectangle = new Rectangle(300, 400);
            RectanglePlacement placement = new RectanglePlacement(rectangle, 0, 0);

            // when
            int topEdge = placement.topEdge();

            // then
            assertThat(topEdge).isEqualTo(400);
        }
    }

    @Nested
    class EdgeCalculationsConsistency {

        @Test
        void shouldHaveConsistentEdgeCalculations() {
            // given
            Rectangle rectangle = new Rectangle(500, 300);
            RectanglePlacement placement = new RectanglePlacement(rectangle, 100, 200);

            // when
            int rightEdge = placement.rightEdge();
            int topEdge = placement.topEdge();

            // then
            assertThat(rightEdge - placement.coordinateX()).isEqualTo(rectangle.width());
            assertThat(topEdge - placement.coordinateY()).isEqualTo(rectangle.height());
        }

        @Test
        void shouldMatchRectangleAreaFromEdges() {
            // given
            Rectangle rectangle = new Rectangle(500, 300);
            RectanglePlacement placement = new RectanglePlacement(rectangle, 100, 200);

            // when
            int calculatedWidth = placement.rightEdge() - placement.coordinateX();
            int calculatedHeight = placement.topEdge() - placement.coordinateY();
            int calculatedArea = calculatedWidth * calculatedHeight;

            // then
            assertThat(calculatedArea).isEqualTo(rectangle.area());
        }
    }
}
