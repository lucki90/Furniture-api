package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class SheetWasteDtoTest {

    @Nested
    class Builder {

        @Test
        void shouldCreateSheetWasteDtoWithAllFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("100.00"))
                    .unit("m2")
                    .build();

            // when
            SheetWasteDto wasteDto = SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.name())
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(1.5)
                    .additionalInfo(List.of("18 mm", "COLOR.WHITE"))
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("150.00"))
                    .build();

            // then
            assertThat(wasteDto.getCategory()).isEqualTo("SHEET_WASTE");
            assertThat(wasteDto.getModel()).isEqualTo("MATERIAL.CHIPBOARD");
            assertThat(wasteDto.getQuantity()).isEqualTo(1.5);
            assertThat(wasteDto.getAdditionalInfo()).containsExactly("18 mm", "COLOR.WHITE");
            assertThat(wasteDto.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(wasteDto.getTotalPrice()).isEqualTo(new BigDecimal("150.00"));
        }

        @Test
        void shouldCreateSheetWasteDtoWithDefaultValues() {
            // when
            SheetWasteDto wasteDto = SheetWasteDto.builder().build();

            // then
            assertThat(wasteDto.getQuantity()).isEqualTo(0.0);
            assertThat(wasteDto.getTotalPrice()).isEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    class ToBuilder {

        @Test
        void shouldCreateCopyWithModifications() {
            // given
            SheetWasteDto original = SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.name())
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(1.5)
                    .build();

            // when
            SheetWasteDto modified = original.toBuilder()
                    .quantity(2.5)
                    .model("MATERIAL.MDF")
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(2.5);
            assertThat(modified.getModel()).isEqualTo("MATERIAL.MDF");
            assertThat(modified.getCategory()).isEqualTo("SHEET_WASTE"); // unchanged
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            SheetWasteDto original = SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.name())
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(1.5)
                    .additionalInfo(List.of("18 mm"))
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(SheetWasteDto.class);
            assertThat(copy).isNotSameAs(original);
            assertThat(copy.getCategory()).isEqualTo(original.getCategory());
            assertThat(copy.getModel()).isEqualTo(original.getModel());
            assertThat(copy.getQuantity()).isEqualTo(original.getQuantity());
        }

        @Test
        void shouldReturnSheetWasteDtoType() {
            // given
            SheetWasteDto original = SheetWasteDto.builder()
                    .model("MATERIAL.MDF")
                    .build();

            // when
            ComponentDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(SheetWasteDto.class);
            SheetWasteDto wasteCopy = (SheetWasteDto) copy;
            assertThat(wasteCopy.getModel()).isEqualTo("MATERIAL.MDF");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendComponentDto() {
            // given
            SheetWasteDto wasteDto = SheetWasteDto.builder().build();

            // then
            assertThat(wasteDto).isInstanceOf(ComponentDto.class);
        }

        @Test
        void shouldHaveAccessToInheritedFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("100.00"))
                    .unit("m2")
                    .build();

            SheetWasteDto wasteDto = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(1.5)
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("150.00"))
                    .additionalInfo(List.of("info"))
                    .build();

            // then
            assertThat(wasteDto.getCategory()).isEqualTo("SHEET_WASTE");
            assertThat(wasteDto.getModel()).isEqualTo("MATERIAL.CHIPBOARD");
            assertThat(wasteDto.getQuantity()).isEqualTo(1.5);
            assertThat(wasteDto.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(wasteDto.getTotalPrice()).isEqualTo(new BigDecimal("150.00"));
            assertThat(wasteDto.getAdditionalInfo()).containsExactly("info");
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
            assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentCategory() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("BOARD")
                    .model("MATERIAL.CHIPBOARD")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentModel() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.MDF")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given - per @EqualsAndHashCode.Exclude in ComponentDto
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(1.5)
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(3.0)
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeTotalPrice() {
            // given - per @EqualsAndHashCode.Exclude in ComponentDto
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .totalPrice(new BigDecimal("100.00"))
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .totalPrice(new BigDecimal("200.00"))
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
        }
    }

    @Nested
    class CompareTo {

        @Test
        void shouldCompareByCategory() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("A_CATEGORY")
                    .model("MODEL")
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("B_CATEGORY")
                    .model("MODEL")
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isLessThan(0);
            assertThat(dto2.compareTo(dto1)).isGreaterThan(0);
        }

        @Test
        void shouldCompareByModelWhenCategoryEqual() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.MDF")
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isLessThan(0);
        }

        @Test
        void shouldReturnZeroForEqualDtos() {
            // given
            SheetWasteDto dto1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            SheetWasteDto dto2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MATERIAL.CHIPBOARD")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isZero();
        }
    }

    @Nested
    class WasteSpecificUseCases {

        @Test
        void shouldRepresentSheetWasteFromCutting() {
            // given - typical waste created during board cutting
            PriceEntryDto boardPrice = PriceEntryDto.builder()
                    .price(new BigDecimal("150.00"))
                    .unit("m2")
                    .build();

            // when
            SheetWasteDto wasteDto = SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.name())
                    .model("MATERIAL.CHIPBOARD")
                    .quantity(0.5) // 0.5 m2 of waste
                    .additionalInfo(List.of("18 mm", "COLOR.WHITE"))
                    .priceEntry(boardPrice)
                    .build();

            // then
            assertThat(wasteDto.getCategory()).isEqualTo("SHEET_WASTE");
            assertThat(wasteDto.getModel()).startsWith("MATERIAL.");
            assertThat(wasteDto.getQuantity()).isPositive();
        }

        @Test
        void shouldStoreWastePriceFromOriginalBoard() {
            // given - waste price should match original board price
            BigDecimal originalBoardPrice = new BigDecimal("200.00");
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(originalBoardPrice)
                    .unit("m2")
                    .build();

            // when
            SheetWasteDto wasteDto = SheetWasteDto.builder()
                    .priceEntry(priceEntry)
                    .build();

            // then
            assertThat(wasteDto.getPriceEntry().getPrice()).isEqualTo(originalBoardPrice);
        }
    }
}
