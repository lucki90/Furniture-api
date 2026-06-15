package pl.lucki.furniture_api.domain.component.lift;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Rejestr strategii podnośników klapy ({@link LiftMechanismStrategy}) indeksowany po {@link LiftMechanismTypeEnum}.
 *
 * <p>Spring wstrzykuje wszystkie zarejestrowane strategie; resolver mapuje typ mechanizmu na konkretną strategię.
 * Brak typu (legacy {@code null}) jest traktowany jako mechanizm domyślny
 * ({@link LiftMechanismTypeEnum#defaultMechanism()} = GAS_GTV) — zachowuje wsteczną kompatybilność dla zapisanych
 * frontów {@code UPWARDS} bez jawnego mechanizmu.</p>
 */
@Component
public class LiftMechanismResolver {

    private final Map<LiftMechanismTypeEnum, LiftMechanismStrategy> strategiesByType =
            new EnumMap<>(LiftMechanismTypeEnum.class);

    public LiftMechanismResolver(List<LiftMechanismStrategy> strategies) {
        for (LiftMechanismStrategy strategy : strategies) {
            LiftMechanismStrategy previous = strategiesByType.put(strategy.type(), strategy);
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate LiftMechanismStrategy for type " + strategy.type()
                                + ": " + previous.getClass().getName() + " vs " + strategy.getClass().getName());
            }
        }
    }

    /**
     * Zwraca strategię dla danego typu mechanizmu; {@code null} → mechanizm domyślny (GAS_GTV).
     *
     * @param type typ mechanizmu (może być {@code null} dla legacy frontów UPWARDS)
     * @return dopasowana strategia
     * @throws IllegalStateException gdy brak zarejestrowanej strategii dla niepustego typu
     */
    public LiftMechanismStrategy resolve(LiftMechanismTypeEnum type) {
        LiftMechanismTypeEnum effectiveType = type != null ? type : LiftMechanismTypeEnum.defaultMechanism();
        LiftMechanismStrategy strategy = strategiesByType.get(effectiveType);
        if (strategy == null) {
            throw new IllegalStateException("No LiftMechanismStrategy registered for type " + effectiveType);
        }
        return strategy;
    }
}
