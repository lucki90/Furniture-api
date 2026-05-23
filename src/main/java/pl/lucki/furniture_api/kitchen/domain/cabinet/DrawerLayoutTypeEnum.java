package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Layout schemes for drawer cabinets (BASE_WITH_DRAWERS).
 *
 * <p>Determines how drawer front heights are calculated by the preparer.</p>
 *
 * <ul>
 *   <li>{@link #EQUAL} — wszystkie szuflady o jednakowej wysokości frontu (domyślnie). Wysokość liczona jako
 *       {@code (H − 2·spaceWreathFront − (qty−1)·horizSpace) / qty}.</li>
 *   <li>{@link #MIXED_LOW_TOP} — 1 niska szuflada na górze (zwykle ~141mm na sztućce / drobne akcesoria) + N wysokich
 *       poniżej. Schemat ergonomiczny zalecany przez książkę "Jak zrobić meble kuchenne na wymiar"
 *       T. Wasiak v.2.3 (str. 40, 43, 165–166). Niska wysokość frontu domyślnie 141mm; wysokie obliczane jako
 *       {@code (H − 141 − qty·horizSpace − 2·spaceWreathFront) / (qty − 1)}.</li>
 *   <li>{@link #CUSTOM} — użytkownik podaje listę wysokości per szuflada w {@code DrawerRequest.drawerFrontDetails}.
 *       Walidacja: liczba wpisów = liczba szuflad; suma wysokości + szczeliny + space-wreath-front = wysokość korpusu;
 *       każda wysokość ≥ 60mm (min praktyczna dla mechanizmów Blum/Hettich).</li>
 * </ul>
 */
public enum DrawerLayoutTypeEnum {
    EQUAL,
    MIXED_LOW_TOP,
    CUSTOM
}
