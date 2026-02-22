package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class LiftComponentTest {

    @Nested
    class Builder {

        @Test
        void shouldCreateLiftComponentWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("25.00"))
                    .unit("szt")
                    .build();

            // when
            LiftComponent component = LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model("GTV_80N")
                    .quantity(2)
                    .force("80N")
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("50.00"))
                    .build();

            // then
            assertThat(component.getCategory()).isEqualTo("LIFT");
            assertThat(component.getModel()).isEqualTo("GTV_80N");
            assertThat(component.getQuantity()).isEqualTo(2);
            assertThat(component.getForce()).isEqualTo("80N");
            assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("50.00"));
        }

        @Test
        void shouldCreateLiftComponentWithDefaultValues() {
            // when
            LiftComponent component = LiftComponent.builder().build();

            // then
            assertThat(component.getQuantity()).isZero();
            assertThat(component.getTotalPrice()).isEqualTo(BigDecimal.ZERO);
            assertThat(component.getForce()).isNull();
        }

        @Test
        void shouldCreateLiftComponentWithForceOnly() {
            // when
            LiftComponent component = LiftComponent.builder()
                    .force("100N")
                    .build();

            // then
            assertThat(component.getForce()).isEqualTo("100N");
        }
    }

    @Nested
    class ToBuilder {

        @Test
        void shouldCreateCopyWithModifications() {
            // given
            LiftComponent original = LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model("GTV_60N")
                    .quantity(2)
                    .force("60N")
                    .build();

            // when
            LiftComponent modified = original.toBuilder()
                    .force("80N")
                    .model("GTV_80N")
                    .build();

            // then
            assertThat(modified.getForce()).isEqualTo("80N");
            assertThat(modified.getModel()).isEqualTo("GTV_80N");
            assertThat(modified.getCategory()).isEqualTo("LIFT");
            assertThat(modified.getQuantity()).isEqualTo(2);
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            LiftComponent original = LiftComponent.builder()
                    .category(ComponentCategoryEnum.LIFT.name())
                    .model("GTV_80N")
                    .quantity(2)
                    .force("80N")
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(LiftComponent.class);
            assertThat(copy).isNotSameAs(original);
            assertThat(copy.getCategory()).isEqualTo(original.getCategory());
            assertThat(copy.getModel()).isEqualTo(original.getModel());
            assertThat(copy.getQuantity()).isEqualTo(original.getQuantity());
            assertThat(((LiftComponent) copy).getForce()).isEqualTo(original.getForce());
        }

        @Test
        void shouldPreserveForceField() {
            // given
            LiftComponent original = LiftComponent.builder()
                    .force("120N")
                    .build();

            // when
            LiftComponent copy = (LiftComponent) original.copy();

            // then
            assertThat(copy.getForce()).isEqualTo("120N");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendComponentDto() {
            LiftComponent component = LiftComponent.builder().build();
            assertThat(component).isInstanceOf(ComponentDto.class);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            LiftComponent component1 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_80N")
                    .force("80N")
                    .build();

            LiftComponent component2 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_80N")
                    .force("80N")
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
            assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentModel() {
            // given
            LiftComponent component1 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_60N")
                    .build();

            LiftComponent component2 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_80N")
                    .build();

            // then
            assertThat(component1).isNotEqualTo(component2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given
            LiftComponent component1 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_80N")
                    .quantity(1)
                    .build();

            LiftComponent component2 = LiftComponent.builder()
                    .category("LIFT")
                    .model("GTV_80N")
                    .quantity(2)
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
        }
    }

    @Nested
    class ForceField {

        @Test
        void shouldStoreForceValue() {
            // when
            LiftComponent component = LiftComponent.builder()
                    .force("150N")
                    .build();

            // then
            assertThat(component.getForce()).isEqualTo("150N");
        }

        @Test
        void shouldAllowNullForce() {
            // when
            LiftComponent component = LiftComponent.builder()
                    .force(null)
                    .build();

            // then
            assertThat(component.getForce()).isNull();
        }

        @Test
        void shouldSetForceViaSetter() {
            // given
            LiftComponent component = LiftComponent.builder().build();

            // when
            component.setForce("100N");

            // then
            assertThat(component.getForce()).isEqualTo("100N");
        }
    }
}
