package pl.lucki.furniture_api.domain.component.veneer;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

class VeneerComponentTest {

  @Nested
  class Builder {

    @Test
    void shouldCreateVeneerComponentWithAllFields() {
      // given
      PriceEntryDto priceEntry = PriceEntryDto.builder()
          .price(new BigDecimal("5.00"))
          .unit("mb")
          .build();

      // when
      VeneerComponent component = VeneerComponent.builder()
          .category(ComponentCategoryEnum.VENEER.name())
          .model(VeneerModelEnum.WHITE_18.name())
          .quantity(2.5)
          .additionalInfo(List.of("18mm thickness"))
          .priceEntry(priceEntry)
          .totalPrice(new BigDecimal("12.50"))
          .build();

      // then
      assertThat(component.getCategory()).isEqualTo("VENEER");
      assertThat(component.getModel()).isEqualTo("WHITE_18");
      assertThat(component.getQuantity()).isEqualTo(2.5);
      assertThat(component.getAdditionalInfo()).containsExactly("18mm thickness");
      assertThat(component.getPriceEntry()).isEqualTo(priceEntry);
      assertThat(component.getTotalPrice()).isEqualTo(new BigDecimal("12.50"));
    }

    @Test
    void shouldCreateVeneerComponentWithDefaultValues() {
      // when
      VeneerComponent component = VeneerComponent.builder().build();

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
      VeneerComponent original = VeneerComponent.builder()
          .category(ComponentCategoryEnum.VENEER.name())
          .model(VeneerModelEnum.BLACK_18.name())
          .quantity(1.5)
          .build();

      // when
      VeneerComponent modified = original.toBuilder()
          .quantity(3.0)
          .model(VeneerModelEnum.BLACK_16.name())
          .build();

      // then
      assertThat(modified.getQuantity()).isEqualTo(3.0);
      assertThat(modified.getModel()).isEqualTo("BLACK_16");
      assertThat(modified.getCategory()).isEqualTo("VENEER");
    }
  }

  @Nested
  class CopyMethod {

    @Test
    void shouldCreateDeepCopy() {
      // given
      VeneerComponent original = VeneerComponent.builder()
          .category(ComponentCategoryEnum.VENEER.name())
          .model(VeneerModelEnum.RED_18.name())
          .quantity(2.0)
          .build();

      // when
      ComponentDto copy = original.copy();

      // then
      assertThat(copy).isInstanceOf(VeneerComponent.class);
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
      VeneerComponent component = VeneerComponent.builder().build();
      assertThat(component).isInstanceOf(ComponentDto.class);
    }
  }

  @Nested
  class Equality {

    @Test
    void shouldBeEqualWhenSameValues() {
      // given
      VeneerComponent component1 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .build();

      VeneerComponent component2 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .build();

      // then
      assertThat(component1).isEqualTo(component2);
      assertThat(component1.hashCode()).isEqualTo(component2.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDifferentModel() {
      // given
      VeneerComponent component1 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .build();

      VeneerComponent component2 = VeneerComponent.builder()
          .category("VENEER")
          .model("BLACK_18")
          .build();

      // then
      assertThat(component1).isNotEqualTo(component2);
    }

    @Test
    void equalityShouldExcludeQuantity() {
      // given
      VeneerComponent component1 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .quantity(1.5)
          .build();

      VeneerComponent component2 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .quantity(3.0)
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
      VeneerComponent component1 = VeneerComponent.builder()
          .category("A_CATEGORY")
          .model("MODEL")
          .build();

      VeneerComponent component2 = VeneerComponent.builder()
          .category("B_CATEGORY")
          .model("MODEL")
          .build();

      // then
      assertThat(component1.compareTo(component2)).isLessThan(0);
    }

    @Test
    void shouldCompareByModelWhenCategoryEqual() {
      // given
      VeneerComponent component1 = VeneerComponent.builder()
          .category("VENEER")
          .model("BLACK_18")
          .build();

      VeneerComponent component2 = VeneerComponent.builder()
          .category("VENEER")
          .model("WHITE_18")
          .build();

      // then
      assertThat(component1.compareTo(component2)).isLessThan(0);
    }
  }

  @Nested
  class VeneerUseCases {

    @Test
    void shouldRepresentEdgeBandingLength() {
      // given - typical edge banding order: 2.5 meters
      VeneerComponent component = VeneerComponent.builder()
          .category(ComponentCategoryEnum.VENEER.name())
          .model(VeneerModelEnum.WHITE_18.name())
          .quantity(2.5) // in meters
          .build();

      // then
      assertThat(component.getQuantity()).isEqualTo(2.5);
      assertThat(component.getModel()).isEqualTo("WHITE_18");
    }

    @Test
    void shouldMatchVeneerToBoard() {
      // given - veneer should match board color and thickness
      String boardColor = "white";
      int boardThickness = 18;
      String veneerKey = boardColor + "_" + boardThickness; // "white_18"

      // when
      VeneerModelEnum veneerModel = VeneerModelEnum.getVeneerModelEnum(veneerKey);

      // then
      assertThat(veneerModel).isEqualTo(VeneerModelEnum.WHITE_18);
    }
  }
}
