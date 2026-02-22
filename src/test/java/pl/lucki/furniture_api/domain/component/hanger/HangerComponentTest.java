package pl.lucki.furniture_api.domain.component.hanger;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class HangerComponentTest {

    private static final String BLUM_STANDARD = "BLUM_STANDARD";

    @Nested
    class Builder {

        @Test
        void shouldCreateHangerComponentWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("8.00"))
                    .unit("szt")
                    .build();

            // when
            HangerComponent component = HangerComponent.builder()
                    .category(ComponentCategoryEnum.HANGER.name())
                    .model(BLUM_STANDARD)
                    .quantity(2)
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("16.00"))
                    .build();

            // then
            assertThat(component.getCategory()).isEqualTo("HANGER");
            assertThat(component.getModel()).isEqualTo("BLUM_STANDARD");
            assertThat(component.getQuantity()).isEqualTo(2);
            assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("16.00"));
        }

        @Test
        void shouldCreateHangerComponentWithDefaultValues() {
            // when
            HangerComponent component = HangerComponent.builder().build();

            // then
            assertThat(component.getQuantity()).isZero();
            assertThat(component.getTotalPrice()).isEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    class ToBuilder {

        @Test
        void shouldCreateCopyWithModifications() {
            // given
            HangerComponent original = HangerComponent.builder()
                    .category(ComponentCategoryEnum.HANGER.name())
                    .model(BLUM_STANDARD)
                    .quantity(2)
                    .build();

            // when
            HangerComponent modified = original.toBuilder()
                    .quantity(4)
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(4);
            assertThat(modified.getCategory()).isEqualTo("HANGER");
            assertThat(modified.getModel()).isEqualTo("BLUM_STANDARD");
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            HangerComponent original = HangerComponent.builder()
                    .category(ComponentCategoryEnum.HANGER.name())
                    .model(BLUM_STANDARD)
                    .quantity(2)
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(HangerComponent.class);
            assertThat(copy).isNotSameAs(original);
            assertThat(copy.getCategory()).isEqualTo(original.getCategory());
            assertThat(copy.getModel()).isEqualTo(original.getModel());
            assertThat(copy.getQuantity()).isEqualTo(original.getQuantity());
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendComponentDto() {
            HangerComponent component = HangerComponent.builder().build();
            assertThat(component).isInstanceOf(ComponentDto.class);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            HangerComponent component1 = HangerComponent.builder()
                    .category("HANGER")
                    .model("BLUM_STANDARD")
                    .build();

            HangerComponent component2 = HangerComponent.builder()
                    .category("HANGER")
                    .model("BLUM_STANDARD")
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
            assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given
            HangerComponent component1 = HangerComponent.builder()
                    .category("HANGER")
                    .model("BLUM_STANDARD")
                    .quantity(2)
                    .build();

            HangerComponent component2 = HangerComponent.builder()
                    .category("HANGER")
                    .model("BLUM_STANDARD")
                    .quantity(4)
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
        }
    }

    @Nested
    class HangerUseCases {

        @Test
        void shouldRepresentStandardWallHangers() {
            // given - hanging cabinet typically has 2 hangers
            HangerComponent component = HangerComponent.builder()
                    .category(ComponentCategoryEnum.HANGER.name())
                    .model(BLUM_STANDARD)
                    .quantity(2)
                    .build();

            // then
            assertThat(component.getQuantity()).isEqualTo(2);
            assertThat(component.getModel()).isEqualTo("BLUM_STANDARD");
        }
    }
}
