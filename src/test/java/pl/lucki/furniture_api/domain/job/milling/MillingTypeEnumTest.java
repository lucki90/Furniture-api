package pl.lucki.furniture_api.domain.job.milling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class MillingTypeEnumTest {

    @Nested
    class EnumValues {

        @Test
        void shouldHaveExactlyTwoValues() {
            // when
            MillingTypeEnum[] values = MillingTypeEnum.values();

            // then
            assertThat(values).hasSize(2);
        }

        @Test
        void shouldContainGrooveForHdf() {
            // then
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF).isNotNull();
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF.name()).isEqualTo("GROOVE_FOR_HDF");
        }

        @Test
        void shouldContainHingeMilling() {
            // then
            assertThat(MillingTypeEnum.HINGE_MILLING).isNotNull();
            assertThat(MillingTypeEnum.HINGE_MILLING.name()).isEqualTo("HINGE_MILLING");
        }

        @Test
        void shouldHaveCorrectOrdinalValues() {
            // then
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF.ordinal()).isEqualTo(0);
            assertThat(MillingTypeEnum.HINGE_MILLING.ordinal()).isEqualTo(1);
        }
    }

    @Nested
    class ValueOf {

        @ParameterizedTest
        @EnumSource(MillingTypeEnum.class)
        void shouldReturnEnumForValidName(MillingTypeEnum type) {
            // when
            MillingTypeEnum result = MillingTypeEnum.valueOf(type.name());

            // then
            assertThat(result).isEqualTo(type);
        }

        @Test
        void shouldReturnGrooveForHdfForValidName() {
            // when
            MillingTypeEnum result = MillingTypeEnum.valueOf("GROOVE_FOR_HDF");

            // then
            assertThat(result).isEqualTo(MillingTypeEnum.GROOVE_FOR_HDF);
        }

        @Test
        void shouldReturnHingeMillingForValidName() {
            // when
            MillingTypeEnum result = MillingTypeEnum.valueOf("HINGE_MILLING");

            // then
            assertThat(result).isEqualTo(MillingTypeEnum.HINGE_MILLING);
        }

        @ParameterizedTest
        @ValueSource(strings = {"INVALID", "groove_for_hdf", "hinge_milling", "", "GROOVE", "HINGE"})
        void shouldThrowExceptionForInvalidName(String invalidName) {
            // when/then
            assertThatThrownBy(() -> MillingTypeEnum.valueOf(invalidName))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class EnumBehavior {

        @ParameterizedTest
        @EnumSource(MillingTypeEnum.class)
        void shouldBeComparableToItself(MillingTypeEnum type) {
            // then
            assertThat(type.compareTo(type)).isZero();
        }

        @Test
        void shouldMaintainDeclarationOrder() {
            // when
            MillingTypeEnum[] values = MillingTypeEnum.values();

            // then
            assertThat(values[0]).isEqualTo(MillingTypeEnum.GROOVE_FOR_HDF);
            assertThat(values[1]).isEqualTo(MillingTypeEnum.HINGE_MILLING);
        }

        @Test
        void grooveForHdfShouldComeBeforeHingeMilling() {
            // then
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF.compareTo(MillingTypeEnum.HINGE_MILLING))
                    .isLessThan(0);
        }

        @ParameterizedTest
        @EnumSource(MillingTypeEnum.class)
        void shouldReturnSameInstanceFromValues(MillingTypeEnum type) {
            // when
            MillingTypeEnum fromValues = Arrays.stream(MillingTypeEnum.values())
                    .filter(t -> t == type)
                    .findFirst()
                    .orElseThrow();

            // then
            assertThat(fromValues).isSameAs(type);
        }
    }

    @Nested
    class StringConversion {

        @ParameterizedTest
        @EnumSource(MillingTypeEnum.class)
        void toStringShouldReturnName(MillingTypeEnum type) {
            // then
            assertThat(type.toString()).isEqualTo(type.name());
        }

        @Test
        void nameShouldBeUpperCase() {
            // then
            for (MillingTypeEnum type : MillingTypeEnum.values()) {
                assertThat(type.name()).isEqualTo(type.name().toUpperCase());
            }
        }
    }

    @Nested
    class MillingTypeSemantics {

        @Test
        void grooveForHdfShouldRepresentGrooveMilling() {
            // This test documents the semantic meaning of the enum value
            // GROOVE_FOR_HDF is used for creating grooves to insert HDF back panels
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF.name()).contains("GROOVE");
            assertThat(MillingTypeEnum.GROOVE_FOR_HDF.name()).contains("HDF");
        }

        @Test
        void hingeMillingShouldRepresentHingeCutouts() {
            // This test documents the semantic meaning of the enum value
            // HINGE_MILLING is used for creating circular cutouts for cup hinges
            assertThat(MillingTypeEnum.HINGE_MILLING.name()).contains("HINGE");
            assertThat(MillingTypeEnum.HINGE_MILLING.name()).contains("MILLING");
        }
    }
}
