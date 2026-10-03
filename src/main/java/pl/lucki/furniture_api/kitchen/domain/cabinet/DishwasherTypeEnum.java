package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Szerokość zmywarki do zabudowy w segmencie słupka — wyznacza wymagane światło wnęki
 * ({@link pl.lucki.furniture_api.kitchen.domain.cabinet.tall.ApplianceNicheSpec}).
 *
 * <ul>
 *   <li>{@link #W45} – zmywarka 45 cm.</li>
 *   <li>{@link #W60} – zmywarka 60 cm (domyślna, także dla segmentów zapisanych bez typu).</li>
 * </ul>
 */
public enum DishwasherTypeEnum {
    W45,
    W60
}
