package pl.lucki.furniture_api.domain.board.drawer.spec;

import java.util.NavigableMap;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;

/**
 * Specification interface for drawer slide systems.
 * Defines the configuration needed for drawer slide calculations.
 *
 * <p>Implementations provide:</p>
 * <ul>
 *   <li>Slide length mapping (depth to slide length)</li>
 *   <li>Minimum adjusted depth for slide fitting</li>
 *   <li>Drawer model identification</li>
 * </ul>
 */
public interface DrawerSystemSpecification {

  /**
   * Returns the drawer model type.
   *
   * @return the drawer model enum
   */
  DrawerModelEnum getDrawerModel();

  /**
   * Returns the mapping of internal depth to slide length.
   * The map uses ceiling entry logic - for a given depth,
   * the first entry with key >= depth is used.
   *
   * @return unmodifiable NavigableMap of depth to slide length
   */
  NavigableMap<Integer, Integer> getSlideLengthMap();

  /**
   * Returns the minimum adjusted depth required for this drawer system.
   * Adjusted depth = internal depth - internal depth offset.
   *
   * @return minimum adjusted depth in mm
   */
  int getMinSlideAdjustedDepth();
}
