package pl.lucki.furniture_api.kitchen.domain.project.corner;

import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZone;

/**
 * Poziom, na którym sprawdzane są kolizje w narożniku.
 *
 * <ul>
 *   <li>{@link #BASE} — szafki stojące: strefy {@code BOTTOM} i {@code FULL},</li>
 *   <li>{@link #UPPER} — szafki wiszące: strefy {@code TOP} i {@code FULL}.</li>
 * </ul>
 *
 * <p>Zabudowa pełnej wysokości należy do obu poziomów.</p>
 */
public enum CornerLevel {
    BASE,
    UPPER;

    public boolean contains(KitchenCabinetZone zone) {
        if (zone == KitchenCabinetZone.FULL) {
            return true;
        }
        return this == BASE ? zone == KitchenCabinetZone.BOTTOM : zone == KitchenCabinetZone.TOP;
    }
}
