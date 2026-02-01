package pl.lucki.furniture_api.domain.board.drawer.spec;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;

/**
 * Specification for Blum Antaro drawer system.
 *
 * <p>Antaro features:</p>
 * <ul>
 *   <li>Thin drawer sides (16 mm)</li>
 *   <li>Metal drawer runners with soft-close</li>
 *   <li>Slide lengths: 270 mm to 650 mm</li>
 *   <li>Minimum internal depth: ~273mm (270 + 3mm offset)</li>
 * </ul>
 */
public final class AntaroSystemSpec implements DrawerSystemSpecification {

  public static final AntaroSystemSpec INSTANCE = new AntaroSystemSpec();

  private static final int MIN_SLIDE_ADJUSTED_DEPTH = 270;
  private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_MAP;

  static {
    TreeMap<Integer, Integer> slide = new TreeMap<>();
    slide.put(300, 270);
    slide.put(350, 300);
    slide.put(400, 350);
    slide.put(450, 400);
    slide.put(500, 450);
    slide.put(550, 500);
    slide.put(600, 550);
    slide.put(650, 600);
    slide.put(Integer.MAX_VALUE, 650);
    SLIDE_LENGTH_MAP = Collections.unmodifiableNavigableMap(slide);
  }

  private AntaroSystemSpec() {
    // Singleton
  }

  @Override
  public DrawerModelEnum getDrawerModel() {
    return DrawerModelEnum.ANTARO;
  }

  @Override
  public NavigableMap<Integer, Integer> getSlideLengthMap() {
    return SLIDE_LENGTH_MAP;
  }

  @Override
  public int getMinSlideAdjustedDepth() {
    return MIN_SLIDE_ADJUSTED_DEPTH;
  }
}
