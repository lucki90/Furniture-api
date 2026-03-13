package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Type of cooktop (hob) installed above the cabinet.
 *
 * <ul>
 *   <li>{@link #GAS}       – gas hob: requires ventilation in the back panel (HDF back = 0mm)</li>
 *   <li>{@link #INDUCTION} – induction or electric-ceramic hob: standard corpus, full HDF back</li>
 * </ul>
 */
public enum CooktopTypeEnum {
    GAS,
    INDUCTION
}
