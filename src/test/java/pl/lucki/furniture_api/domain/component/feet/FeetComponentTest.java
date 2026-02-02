package pl.lucki.furniture_api.domain.component.feet;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

class FeetComponentTest {

  @Nested
  class Builder {

    @Test
    void shouldCreateFeetComponentWithAllFields() {
      // given
      PriceEntryDto priceEntry = PriceEntryDto.builder()
          .price(new BigDecimal("3.00"))
          .unit("szt")
          .build();

      // when
      FeetComponent component = FeetComponent.builder()
          .category(ComponentCategoryEnum.FEET.name())
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
          .quantity(4)
          .priceEntry(priceEntry)
          .totalPrice(new BigDecimal("12.00"))
          .build();

      // then
      assertThat(component.getCategory()).isEqualTo("FEET");
      assertThat(component.getModel()).isEqualTo("KITCHEN_STANDARD");
      assertThat(component.getQuantity()).isEqualTo(4);
      assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
      assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("12.00"));
    }

    @Test
    void shouldCreateFeetComponentWithDefaultValues() {
      // when
      FeetComponent component = FeetComponent.builder().build();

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
      FeetComponent original = FeetComponent.builder()
          .category(ComponentCategoryEnum.FEET.name())
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
          .quantity(4)
          .build();

      // when
      FeetComponent modified = original.toBuilder()
          .quantity(6)
          .build();

      // then
      assertThat(modified.getQuantity()).isEqualTo(6);
      assertThat(modified.getCategory()).isEqualTo("FEET");
      assertThat(modified.getModel()).isEqualTo("KITCHEN_STANDARD");
    }
  }

  @Nested
  class CopyMethod {

    @Test
    void shouldCreateDeepCopy() {
      // given
      FeetComponent original = FeetComponent.builder()
          .category(ComponentCategoryEnum.FEET.name())
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
          .quantity(4)
          .build();

      // when
      ComponentDto copy = original.copy();

      // then
      assertThat(copy).isInstanceOf(FeetComponent.class);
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
      FeetComponent component = FeetComponent.builder().build();
      assertThat(component).isInstanceOf(ComponentDto.class);
    }
  }

  @Nested
  class Equality {

    @Test
    void shouldBeEqualWhenSameValues() {
      // given
      FeetComponent component1 = FeetComponent.builder()
          .category("FEET")
          .model("KITCHEN_STANDARD")
          .build();

      FeetComponent component2 = FeetComponent.builder()
          .category("FEET")
          .model("KITCHEN_STANDARD")
          .build();

      // then
      assertThat(component1).isEqualTo(component2);
      assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
    }

    @Test
    void equalityShouldExcludeQuantity() {
      // given
      FeetComponent component1 = FeetComponent.builder()
          .category("FEET")
          .model("KITCHEN_STANDARD")
          .quantity(4)
          .build();

      FeetComponent component2 = FeetComponent.builder()
          .category("FEET")
          .model("KITCHEN_STANDARD")
          .quantity(6)
          .build();

      // then
      assertThat(component1).isEqualTo(component2);
    }
  }

  @Nested
  class FeetUseCases {

    @Test
    void shouldRepresentStandardKitchenFeet() {
      // given - typical cabinet has 4 feet
      FeetComponent component = FeetComponent.builder()
          .category(ComponentCategoryEnum.FEET.name())
          .model(FeetModelEnum.KITCHEN_STANDARD.name())
          .quantity(4)
          .build();

      // then
      assertThat(component.getQuantity()).isEqualTo(4);
      assertThat(component.getModel()).isEqualTo("KITCHEN_STANDARD");
    }
  }
}
