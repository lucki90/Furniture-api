package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Typ mikrofalówki do zabudowy w segmencie słupka — wyznacza minimalne światło wnęki
 * ({@link pl.lucki.furniture_api.kitchen.domain.cabinet.tall.ApplianceNicheSpec}).
 *
 * <ul>
 *   <li>{@link #M38} – mikrofalówka o wysokości ok. 38 cm (domyślna, także dla segmentów zapisanych bez typu).</li>
 *   <li>{@link #M45} – mikrofalówka kompaktowa o wysokości ok. 45 cm.</li>
 * </ul>
 */
public enum MicrowaveTypeEnum {
    M38,
    M45
}
