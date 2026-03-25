package pl.lucki.furniture_api.domain.board.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BoardNameEnumTest {

    @Nested
    class GrainDirectionSensitive {

        @Test
        void frontsShouldBeGrainSensitive() {
            assertThat(BoardNameEnum.FRONT_NAME.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.FRONT_DRAWER_NAME.isGrainDirectionSensitive()).isTrue();
        }

        @Test
        void visibleSideShouldBeGrainSensitive() {
            assertThat(BoardNameEnum.SIDE_NAME.isGrainDirectionSensitive()).isTrue();
        }

        @Test
        void wreathsShouldBeGrainSensitive() {
            assertThat(BoardNameEnum.WREATH_NAME.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.TOP_WREATH_NAME.isGrainDirectionSensitive()).isTrue();
        }

        @Test
        void shelfShouldBeGrainSensitive() {
            assertThat(BoardNameEnum.SHELF_NAME.isGrainDirectionSensitive()).isTrue();
        }

        @Test
        void decorativeApronsShouldBeGrainSensitive() {
            assertThat(BoardNameEnum.SINK_APRON.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.OVEN_APRON.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.OVEN_TRAY_FRONT.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.HOOD_SCREEN.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.BIFOLD_INNER_FRONT.isGrainDirectionSensitive()).isTrue();
            assertThat(BoardNameEnum.BLIND_PANEL.isGrainDirectionSensitive()).isTrue();
        }

        @Test
        void hdfShouldNotBeGrainSensitive() {
            assertThat(BoardNameEnum.HDF_NAME.isGrainDirectionSensitive()).isFalse();
        }

        @Test
        void drawerInternalsShouldNotBeGrainSensitive() {
            assertThat(BoardNameEnum.BASE_DRAWER_NAME.isGrainDirectionSensitive()).isFalse();
            assertThat(BoardNameEnum.BACK_DRAWER_NAME.isGrainDirectionSensitive()).isFalse();
            assertThat(BoardNameEnum.FRONT_SUPPORTER_DRAWER_NAME.isGrainDirectionSensitive()).isFalse();
            assertThat(BoardNameEnum.SIDE_DRAWER_NAME.isGrainDirectionSensitive()).isFalse();
        }

        @Test
        void structuralInternalsShouldNotBeGrainSensitive() {
            assertThat(BoardNameEnum.SEGMENT_DIVIDER_NAME.isGrainDirectionSensitive()).isFalse();
            assertThat(BoardNameEnum.CORNER_PANEL.isGrainDirectionSensitive()).isFalse();
        }

        @Test
        void allEnumValuesShouldHaveExplicitAnswer() {
            // Ensure no enum value falls through to an unhandled case in the switch
            for (BoardNameEnum value : BoardNameEnum.values()) {
                // Should not throw SwitchCaseError or similar
                boolean result = value.isGrainDirectionSensitive();
                assertThat(result).isIn(true, false);
            }
        }
    }
}
