package pl.lucki.furniture_api.domain.board.drawer;

import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.BallSlideSevrollDrawerCalc;

/**
 * Enumeration of available drawer slide/runner systems.
 *
 * <p>Each drawer model represents a specific drawer slide system with its own
 * calculation requirements for drawer box dimensions and components.</p>
 *
 * <p>Available drawer systems:</p>
 * <ul>
 *   <li>{@link #ANTARO} - Blum Antaro system with thin drawer sides (16mm)
 *       and metal drawer runners. Premium soft-close system.</li>
 *   <li>{@link #SEVROLL_BALL} - Sevroll ball-bearing slide system with traditional
 *       wooden drawer box construction (18mm sides).</li>
 * </ul>
 *
 * @see DrawerCalcInterface
 */
public enum DrawerModelEnum {

  /**
   * Blum Antaro drawer system.
   *
   * <p>Features:</p>
   * <ul>
   *   <li>Thin drawer sides (16mm chipboard or MDF)</li>
   *   <li>Metal drawer runners with soft-close mechanism</li>
   *   <li>Clean, modern design with integrated handles</li>
   *   <li>Higher price point, premium quality</li>
   * </ul>
   */
  ANTARO(AntaroBlumDrawerCalc.class),

  /**
   * Sevroll ball-bearing slide system.
   *
   * <p>Features:</p>
   * <ul>
   *   <li>Traditional wooden drawer box (18mm chipboard sides)</li>
   *   <li>Ball-bearing slides mounted on cabinet sides</li>
   *   <li>Cost-effective solution for standard applications</li>
   *   <li>Full extension with smooth operation</li>
   * </ul>
   */
  SEVROLL_BALL(BallSlideSevrollDrawerCalc.class);

  private final Class<? extends DrawerCalcInterface> drawerCalc;

  DrawerModelEnum(Class<? extends DrawerCalcInterface> drawerCalc) {
    this.drawerCalc = drawerCalc;
  }

  /**
   * Creates a new instance of the drawer calculator for this drawer model.
   *
   * @return a new DrawerCalcInterface instance
   * @throws IllegalStateException if the calculator cannot be instantiated
   */
  public DrawerCalcInterface createCalculator() {
    try {
      return drawerCalc.getDeclaredConstructor().newInstance();
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Cannot create calculator for " + name(), e);
    }
  }
}
