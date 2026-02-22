package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class CuttingDtoTest {

    @Nested
    class Builder {

        @Test
        void shouldCreateCuttingDtoWithAllFields() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .category(JobCategoryEnum.BOARD_CUTTING.name())
                    .type(CuttingTypeEnum.NORMAL_LESS_THAN_20.name())
                    .quantity(5.0)
                    .additionalInfo(List.of("18 mm", "COLOR.WHITE"))
                    .material("CHIPBOARD")
                    .color("WHITE")
                    .thickness(18)
                    .build();

            // then
            assertThat(cuttingDto.getCategory()).isEqualTo("BOARD_CUTTING");
            assertThat(cuttingDto.getType()).isEqualTo("NORMAL_LESS_THAN_20");
            assertThat(cuttingDto.getQuantity()).isEqualTo(5.0);
            assertThat(cuttingDto.getAdditionalInfo()).containsExactly("18 mm", "COLOR.WHITE");
            assertThat(cuttingDto.getMaterial()).isEqualTo("CHIPBOARD");
            assertThat(cuttingDto.getColor()).isEqualTo("WHITE");
            assertThat(cuttingDto.getThickness()).isEqualTo(18);
        }

        @Test
        void shouldCreateCuttingDtoWithDefaultQuantity() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .category(JobCategoryEnum.BOARD_CUTTING.name())
                    .type(CuttingTypeEnum.NORMAL_LESS_THAN_20.name())
                    .build();

            // then
            assertThat(cuttingDto.getQuantity()).isEqualTo(0.0);
        }

        @Test
        void shouldCreateCuttingDtoWithDefaultTotalPrice() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .category(JobCategoryEnum.BOARD_CUTTING.name())
                    .type(CuttingTypeEnum.NORMAL_LESS_THAN_20.name())
                    .build();

            // then
            assertThat(cuttingDto.getTotalPrice()).isEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    class ToBuilder {

        @Test
        void shouldCreateCopyWithModifications() {
            // given
            CuttingDto original = CuttingDto.builder()
                    .category(JobCategoryEnum.BOARD_CUTTING.name())
                    .type(CuttingTypeEnum.NORMAL_LESS_THAN_20.name())
                    .quantity(5.0)
                    .material("CHIPBOARD")
                    .color("WHITE")
                    .thickness(18)
                    .build();

            // when
            CuttingDto modified = original.toBuilder()
                    .quantity(10.0)
                    .color("BLACK")
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(10.0);
            assertThat(modified.getColor()).isEqualTo("BLACK");
            assertThat(modified.getMaterial()).isEqualTo("CHIPBOARD"); // unchanged
            assertThat(modified.getThickness()).isEqualTo(18); // unchanged
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            CuttingDto original = CuttingDto.builder()
                    .category(JobCategoryEnum.BOARD_CUTTING.name())
                    .type(CuttingTypeEnum.NORMAL_LESS_THAN_20.name())
                    .quantity(5.0)
                    .material("CHIPBOARD")
                    .color("WHITE")
                    .thickness(18)
                    .additionalInfo(List.of("18 mm"))
                    .build();

            // when
            JobDto copy = original.copy();

            // then
            assertThat(copy)
                    .isInstanceOf(CuttingDto.class)
                    .isNotSameAs(original)
                    .extracting(JobDto::getCategory, JobDto::getType, JobDto::getQuantity)
                    .containsExactly(original.getCategory(), original.getType(), original.getQuantity());
        }

        @Test
        void shouldReturnCuttingDtoType() {
            // given
            CuttingDto original = CuttingDto.builder()
                    .material("CHIPBOARD")
                    .build();

            // when
            JobDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(CuttingDto.class);
            CuttingDto cuttingCopy = (CuttingDto) copy;
            assertThat(cuttingCopy.getMaterial()).isEqualTo("CHIPBOARD");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendJobDto() {
            // given
            CuttingDto cuttingDto = CuttingDto.builder().build();

            // then
            assertThat(cuttingDto).isInstanceOf(JobDto.class);
        }

        @Test
        void shouldHaveAccessToInheritedFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("10.00"))
                    .unit("mb")
                    .build();

            CuttingDto cuttingDto = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .quantity(5.0)
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("50.00"))
                    .build();

            // then
            assertThat(cuttingDto.getCategory()).isEqualTo("BOARD_CUTTING");
            assertThat(cuttingDto.getType()).isEqualTo("NORMAL_LESS_THAN_20");
            assertThat(cuttingDto.getQuantity()).isEqualTo(5.0);
            assertThat(cuttingDto.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(cuttingDto.getTotalPrice()).isEqualTo(new BigDecimal("50.00"));
        }
    }

    @Nested
    class CuttingSpecificFields {

        @Test
        void shouldStoreMaterial() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .material("MDF")
                    .build();

            // then
            assertThat(cuttingDto.getMaterial()).isEqualTo("MDF");
        }

        @Test
        void shouldStoreColor() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .color("BLACK")
                    .build();

            // then
            assertThat(cuttingDto.getColor()).isEqualTo("BLACK");
        }

        @Test
        void shouldStoreThickness() {
            // given/when
            CuttingDto cuttingDto = CuttingDto.builder()
                    .thickness(25)
                    .build();

            // then
            assertThat(cuttingDto.getThickness()).isEqualTo(25);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .additionalInfo(List.of("18 mm"))
                    .material("CHIPBOARD")
                    .color("WHITE")
                    .thickness(18)
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .additionalInfo(List.of("18 mm"))
                    .material("CHIPBOARD")
                    .color("WHITE")
                    .thickness(18)
                    .build();

            // then
            assertThat(dto1)
                    .isEqualTo(dto2)
                    .hasSameHashCodeAs(dto2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentCategory() {
            // given
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("MILLING")
                    .type("NORMAL_LESS_THAN_20")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentType() {
            // given
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_MORE_THAN_20")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given - per @EqualsAndHashCode.Exclude in JobDto
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .quantity(5.0)
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .quantity(10.0)
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeTotalPrice() {
            // given - per @EqualsAndHashCode.Exclude in JobDto
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .totalPrice(new BigDecimal("50.00"))
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .totalPrice(new BigDecimal("100.00"))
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
            CuttingDto dto1 = CuttingDto.builder()
                    .category("A_CATEGORY")
                    .type("TYPE")
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("B_CATEGORY")
                    .type("TYPE")
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isLessThan(0);
            assertThat(dto2.compareTo(dto1)).isGreaterThan(0);
        }

        @Test
        void shouldCompareByTypeWhenCategoryEqual() {
            // given
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_MORE_THAN_20")
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isLessThan(0);
        }

        @Test
        void shouldReturnZeroForEqualDtos() {
            // given
            CuttingDto dto1 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            CuttingDto dto2 = CuttingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("NORMAL_LESS_THAN_20")
                    .additionalInfo(List.of("18 mm"))
                    .build();

            // then
            assertThat(dto1).isEqualByComparingTo(dto2);
        }
    }
}
