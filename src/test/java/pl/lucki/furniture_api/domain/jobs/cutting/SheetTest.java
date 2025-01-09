package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class SheetTest {

    @Test
    void shouldPlaceRectangleSuccessfully() {
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        Rectangle rectangle = Rectangle.builder().width(1000).height(1000).build();

        boolean result = sheet.placeRectangle(rectangle);

        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(1);
    }

    @Test
    void shouldFailToPlaceRectangleTooLarge() {
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        Rectangle rectangle = Rectangle.builder().width(3000).height(3000).build();

        boolean result = sheet.placeRectangle(rectangle);

        assertThat(result).isFalse();
    }

    @Test
    void shouldCalculateCuttingLengthCorrectly() {
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        sheet.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
        sheet.placeRectangle(Rectangle.builder().width(500).height(500).build());

        int cuttingLength = sheet.calculateCuttingLength();

        assertThat(cuttingLength).isGreaterThan(0); // Można dokładniej określić oczekiwaną wartość w zależności od algorytmu.
    }

    @Test
    void shouldCalculateWasteAreaCorrectly() {
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        sheet.placeRectangle(Rectangle.builder().width(1000).height(1000).build());

        int wasteArea = sheet.calculateWasteArea();

        assertThat(wasteArea).isEqualTo((2070 * 2800) - (1000 * 1000));
    }
}
