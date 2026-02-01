package pl.lucki.furniture_api.domain.board.drawer.spec;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;

/**
 * Specification for Sevroll ball-bearing slide system.
 *
 * <p>Sevroll features:</p>
 * <ul>
 *   <li>Traditional wooden drawer box (18mm sides)</li>
 *   <li>Ball-bearing slides mounted on cabinet sides</li>
 *   <li>Slide lengths: 250mm to 650mm</li>
 *   <li>Minimum internal depth: ~253mm (250 + 3mm offset)</li>
 * </ul>
 */
public final class SevrollBallSystemSpec implements DrawerSystemSpecification {

  public static final SevrollBallSystemSpec INSTANCE = new SevrollBallSystemSpec();

  private static final int MIN_SLIDE_ADJUSTED_DEPTH = 250;
  private static final NavigableMap<Integer, Integer> SLIDE_LENGTH_MAP;

  static {
    TreeMap<Integer, Integer> slide = new TreeMap<>();
    slide.put(300, 250);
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

  private SevrollBallSystemSpec() {
    // Singleton
  }

  @Override
  public DrawerModelEnum getDrawerModel() {
    return DrawerModelEnum.SEVROLL_BALL;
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
