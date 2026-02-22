package pl.lucki.furniture_api.domain.board.drawer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for DrawerModelEnum. Note: createCalculator() was moved to DrawerCalcFactory. See DrawerCalcFactoryTest for
 * calculator creation tests.
 */
class DrawerModelEnumTest {

    @Test
    void enumValues_shouldContainExpectedModels() {
        // Act
        DrawerModelEnum[] values = DrawerModelEnum.values();

        // Assert
        assertEquals(2, values.length, "Should have exactly 2 drawer models");
    }

    @Test
    void valueOf_shouldReturnCorrectEnum() {
        // Act & Assert
        assertAll(
                () -> assertEquals(DrawerModelEnum.ANTARO_TANDEMBOX, DrawerModelEnum.valueOf("ANTARO_TANDEMBOX")),
                () -> assertEquals(DrawerModelEnum.SEVROLL_BALL, DrawerModelEnum.valueOf("SEVROLL_BALL"))
        );
    }
}
