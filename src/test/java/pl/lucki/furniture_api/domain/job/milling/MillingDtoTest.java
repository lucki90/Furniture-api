package pl.lucki.furniture_api.domain.job.milling;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;

class MillingDtoTest {

    @Nested
    class Builder {

        @Test
        void shouldCreateMillingDtoWithAllFields() {
            // given/when
            MillingDto millingDto = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.HINGE_MILLING.name())
                    .quantity(4.0)
                    .additionalInfo(List.of("info"))
                    .build();

            // then
            assertThat(millingDto.getCategory()).isEqualTo("MILLING");
            assertThat(millingDto.getType()).isEqualTo("HINGE_MILLING");
            assertThat(millingDto.getQuantity()).isEqualTo(4.0);
            assertThat(millingDto.getAdditionalInfo()).containsExactly("info");
        }

        @Test
        void shouldCreateMillingDtoWithDefaultQuantity() {
            // given/when
            MillingDto millingDto = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.GROOVE_FOR_HDF.name())
                    .build();

            // then
            assertThat(millingDto.getQuantity()).isEqualTo(0.0);
        }

        @Test
        void shouldCreateMillingDtoWithDefaultTotalPrice() {
            // given/when
            MillingDto millingDto = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.GROOVE_FOR_HDF.name())
                    .build();

            // then
            assertThat(millingDto.getTotalPrice()).isEqualTo(BigDecimal.ZERO);
        }

        @Test
        void shouldCreateGrooveMillingDto() {
            // given/when
            MillingDto millingDto = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.GROOVE_FOR_HDF.name())
                    .quantity(2.0)
                    .build();

            // then
            assertThat(millingDto.getType()).isEqualTo("GROOVE_FOR_HDF");
        }

        @Test
        void shouldCreateHingeMillingDto() {
            // given/when
            MillingDto millingDto = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.HINGE_MILLING.name())
                    .quantity(6.0)
                    .build();

            // then
            assertThat(millingDto.getType()).isEqualTo("HINGE_MILLING");
        }
    }

    @Nested
    class ToBuilder {

        @Test
        void shouldCreateCopyWithModifications() {
            // given
            MillingDto original = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.HINGE_MILLING.name())
                    .quantity(4.0)
                    .build();

            // when
            MillingDto modified = original.toBuilder()
                    .quantity(8.0)
                    .build();

            // then
            assertThat(modified.getQuantity()).isEqualTo(8.0);
            assertThat(modified.getCategory()).isEqualTo("MILLING"); // unchanged
            assertThat(modified.getType()).isEqualTo("HINGE_MILLING"); // unchanged
        }
    }

    @Nested
    class CopyMethod {

        @Test
        void shouldCreateDeepCopy() {
            // given
            MillingDto original = MillingDto.builder()
                    .category(JobCategoryEnum.MILLING.name())
                    .type(MillingTypeEnum.HINGE_MILLING.name())
                    .quantity(4.0)
                    .additionalInfo(List.of("info"))
                    .build();

            // when
            JobDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(MillingDto.class);
            assertThat(copy).isNotSameAs(original);
            assertThat(copy.getCategory()).isEqualTo(original.getCategory());
            assertThat(copy.getType()).isEqualTo(original.getType());
            assertThat(copy.getQuantity()).isEqualTo(original.getQuantity());
        }

        @Test
        void shouldReturnMillingDtoType() {
            // given
            MillingDto original = MillingDto.builder()
                    .type(MillingTypeEnum.GROOVE_FOR_HDF.name())
                    .build();

            // when
            JobDto copy = original.copy();

            // then
            assertThat(copy).isInstanceOf(MillingDto.class);
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendJobDto() {
            // given
            MillingDto millingDto = MillingDto.builder().build();

            // then
            assertThat(millingDto).isInstanceOf(JobDto.class);
        }

        @Test
        void shouldHaveAccessToInheritedFields() {
            // given
            PriceEntryDto priceEntry = PriceEntryDto.builder()
                    .price(new BigDecimal("5.00"))
                    .unit("szt")
                    .build();

            MillingDto millingDto = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .quantity(4.0)
                    .priceEntry(priceEntry)
                    .totalPrice(new BigDecimal("20.00"))
                    .build();

            // then
            assertThat(millingDto.getCategory()).isEqualTo("MILLING");
            assertThat(millingDto.getType()).isEqualTo("HINGE_MILLING");
            assertThat(millingDto.getQuantity()).isEqualTo(4.0);
            assertThat(millingDto.getPriceEntry()).isEqualTo(priceEntry);
            assertThat(millingDto.getTotalPrice()).isEqualTo(new BigDecimal("20.00"));
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenSameValues() {
            // given
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .additionalInfo(List.of("info"))
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .additionalInfo(List.of("info"))
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
            assertThat(dto1.hashCode()).isEqualTo(dto2.hashCode());
        }

        @Test
        void shouldNotBeEqualWhenDifferentCategory() {
            // given
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("BOARD_CUTTING")
                    .type("HINGE_MILLING")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void shouldNotBeEqualWhenDifferentType() {
            // given
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("GROOVE_FOR_HDF")
                    .build();

            // then
            assertThat(dto1).isNotEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeQuantity() {
            // given - per @EqualsAndHashCode.Exclude in JobDto
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .quantity(4.0)
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .quantity(8.0)
                    .build();

            // then
            assertThat(dto1).isEqualTo(dto2);
        }

        @Test
        void equalityShouldExcludeTotalPrice() {
            // given - per @EqualsAndHashCode.Exclude in JobDto
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .totalPrice(new BigDecimal("20.00"))
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .totalPrice(new BigDecimal("40.00"))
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
            MillingDto dto1 = MillingDto.builder()
                    .category("A_CATEGORY")
                    .type("TYPE")
                    .build();

            MillingDto dto2 = MillingDto.builder()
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
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("GROOVE_FOR_HDF")
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isLessThan(0);
        }

        @Test
        void shouldReturnZeroForEqualDtos() {
            // given
            MillingDto dto1 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .additionalInfo(List.of("info"))
                    .build();

            MillingDto dto2 = MillingDto.builder()
                    .category("MILLING")
                    .type("HINGE_MILLING")
                    .additionalInfo(List.of("info"))
                    .build();

            // then
            assertThat(dto1.compareTo(dto2)).isZero();
        }
    }
}
