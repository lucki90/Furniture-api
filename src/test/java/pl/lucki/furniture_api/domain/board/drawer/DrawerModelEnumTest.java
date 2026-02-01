package pl.lucki.furniture_api.domain.board.drawer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.BallSlideSevrollDrawerCalc;

class DrawerModelEnumTest {

  @Test
  void antaro_shouldCreateAntaroBlumDrawerCalc() {
    // Act
    DrawerCalcInterface calculator = DrawerModelEnum.ANTARO.createCalculator();

    // Assert
    assertAll(
        () -> assertNotNull(calculator, "Calculator should not be null"),
        () -> assertInstanceOf(AntaroBlumDrawerCalc.class, calculator,
            "ANTARO should create AntaroBlumDrawerCalc")
    );
  }

  @Test
  void sevrollBall_shouldCreateBallSlideSevrollDrawerCalc() {
    // Act
    DrawerCalcInterface calculator = DrawerModelEnum.SEVROLL_BALL.createCalculator();

    // Assert
    assertAll(
        () -> assertNotNull(calculator, "Calculator should not be null"),
        () -> assertInstanceOf(BallSlideSevrollDrawerCalc.class, calculator,
            "SEVROLL_BALL should create BallSlideSevrollDrawerCalc")
    );
  }

  @ParameterizedTest
  @EnumSource(DrawerModelEnum.class)
  void createCalculator_shouldCreateNewInstanceEachTime(DrawerModelEnum model) {
    // Act
    DrawerCalcInterface calculator1 = model.createCalculator();
    DrawerCalcInterface calculator2 = model.createCalculator();

    // Assert
    assertAll(
        () -> assertNotNull(calculator1, "First calculator should not be null"),
        () -> assertNotNull(calculator2, "Second calculator should not be null"),
        () -> assertNotSame(calculator1, calculator2, "Each call should create a new instance")
    );
  }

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
        () -> assertEquals(DrawerModelEnum.ANTARO, DrawerModelEnum.valueOf("ANTARO")),
        () -> assertEquals(DrawerModelEnum.SEVROLL_BALL, DrawerModelEnum.valueOf("SEVROLL_BALL"))
    );
  }
}
