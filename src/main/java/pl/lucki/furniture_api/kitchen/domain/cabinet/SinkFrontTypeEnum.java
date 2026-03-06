package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Front type variants for the sink cabinet (BASE_SINK).
 *
 * <ul>
 *   <li>{@link #ONE_DOOR} - single door covering the entire sink space</li>
 *   <li>{@link #TWO_DOORS} - two doors split vertically in the middle</li>
 *   <li>{@link #DRAWER} - single drawer front with a drawer system (Antaro/Tandembox recommended)</li>
 * </ul>
 */
public enum SinkFrontTypeEnum {
    ONE_DOOR,
    TWO_DOORS,
    DRAWER
}
