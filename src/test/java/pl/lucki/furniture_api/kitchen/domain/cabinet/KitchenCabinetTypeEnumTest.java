package pl.lucki.furniture_api.kitchen.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("KitchenCabinetTypeEnum Tests")
class KitchenCabinetTypeEnumTest {

    @Nested
    @DisplayName("isFreestandingAppliance()")
    class IsFreestandingAppliance {

        @Test
        @DisplayName("should return true for BASE_DISHWASHER_FREESTANDING")
        void shouldReturnTrueForDishwasherFreestanding() {
            assertThat(KitchenCabinetTypeEnum.BASE_DISHWASHER_FREESTANDING.isFreestandingAppliance()).isTrue();
        }

        @Test
        @DisplayName("should return true for BASE_OVEN_FREESTANDING")
        void shouldReturnTrueForOvenFreestanding() {
            assertThat(KitchenCabinetTypeEnum.BASE_OVEN_FREESTANDING.isFreestandingAppliance()).isTrue();
        }

        @Test
        @DisplayName("should return true for BASE_FRIDGE_FREESTANDING")
        void shouldReturnTrueForFridgeFreestanding() {
            assertThat(KitchenCabinetTypeEnum.BASE_FRIDGE_FREESTANDING.isFreestandingAppliance()).isTrue();
        }

        @Test
        @DisplayName("should return false for built-in dishwasher (has korpus)")
        void shouldReturnFalseForBuiltInDishwasher() {
            assertThat(KitchenCabinetTypeEnum.BASE_DISHWASHER.isFreestandingAppliance()).isFalse();
        }

        @Test
        @DisplayName("should return false for built-in fridge (has korpus)")
        void shouldReturnFalseForBuiltInFridge() {
            assertThat(KitchenCabinetTypeEnum.BASE_FRIDGE.isFreestandingAppliance()).isFalse();
        }

        @Test
        @DisplayName("should return false for regular base cabinets")
        void shouldReturnFalseForRegularBaseCabinets() {
            assertThat(KitchenCabinetTypeEnum.BASE_ONE_DOOR.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_TWO_DOOR.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_OPEN.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_CARGO.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_SINK.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_COOKTOP.isFreestandingAppliance()).isFalse();
        }

        @Test
        @DisplayName("should return false for TALL_CABINET and upper cabinets")
        void shouldReturnFalseForTallAndUpperCabinets() {
            assertThat(KitchenCabinetTypeEnum.TALL_CABINET.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_ONE_DOOR.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_LIFT_UP.isFreestandingAppliance()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_TWO_DOOR.isFreestandingAppliance()).isFalse();
        }

        @Test
        @DisplayName("should return false for CORNER_CABINET")
        void shouldReturnFalseForCornerCabinet() {
            assertThat(KitchenCabinetTypeEnum.CORNER_CABINET.isFreestandingAppliance()).isFalse();
        }
    }

    @Nested
    @DisplayName("interruptsCountertop()")
    class InterruptsCountertop {

        @Test
        @DisplayName("should return true for TALL_CABINET")
        void shouldReturnTrueForTallCabinet() {
            assertThat(KitchenCabinetTypeEnum.TALL_CABINET.interruptsCountertop()).isTrue();
        }

        @Test
        @DisplayName("should return true for BASE_FRIDGE (strefa FULL, brak blatu)")
        void shouldReturnTrueForFridgeBuiltIn() {
            assertThat(KitchenCabinetTypeEnum.BASE_FRIDGE.interruptsCountertop()).isTrue();
        }

        @Test
        @DisplayName("should return true for BASE_FRIDGE_FREESTANDING (stoi między szafkami dolnymi)")
        void shouldReturnTrueForFridgeFreestanding() {
            assertThat(KitchenCabinetTypeEnum.BASE_FRIDGE_FREESTANDING.interruptsCountertop()).isTrue();
        }

        @Test
        @DisplayName("should return false for regular base cabinets with countertop")
        void shouldReturnFalseForRegularBaseCabinets() {
            assertThat(KitchenCabinetTypeEnum.BASE_ONE_DOOR.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_TWO_DOOR.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_OPEN.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_CARGO.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_SINK.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_COOKTOP.interruptsCountertop()).isFalse();
        }

        @Test
        @DisplayName("should return false for BASE_OVEN_FREESTANDING (stoi jak zwykła szafka dolna w BOM)")
        void shouldReturnFalseForOvenFreestanding() {
            assertThat(KitchenCabinetTypeEnum.BASE_OVEN_FREESTANDING.interruptsCountertop()).isFalse();
        }

        @Test
        @DisplayName("should return false for BASE_DISHWASHER and BASE_DISHWASHER_FREESTANDING")
        void shouldReturnFalseForDishwasherTypes() {
            assertThat(KitchenCabinetTypeEnum.BASE_DISHWASHER.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.BASE_DISHWASHER_FREESTANDING.interruptsCountertop()).isFalse();
        }

        @Test
        @DisplayName("should return false for upper cabinets")
        void shouldReturnFalseForUpperCabinets() {
            assertThat(KitchenCabinetTypeEnum.UPPER_ONE_DOOR.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_LIFT_UP.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_TWO_DOOR.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_OPEN_SHELF.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_CASCADE.interruptsCountertop()).isFalse();
            assertThat(KitchenCabinetTypeEnum.UPPER_HOOD.interruptsCountertop()).isFalse();
        }

        @Test
        @DisplayName("should return false for CORNER_CABINET")
        void shouldReturnFalseForCornerCabinet() {
            assertThat(KitchenCabinetTypeEnum.CORNER_CABINET.interruptsCountertop()).isFalse();
        }
    }
}
