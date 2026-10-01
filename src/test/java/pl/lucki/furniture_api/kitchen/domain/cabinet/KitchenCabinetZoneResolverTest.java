package pl.lucki.furniture_api.kitchen.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;

@DisplayName("KitchenCabinetZoneResolver")
class KitchenCabinetZoneResolverTest {

    private static ProjectCabinetRequest cabinet(KitchenCabinetTypeEnum type) {
        return ProjectCabinetRequest.builder()
                .cabinetId("cab")
                .kitchenCabinetType(type)
                .build();
    }

    private static ProjectCabinetRequest corner(CornerMechanismTypeEnum mechanism, boolean upperCabinet) {
        return ProjectCabinetRequest.builder()
                .cabinetId("corner")
                .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                .cornerRequest(CornerCabinetRequest.builder()
                        .widthA(900)
                        .mechanism(mechanism)
                        .upperCabinet(upperCabinet)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("resolve()")
    class Resolve {

        @Test
        @DisplayName("szafka dolna → BOTTOM")
        void baseCabinet_isBottom() {
            assertThat(KitchenCabinetZoneResolver.resolve(cabinet(KitchenCabinetTypeEnum.BASE_ONE_DOOR)))
                    .isEqualTo(KitchenCabinetZone.BOTTOM);
        }

        @ParameterizedTest
        @EnumSource(value = KitchenCabinetTypeEnum.class, names = {"TALL_CABINET", "BASE_FRIDGE", "PANTRY_PASSAGE"})
        @DisplayName("zabudowa pełnej wysokości → FULL")
        void fullHeightAnchors_areFull(KitchenCabinetTypeEnum type) {
            assertThat(KitchenCabinetZoneResolver.resolve(cabinet(type))).isEqualTo(KitchenCabinetZone.FULL);
        }

        @ParameterizedTest
        @EnumSource(value = KitchenCabinetTypeEnum.class, mode = EnumSource.Mode.MATCH_ALL, names = "UPPER_.*")
        @DisplayName("typy UPPER_* → TOP")
        void upperTypes_areTop(KitchenCabinetTypeEnum type) {
            assertThat(KitchenCabinetZoneResolver.resolve(cabinet(type))).isEqualTo(KitchenCabinetZone.TOP);
        }

        @Test
        @DisplayName("brak typu → BOTTOM (bezpieczny default walidacji)")
        void missingType_isBottom() {
            assertThat(KitchenCabinetZoneResolver.resolve(cabinet(null))).isEqualTo(KitchenCabinetZone.BOTTOM);
        }

        @Test
        @DisplayName("dolna szafka narożna → BOTTOM")
        void baseCorner_isBottom() {
            assertThat(KitchenCabinetZoneResolver.resolve(corner(CornerMechanismTypeEnum.FIXED_SHELVES, false)))
                    .isEqualTo(KitchenCabinetZone.BOTTOM);
        }

        @Test
        @DisplayName("szafka narożna bez cornerRequest → BOTTOM")
        void cornerWithoutRequest_isBottom() {
            assertThat(KitchenCabinetZoneResolver.resolve(cabinet(KitchenCabinetTypeEnum.CORNER_CABINET)))
                    .isEqualTo(KitchenCabinetZone.BOTTOM);
        }

        @ParameterizedTest
        @EnumSource(value = CornerMechanismTypeEnum.class, names = {"FIXED_SHELVES", "NONE", "BLIND_CORNER"})
        @DisplayName("górna szafka narożna z mechanizmem dopuszczonym dla wiszących → TOP")
        void upperCorner_isTop(CornerMechanismTypeEnum mechanism) {
            assertThat(KitchenCabinetZoneResolver.resolve(corner(mechanism, true)))
                    .isEqualTo(KitchenCabinetZone.TOP);
        }

        @Test
        @DisplayName("górna szafka narożna bez mechanizmu → TOP")
        void upperCornerWithoutMechanism_isTop() {
            assertThat(KitchenCabinetZoneResolver.resolve(corner(null, true))).isEqualTo(KitchenCabinetZone.TOP);
        }

        @ParameterizedTest
        @EnumSource(value = CornerMechanismTypeEnum.class,
                names = {"MAGIC_CORNER_COMFORT", "MAGIC_CORNER_STANDARD", "LE_MANS_I", "LE_MANS_II"})
        @DisplayName("Magic Corner / Le Mans z flagą upperCabinet → BOTTOM (normalizacja preparera)")
        void upperSystemCorner_isNormalizedToBottom(CornerMechanismTypeEnum mechanism) {
            assertThat(KitchenCabinetZoneResolver.resolve(corner(mechanism, true)))
                    .isEqualTo(KitchenCabinetZone.BOTTOM);
        }
    }

    @Nested
    @DisplayName("requiresCountertop() / requiresPlinth()")
    class CountertopAndPlinth {

        @Test
        @DisplayName("dolna szafka narożna ma blat i cokół")
        void baseCorner_hasCountertopAndPlinth() {
            ProjectCabinetRequest baseCorner = corner(CornerMechanismTypeEnum.FIXED_SHELVES, false);

            assertThat(KitchenCabinetZoneResolver.requiresCountertop(baseCorner)).isTrue();
            assertThat(KitchenCabinetZoneResolver.requiresPlinth(baseCorner)).isTrue();
        }

        @Test
        @DisplayName("górna szafka narożna nie ma blatu ani cokołu")
        void upperCorner_hasNoCountertopAndNoPlinth() {
            ProjectCabinetRequest upperCorner = corner(CornerMechanismTypeEnum.BLIND_CORNER, true);

            assertThat(KitchenCabinetZoneResolver.requiresCountertop(upperCorner)).isFalse();
            assertThat(KitchenCabinetZoneResolver.requiresPlinth(upperCorner)).isFalse();
            assertThat(KitchenCabinetZoneResolver.isUpper(upperCorner)).isTrue();
        }

        @Test
        @DisplayName("pozostałe typy zachowują reguły z KitchenCabinetTypeEnum")
        void otherTypes_delegateToTypeRules() {
            assertThat(KitchenCabinetZoneResolver.requiresCountertop(cabinet(KitchenCabinetTypeEnum.BASE_SINK)))
                    .isTrue();
            assertThat(KitchenCabinetZoneResolver.requiresCountertop(cabinet(KitchenCabinetTypeEnum.BASE_FRIDGE)))
                    .isFalse();
            assertThat(KitchenCabinetZoneResolver.requiresPlinth(cabinet(KitchenCabinetTypeEnum.TALL_CABINET)))
                    .isTrue();
            assertThat(KitchenCabinetZoneResolver.requiresPlinth(
                    cabinet(KitchenCabinetTypeEnum.BASE_OVEN_FREESTANDING))).isFalse();
            assertThat(KitchenCabinetZoneResolver.requiresCountertop(cabinet(null))).isFalse();
            assertThat(KitchenCabinetZoneResolver.requiresPlinth(cabinet(null))).isFalse();
        }
    }
}
