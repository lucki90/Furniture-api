package pl.lucki.furniture_api.domain.jobs.cutting;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

class SheetTest {

    @Test
    void shouldPlaceRectangleSuccessfully() {
        //given
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        Rectangle rectangle = Rectangle.builder().width(1000).height(1000).build();
        Rectangle rectangle2 = Rectangle.builder().width(1000).height(1000).build();
        Rectangle rectangle3 = Rectangle.builder().width(2000).height(2000).build();
        //when
        boolean result = sheet.placeRectangle(rectangle);
        //then
        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(1);
        //when
        result = sheet.placeRectangle(rectangle2);
        //then
        assertThat(result).isTrue();
        assertThat(sheet.getPlacedRectangles()).hasSize(2);
        //when
        result = sheet.placeRectangle(rectangle3);
        //then
        assertThat(result).isFalse();
        assertThat(sheet.getPlacedRectangles()).hasSize(2);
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
        //given
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
        sheet.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
        sheet.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
        sheet.optimizeSheetSize();
        //when
        int cuttingLength = sheet.calculateCuttingLength();
        //then
        //ideal
        assertThat(cuttingLength).isEqualTo(9470);
    }

    @Test
    void shouldCalculateCuttingLengthCorrectly2() {
        //given
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
        sheet.placeRectangle(Rectangle.builder().width(500).height(500).build());
        sheet.optimizeSheetSize();
        //when
        int cuttingLength = sheet.calculateCuttingLength();
        //then
        //ideal cutting 7140
        assertThat(cuttingLength).isEqualTo(4435);
    }

    @Test
    void shouldCalculateWasteAreaCorrectly() {
        //given
        Sheet sheet = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();;
        sheet.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
        //when
        int wasteArea = sheet.calculateWasteArea();
        //then
        assertThat(wasteArea).isEqualTo((2070 * 2800) - (1000 * 1000));
    }
}
