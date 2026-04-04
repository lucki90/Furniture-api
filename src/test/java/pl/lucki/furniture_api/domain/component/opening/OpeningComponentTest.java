package pl.lucki.furniture_api.domain.component.opening;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class OpeningComponentTest {

    @Nested
    class Builder {

        @Test
        void shouldCreateOpeningComponentWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("10.00"))
                    .unit("szt")
                    .build();

            // when
            OpeningComponent component = OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.name())
                    .model(OpeningModelEnum.HANDLE.name())
                    .quantity(2)
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("20.00"))
                    .build();

            // then
            assertThat(component.getCategory()).isEqualTo("OPENING");
            assertThat(component.getModel()).isEqualTo("HANDLE");
            assertThat(component.getQuantity()).isEqualTo(2);
            assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("20.00"));
        }

        @Test
        void shouldCreateOpeningComponentWithDefaultValues() {
            // when
            OpeningComponent component = OpeningComponent.builder().build();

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
            OpeningComponent original = OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.name())
                    .model(OpeningModelEnum.HANDLE.name())
                    .quantity(1)
                    .build();

            // when
            OpeningComponent modified = original.toBuilder()
                    .quantity(2)
                    .model(OpeningModelEnum.CLICK.name())
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(2);
            assertThat(modified.getModel()).isEqualTo("CLICK");
            assertThat(modified.getCategory()).isEqualTo("OPENING");
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            OpeningComponent original = OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.name())
                    .model(OpeningModelEnum.MILLED.name())
                    .quantity(1.5)
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy)
                    .isInstanceOf(OpeningComponent.class)
                    .isNotSameAs(original)
                    .extracting(ComponentDto::getCategory, ComponentDto::getModel, ComponentDto::getQuantity)
                    .containsExactly(original.getCategory(), original.getModel(), original.getQuantity());
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendComponentDto() {
            OpeningComponent component = OpeningComponent.builder().build();
            assertThat(component).isInstanceOf(ComponentDto.class);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            OpeningComponent component1 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("HANDLE")
                    .build();

            OpeningComponent component2 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("HANDLE")
                    .build();

            // then
            assertThat(component1)
                    .isEqualTo(component2)
                    .hasSameHashCodeAs(component2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentModel() {
            // given
            OpeningComponent component1 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("HANDLE")
                    .build();

            OpeningComponent component2 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("CLICK")
                    .build();

            // then
            assertThat(component1).isNotEqualTo(component2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given
            OpeningComponent component1 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("HANDLE")
                    .quantity(1)
                    .build();

            OpeningComponent component2 = OpeningComponent.builder()
                    .category("OPENING")
                    .model("HANDLE")
                    .quantity(2)
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
        }
    }

    @Nested
    class OpeningUseCases {

        @ParameterizedTest
        @CsvSource({
                "HANDLE, 2.0",
                "CLICK, 1.0",
                "MILLED, 0.75"
        })
        void shouldRepresentOpeningModel(String model, double quantity) {
            OpeningComponent component = OpeningComponent.builder()
                    .category(ComponentCategoryEnum.OPENING.name())
                    .model(model)
                    .quantity(quantity)
                    .build();

            assertThat(component.getModel()).isEqualTo(model);
            assertThat(component.getQuantity()).isEqualTo(quantity);
        }
    }
}
