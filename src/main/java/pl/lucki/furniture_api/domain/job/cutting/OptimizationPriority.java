package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Co jest ważniejsze przy wyborze rozkroju — materiał, robocizna czy koszt arkusza.
 *
 * <p>Każdy priorytet to <b>porządek leksykograficzny</b>: kolejne kryterium rozstrzyga dopiero wtedy, gdy poprzednie
 * dały remis. Dlatego lepszy uzysk nigdy nie „przegłosuje" dodatkowego arkusza — najpierw musi się zgodzić liczba
 * arkuszy, dopiero potem porównujemy odpad. Kryteria są całkowitoliczbowe, więc remis jest tu realny, a nie teoretyczny
 * jak przy porównywaniu ułamków.</p>
 *
 * <ul>
 *   <li>{@link #LEAST_WASTE} — liczba arkuszy, potem odpad, potem długość cięcia; domyślny, bo materiał jest
 *       najdroższym składnikiem rozkroju.</li>
 *   <li>{@link #FEWEST_CUTS} — liczba arkuszy, potem liczba cięć, potem długość cięcia; dla warsztatu, w którym wąskim
 *       gardłem jest czas pracy przy pile, a nie cena płyty.</li>
 *   <li>{@link #SMALLER_SHEETS} — pole zużytych arkuszy, potem odpad; sensowny przy niejednorodnej puli, gdzie zamiast
 *       liczby sztuk liczy się to, ile materiału realnie schodzi z magazynu.</li>
 * </ul>
 */
public enum OptimizationPriority {
    LEAST_WASTE,
    FEWEST_CUTS,
    SMALLER_SHEETS;

    /** Priorytet użyty, gdy ustawienia nie wskazują żadnego — oszczędność materiału. */
    public static OptimizationPriority defaultPriority() {
        return LEAST_WASTE;
    }

    /** Zwraca priorytet o podanej nazwie albo {@link #defaultPriority()}, gdy nazwa jest pusta lub nieznana. */
    public static OptimizationPriority fromString(String value) {
        if (value == null) {
            return defaultPriority();
        }
        try {
            return valueOf(value);
        } catch (IllegalArgumentException e) {
            return defaultPriority();
        }
    }
}
