package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Strefa montażu szafki na ścianie kuchni.
 *
 * <ul>
 *   <li>{@link #BOTTOM} — szafka stojąca (na cokole lub wolnostojąca) pod blatem,</li>
 *   <li>{@link #TOP} — szafka wisząca,</li>
 *   <li>{@link #FULL} — zabudowa pełnej wysokości (słupek, lodówka w zabudowie, przejście spiżarniane).</li>
 * </ul>
 *
 * <p>Spójne z frontendem: {@code CabinetZone} i {@code getCabinetZone()} w {@code kitchen-state.model.ts}.</p>
 */
public enum KitchenCabinetZone {
    BOTTOM,
    TOP,
    FULL
}
