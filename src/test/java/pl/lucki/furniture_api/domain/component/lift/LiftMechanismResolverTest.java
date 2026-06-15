package pl.lucki.furniture_api.domain.component.lift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Testy rejestru strategii podnośników ({@link LiftMechanismResolver}).
 *
 * <p>Pokrywa kluczowe gwarancje round-tripu: legacy {@code null} → mechanizm domyślny (GAS_GTV),
 * dopasowanie po typie oraz wykrycie zduplikowanej rejestracji strategii.</p>
 */
class LiftMechanismResolverTest {

    /**
     * Lekki stub strategii — nie używa Mockito, by test pozostał czysto jednostkowy.
     */
    private static LiftMechanismStrategy stub(LiftMechanismTypeEnum type) {
        return new LiftMechanismStrategy() {
            @Override
            public LiftMechanismTypeEnum type() {
                return type;
            }

            @Override
            public List<ComponentDto> calculateLift(LiftCalculationInput input) {
                return List.of(LiftComponent.builder().model(type.name()).build());
            }
        };
    }

    @Test
    void shouldResolveStrategyByType() {
        LiftMechanismStrategy gtv = stub(LiftMechanismTypeEnum.GAS_GTV);
        LiftMechanismStrategy hkS = stub(LiftMechanismTypeEnum.AVENTOS_HK_S);
        LiftMechanismResolver resolver = new LiftMechanismResolver(List.of(gtv, hkS));

        assertThat(resolver.resolve(LiftMechanismTypeEnum.GAS_GTV)).isSameAs(gtv);
        assertThat(resolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_S)).isSameAs(hkS);
    }

    @Test
    void shouldFallBackToDefaultMechanismWhenTypeIsNull() {
        LiftMechanismStrategy gtv = stub(LiftMechanismTypeEnum.GAS_GTV);
        LiftMechanismResolver resolver = new LiftMechanismResolver(List.of(gtv));

        // legacy UPPER_ONE_DOOR + isLiftUp bez jawnego mechanizmu → GAS_GTV
        assertThat(resolver.resolve(null)).isSameAs(gtv);
    }

    @Test
    void shouldThrowWhenNoStrategyRegisteredForRequestedType() {
        LiftMechanismResolver resolver = new LiftMechanismResolver(List.of(stub(LiftMechanismTypeEnum.GAS_GTV)));

        assertThatThrownBy(() -> resolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_TOP))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AVENTOS_HK_TOP");
    }

    @Test
    void shouldThrowOnDuplicateStrategyRegistration() {
        LiftMechanismStrategy first = stub(LiftMechanismTypeEnum.GAS_GTV);
        LiftMechanismStrategy second = stub(LiftMechanismTypeEnum.GAS_GTV);

        assertThatThrownBy(() -> new LiftMechanismResolver(List.of(first, second)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate LiftMechanismStrategy");
    }
}
