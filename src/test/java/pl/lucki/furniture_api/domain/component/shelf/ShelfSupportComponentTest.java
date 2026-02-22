package pl.lucki.furniture_api.domain.component.shelf;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class ShelfSupportComponentTest {

    private static final String STANDARD = "STANDARD";

    @Nested
    class Builder {

        @Test
        void shouldCreateShelfSupportComponentWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("0.50"))
                    .unit("szt")
                    .build();

            // when
            ShelfSupportComponent component = ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                    .model(STANDARD)
                    .quantity(8) // 4 per shelf x 2 shelves
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("4.00"))
                    .build();

            // then
            assertThat(component.getCategory()).isEqualTo("SHELF_SUPPORT");
            assertThat(component.getModel()).isEqualTo("STANDARD");
            assertThat(component.getQuantity()).isEqualTo(8);
            assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("4.00"));
        }

        @Test
        void shouldCreateShelfSupportComponentWithDefaultValues() {
            // when
            ShelfSupportComponent component = ShelfSupportComponent.builder().build();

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
            ShelfSupportComponent original = ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                    .model(STANDARD)
                    .quantity(4)
                    .build();

            // when
            ShelfSupportComponent modified = original.toBuilder()
                    .quantity(8)
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(8);
            assertThat(modified.getCategory()).isEqualTo("SHELF_SUPPORT");
            assertThat(modified.getModel()).isEqualTo("STANDARD");
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            ShelfSupportComponent original = ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                    .model(STANDARD)
                    .quantity(4)
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(ShelfSupportComponent.class);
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
            ShelfSupportComponent component = ShelfSupportComponent.builder().build();
            assertThat(component).isInstanceOf(ComponentDto.class);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            ShelfSupportComponent component1 = ShelfSupportComponent.builder()
                    .category("SHELF_SUPPORT")
                    .model("STANDARD")
                    .build();

            ShelfSupportComponent component2 = ShelfSupportComponent.builder()
                    .category("SHELF_SUPPORT")
                    .model("STANDARD")
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
            assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given
            ShelfSupportComponent component1 = ShelfSupportComponent.builder()
                    .category("SHELF_SUPPORT")
                    .model("STANDARD")
                    .quantity(4)
                    .build();

            ShelfSupportComponent component2 = ShelfSupportComponent.builder()
                    .category("SHELF_SUPPORT")
                    .model("STANDARD")
                    .quantity(8)
                    .build();

            // then
            assertThat(component1).isEqualTo(component2);
        }
    }

    @Nested
    class ShelfSupportUseCases {

        @Test
        void shouldRepresentStandardShelfSupports() {
            // given - each shelf needs 4 supports (one at each corner)
            int shelfCount = 2;
            int supportsPerShelf = 4;

            ShelfSupportComponent component = ShelfSupportComponent.builder()
                    .category(ComponentCategoryEnum.SHELF_SUPPORT.name())
                    .model(STANDARD)
                    .quantity(shelfCount * supportsPerShelf)
                    .build();

            // then
            assertThat(component.getQuantity()).isEqualTo(8);
            assertThat(component.getModel()).isEqualTo("STANDARD");
        }
    }
}
