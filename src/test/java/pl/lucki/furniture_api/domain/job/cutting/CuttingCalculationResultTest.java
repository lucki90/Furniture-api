package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CuttingCalculationResultTest {

    @Nested
    class RecordBasics {

        @Test
        void shouldCreateResultWithCuttingJobsAndWaste() {
            // given
            CuttingDto cuttingDto = createCuttingDto();
            SheetWasteDto wasteDto = createWasteDto();

            // when
            CuttingCalculationResult result = new CuttingCalculationResult(
                    List.of(cuttingDto),
                    List.of(wasteDto)
            );

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            assertThat(result.wasteComponents()).hasSize(1);
            assertThat(result.cuttingJobs().get(0)).isEqualTo(cuttingDto);
            assertThat(result.wasteComponents().get(0)).isEqualTo(wasteDto);
        }

        @Test
        void shouldBeEqualWhenSameContent() {
            // given
            CuttingDto cuttingDto = createCuttingDto();
            SheetWasteDto wasteDto = createWasteDto();

            CuttingCalculationResult result1 = new CuttingCalculationResult(
                    List.of(cuttingDto),
                    List.of(wasteDto)
            );
            CuttingCalculationResult result2 = new CuttingCalculationResult(
                    List.of(cuttingDto),
                    List.of(wasteDto)
            );

            // then
            assertThat(result1).isEqualTo(result2);
            assertThat(result1.hashCode()).hasSameHashCodeAs(result2.hashCode());
        }

        @Test
        void shouldHandleMultipleCuttingJobs() {
            // given
            CuttingDto cutting1 = createCuttingDto("WHITE", "CHIPBOARD", 18);
            CuttingDto cutting2 = createCuttingDto("BLACK", "MDF", 25);
            SheetWasteDto waste1 = createWasteDto();
            SheetWasteDto waste2 = createWasteDto();

            // when
            CuttingCalculationResult result = new CuttingCalculationResult(
                    List.of(cutting1, cutting2),
                    List.of(waste1, waste2)
            );

            // then
            assertThat(result.cuttingJobs()).hasSize(2);
            assertThat(result.wasteComponents()).hasSize(2);
        }
    }

    @Nested
    class EmptyFactory {

        @Test
        void shouldCreateEmptyResult() {
            // when
            CuttingCalculationResult result = CuttingCalculationResult.empty();

            // then
            assertThat(result.cuttingJobs()).isEmpty();
            assertThat(result.wasteComponents()).isEmpty();
        }

        @Test
        void shouldReturnImmutableEmptyLists() {
            // given
            CuttingCalculationResult result = CuttingCalculationResult.empty();

            // then
            assertThat(result.cuttingJobs()).isUnmodifiable();
            assertThat(result.wasteComponents()).isUnmodifiable();
        }

        @Test
        void shouldBeEqualToOtherEmptyResult() {
            // given
            CuttingCalculationResult empty1 = CuttingCalculationResult.empty();
            CuttingCalculationResult empty2 = CuttingCalculationResult.empty();

            // then
            assertThat(empty1).isEqualTo(empty2);
        }

        @Test
        void emptyResultShouldNotBeNull() {
            // when
            CuttingCalculationResult result = CuttingCalculationResult.empty();

            // then
            assertThat(result).isNotNull();
            assertThat(result.cuttingJobs()).isNotNull();
            assertThat(result.wasteComponents()).isNotNull();
        }
    }

    @Nested
    class ResultContents {

        @Test
        void shouldPreserveOrderOfCuttingJobs() {
            // given
            CuttingDto cutting1 = createCuttingDto("WHITE", "CHIPBOARD", 18);
            CuttingDto cutting2 = createCuttingDto("BLACK", "MDF", 25);
            CuttingDto cutting3 = createCuttingDto("RED", "CHIPBOARD", 16);

            // when
            CuttingCalculationResult result = new CuttingCalculationResult(
                    List.of(cutting1, cutting2, cutting3),
                    List.of()
            );

            // then
            assertThat(result.cuttingJobs()).containsExactly(cutting1, cutting2, cutting3);
        }

        @Test
        void shouldPreserveOrderOfWasteComponents() {
            // given
            SheetWasteDto waste1 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MODEL_1")
                    .quantity(1.5)
                    .build();
            SheetWasteDto waste2 = SheetWasteDto.builder()
                    .category("SHEET_WASTE")
                    .model("MODEL_2")
                    .quantity(2.5)
                    .build();

            // when
            CuttingCalculationResult result = new CuttingCalculationResult(
                    List.of(),
                    List.of(waste1, waste2)
            );

            // then
            assertThat(result.wasteComponents()).containsExactly(waste1, waste2);
        }
    }

    private CuttingDto createCuttingDto() {
        return createCuttingDto("WHITE", "CHIPBOARD", 18);
    }

    private CuttingDto createCuttingDto(String color, String material, int thickness) {
        return CuttingDto.builder()
                .category("BOARD_CUTTING")
                .type("NORMAL_LESS_THAN_20")
                .quantity(5.0)
                .thickness(thickness)
                .color(color)
                .material(material)
                .build();
    }

    private SheetWasteDto createWasteDto() {
        return SheetWasteDto.builder()
                .category("SHEET_WASTE")
                .model("MATERIAL.CHIPBOARD")
                .quantity(1.5)
                .totalPrice(BigDecimal.valueOf(15.0))
                .build();
    }
}
