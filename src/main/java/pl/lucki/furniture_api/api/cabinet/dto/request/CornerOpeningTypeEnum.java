package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Type of door opening for L-shaped (Type A) corner cabinets.
 *
 * <p>Applies to corner cabinets with FIXED_SHELVES, NONE, CAROUSEL_270, or CAROUSEL_360 mechanism
 * (i.e. L-shaped cabinets). Not used for Type B (blind/rectangular) cabinets.</p>
 *
 * <ul>
 *   <li>{@link #TWO_DOORS} - Two standard hinged doors, one per arm. Default option.</li>
 *   <li>{@link #BIFOLD} - Bifold (harmonijka) doors on one arm:
 *       2 panels each = singleFrontWidth/2, connected by bifold hinges.</li>
 *   <li>{@link #BLIND} - One arm has a door (arm A), the other arm (arm B) has no front
 *       (hidden by adjacent cabinet or wall). Uses FrontTypeEnum.ONE_DOOR strategy.
 *       Typical use: upper corner cabinet where arm B is inside the corner.</li>
 * </ul>
 */
public enum CornerOpeningTypeEnum {

    /**
     * Dwie standardowe drzwi — jedna na każdym ramieniu szafki narożnej.
     */
    TWO_DOORS,

    /**
     * Drzwi składane (harmonijka) na jednym ramieniu — 2 panele o szerokości = singleFrontWidth/2.
     * Montowane na zawiasach puszkowych (zewnętrzny) i zawiasach bifold (wewnętrzny).
     */
    BIFOLD,

    /**
     * Jedno ramię z drzwiami (ramię A), drugie ramię (ramię B) bez frontu — zasłonięte przez sąsiednią szafkę lub ścianę.
     * Używany dla górnych szafek narożnych (ślepy narożnik górny).
     * Mapuje na FrontTypeEnum.ONE_DOOR — 1 płyta frontu o szerokości = depth - T - szczeliny.
     */
    BLIND
}
