package pl.lucki.furniture_api.domain.component.lift;

import java.util.List;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Strategia doboru podnośnika dla frontu otwieranego do góry (klapa, {@code FrontTypeEnum.UPWARDS}).
 *
 * <p>Każdy mechanizm ({@link LiftMechanismTypeEnum}) ma własną logikę doboru siły, liczby jednostek
 * i BOM. Świadomie NIE rozszerzamy {@code GasLiftCalculator} do uniwersalnego silnika — zostaje on wyłącznie
 * kalkulatorem GTV, owiniętym przez {@code GasGtvLiftMechanismStrategy}. Systemy Blum Aventos (HK top / HK-S / HF top)
 * delegują do {@code AventosLiftCalculator}.</p>
 *
 * <p>Strategia może zwrócić więcej niż jeden komponent — np. HF top dokłada do mechanizmu komplet ramion
 * oraz zawiasy górne i środkowe.</p>
 */
public interface LiftMechanismStrategy {

    /**
     * Mechanizm obsługiwany przez tę strategię.
     */
    LiftMechanismTypeEnum type();

    /**
     * Czy front z tym mechanizmem wymaga dodatkowo klasycznych zawiasów (puszek). Domyślnie delegowane do
     * {@link LiftMechanismTypeEnum#requiresClassicHinges()}.
     */
    default boolean requiresClassicHinges() {
        return type().requiresClassicHinges();
    }

    /**
     * Dobiera komplet komponentów podnośnika dla pojedynczego frontu.
     *
     * @param input komplet danych frontu i korpusu
     * @return lista komponentów (mechanizm, a dla HF top również ramiona i zawiasy)
     */
    List<ComponentDto> calculateLift(LiftCalculationInput input);
}
