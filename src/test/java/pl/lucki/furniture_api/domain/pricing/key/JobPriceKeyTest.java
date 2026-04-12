package pl.lucki.furniture_api.domain.pricing.key;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

@DisplayName("JobPriceKey Tests")
class JobPriceKeyTest {

    @Nested
    @DisplayName("Construction validation")
    class ConstructionTests {

        @Test
        @DisplayName("Should create key with valid values")
        void shouldCreateWithValidValues() {
            JobPriceKey key = new JobPriceKey(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            assertThat(key.category()).isEqualTo(JobCategoryEnum.BOARD_CUTTING);
            assertThat(key.type()).isEqualTo("NORMAL_LESS_THAN_20");
        }

        @Test
        @DisplayName("Should throw when category is null")
        void shouldThrowWhenCategoryIsNull() {
            assertThatThrownBy(() -> new JobPriceKey(null, "NORMAL_LESS_THAN_20"))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("category cannot be null");
        }

        @Test
        @DisplayName("Should throw when type is null")
        void shouldThrowWhenTypeIsNull() {
            assertThatThrownBy(() -> new JobPriceKey(JobCategoryEnum.BOARD_CUTTING, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("type cannot be null");
        }

        @Test
        @DisplayName("Should throw when type is blank")
        void shouldThrowWhenTypeIsBlank() {
            BaseValidationException exception = assertThrows(
                    BaseValidationException.class,
                    () -> new JobPriceKey(JobCategoryEnum.BOARD_CUTTING, "   "));

            assertEquals("ex.validation.job.price.key.type.blank", exception.getCode());
            assertEquals("type cannot be blank", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("toCategory()")
    class ToCategoryTests {

        @Test
        @DisplayName("Should return category enum name")
        void shouldReturnCategoryName() {
            JobPriceKey key = new JobPriceKey(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            assertThat(key.toCategory()).isEqualTo("BOARD_CUTTING");
        }

        @Test
        @DisplayName("Should return MILLING category name")
        void shouldReturnMillingCategory() {
            JobPriceKey key = new JobPriceKey(JobCategoryEnum.MILLING, "HINGE_MILLING");
            assertThat(key.toCategory()).isEqualTo("MILLING");
        }
    }

    @Nested
    @DisplayName("toVariantKey()")
    class ToVariantKeyTests {

        @Test
        @DisplayName("Should return type as variant key")
        void shouldReturnTypeAsVariantKey() {
            JobPriceKey key = new JobPriceKey(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            assertThat(key.toVariantKey()).isEqualTo("NORMAL_LESS_THAN_20");
        }
    }

    @Nested
    @DisplayName("of() factory")
    class OfFactoryTests {

        @Test
        @DisplayName("Should create key via of() factory")
        void shouldCreateViaOfFactory() {
            JobPriceKey key = JobPriceKey.of(JobCategoryEnum.EDGE_BANDING, "EDGE_BANDING_ABS");
            assertThat(key)
                    .extracting(JobPriceKey::category, JobPriceKey::type)
                    .containsExactly(JobCategoryEnum.EDGE_BANDING, "EDGE_BANDING_ABS");
        }
    }

    @Nested
    @DisplayName("Equality")
    class EqualityTests {

        @Test
        @DisplayName("Same values should be equal")
        void sameValuesShouldBeEqual() {
            JobPriceKey k1 = JobPriceKey.of(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            JobPriceKey k2 = JobPriceKey.of(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            assertThat(k1).isEqualTo(k2)
                    .hasSameHashCodeAs(k2);
        }

        @Test
        @DisplayName("Different type should not be equal")
        void differentTypeShouldNotBeEqual() {
            JobPriceKey k1 = JobPriceKey.of(JobCategoryEnum.BOARD_CUTTING, "NORMAL_LESS_THAN_20");
            JobPriceKey k2 = JobPriceKey.of(JobCategoryEnum.BOARD_CUTTING, "THICK_MORE_THAN_20");
            assertThat(k1).isNotEqualTo(k2);
        }
    }
}
