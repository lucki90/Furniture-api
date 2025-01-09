package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CuttingTypeEnumTest {

    @Test
    void shouldReturnNormalLessThan20ForThicknessLessThanOrEqual20() {
        assertThat(CuttingTypeEnum.getByBoardThickness(10))
                .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);

        assertThat(CuttingTypeEnum.getByBoardThickness(20))
                .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20);
    }

    @Test
    void shouldReturnNormalMoreThan20ForThicknessGreaterThan20() {
        assertThat(CuttingTypeEnum.getByBoardThickness(25))
                .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20);
    }
}
