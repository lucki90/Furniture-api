package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class HingeComponentTest {

    private static final String BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";

    @Nested
    class Builder {

        @Test
        void shouldCreateHingeComponentWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("15.00"))
                    .unit("szt")
                    .build();

            // when
            HingeComponent component = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(BLUM_STANDARD_QUIET)
                    .quantity(4)
                    .additionalInfo(List.of("soft close"))
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("60.00"))
                    .build();

            // then
            assertThat(component.getCategory()).isEqualTo("HINGE");
            assertThat(component.getModel()).isEqualTo("BLUM_STANDARD_QUIET");
            assertThat(component.getQuantity()).isEqualTo(4);
            assertThat(component.getAdditionalInfo()).containsExactly("soft close");
            assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("60.00"));
        }

        @Test
        void shouldCreateHingeComponentWithDefaultValues() {
            // when
            HingeComponent component = HingeComponent.builder().build();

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
            HingeComponent original = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(BLUM_STANDARD_QUIET)
                    .quantity(2)
                    .build();

            // when
            HingeComponent modified = original.toBuilder()
                    .quantity(4)
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(4);
            assertThat(modified.getCategory()).isEqualTo("HINGE");
            assertThat(modified.getModel()).isEqualTo("BLUM_STANDARD_QUIET");
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            HingeComponent original = HingeComponent.builder()
                    .category(ComponentCategoryEnum.HINGE.name())
                    .model(BLUM_STANDARD_QUIET)
                    .quantity(3)
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(HingeComponent.class);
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
            HingeComponent component = HingeComponent.builder().build();
            assertThat(component).isInstanceOf(ComponentDto.class);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            HingeComponent component1 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .build();

            HingeComponent component2 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
            assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentModel() {
            // given
            HingeComponent component1 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .build();

            HingeComponent component2 = HingeComponent.builder()
                    .category("HINGE")
                    .model("GTV_STANDARD_QUIET")
                    .build();

            // then
            assertThat(component1).isNotEqualTo(component2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given
            HingeComponent component1 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .quantity(2)
                    .build();

            HingeComponent component2 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .quantity(4)
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
        }
    }

    @Nested
    class CompareTo {

        @Test
        void shouldCompareByCategory() {
            // given
            HingeComponent component1 = HingeComponent.builder()
                    .category("A_CATEGORY")
                    .model("MODEL")
                    .build();

            HingeComponent component2 = HingeComponent.builder()
                    .category("B_CATEGORY")
                    .model("MODEL")
                    .build();

            // then
            assertThat(component1.compareTo(component2)).isLessThan(0);
        }

        @Test
        void shouldCompareByModelWhenCategoryEqual() {
            // given
            HingeComponent component1 = HingeComponent.builder()
                    .category("HINGE")
                    .model("BLUM_STANDARD_QUIET")
                    .build();

            HingeComponent component2 = HingeComponent.builder()
                    .category("HINGE")
                    .model("GTV_STANDARD_QUIET")
                    .build();

            // then
            assertThat(component1.compareTo(component2)).isLessThan(0);
        }
    }
}
