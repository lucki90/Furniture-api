package pl.lucki.furniture_api.kitchen.domain.project.corner;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.SETTINGS;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.base;
import static pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFixtures.cabinet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@DisplayName("CornerReachResolver i CornerGeometrySettings")
class CornerReachResolverTest {

    @Nested
    @DisplayName("reachMm()")
    class Reach {

        @Test
        @DisplayName("zasięg = głębokość + domyślna grubość frontu")
        void depthPlusDefaultFront() {
            assertThat(CornerReachResolver.reachMm(base("b", 0, 600), SETTINGS)).isEqualTo(578);
        }

        @Test
        @DisplayName("grubość frontu z materiału szafki ma pierwszeństwo przed ustawieniem")
        void cabinetFrontThicknessWins() {
            ProjectCabinetRequest cabinet = base("b", 0, 600);
            MaterialRequest material = new MaterialRequest();
            material.setFrontBoardThickness(22);
            cabinet.setMaterialRequest(material);

            assertThat(CornerReachResolver.reachMm(cabinet, SETTINGS)).isEqualTo(582);
        }

        @Test
        @DisplayName("front wpuszczany nie wystaje przed korpus")
        void insetFrontDoesNotProtrude() {
            ProjectCabinetRequest cabinet = base("b", 0, 600);
            cabinet.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThat(CornerReachResolver.reachMm(cabinet, SETTINGS)).isEqualTo(560);
        }

        @ParameterizedTest
        @EnumSource(value = KitchenCabinetTypeEnum.class, names = {
                "BASE_OPEN", "UPPER_OPEN_SHELF", "BASE_DISHWASHER_FREESTANDING", "BASE_OVEN_FREESTANDING",
                "BASE_FRIDGE_FREESTANDING"})
        @DisplayName("szafki otwarte i wolnostojące AGD nie mają wystającego frontu")
        void noFrontTypes(KitchenCabinetTypeEnum type) {
            ProjectCabinetRequest cabinet = cabinet("c", type, 0, 100, 600, 720, 560);

            assertThat(CornerReachResolver.frontProtrusionMm(cabinet, SETTINGS)).isZero();
        }
    }

    @Nested
    @DisplayName("CornerGeometrySettings.from()")
    class Settings {

        @Test
        @DisplayName("bez ustawień → front 18 mm, luz i blenda 50 mm, wcięcie łyżwy 30 mm")
        void fallbacksWithoutSettings() {
            assertThat(CornerGeometrySettings.from(null)).isEqualTo(new CornerGeometrySettings(18, 50, 50, 30));
        }

        @Test
        @DisplayName("luz narożny pochodzi z ustawienia szerokości blendy")
        void clearanceFromFillerWidth() {
            UserSettingsResponse settings = new UserSettingsResponse();
            settings.setDefaultFrontBoardThickness(19);
            settings.setDefaultFillerWidthMm(40);

            assertThat(CornerGeometrySettings.from(settings)).isEqualTo(new CornerGeometrySettings(19, 40, 40, 30));
        }

        @Test
        @DisplayName("zerowa blenda jest świadomym ustawieniem, a zerowy front — brakiem wartości")
        void zeroFillerKeptZeroFrontFallsBack() {
            UserSettingsResponse settings = new UserSettingsResponse();
            settings.setDefaultFrontBoardThickness(0);
            settings.setDefaultFillerWidthMm(0);

            assertThat(CornerGeometrySettings.from(settings)).isEqualTo(new CornerGeometrySettings(18, 0, 0, 30));
        }

        @Test
        @DisplayName("wcięcie łyżwy z ustawień użytkownika, także zerowe")
        void lyzwaRecessFromSettings() {
            UserSettingsResponse settings = new UserSettingsResponse();
            settings.setCountertopLyzwaRecessMm(25);
            UserSettingsResponse zero = new UserSettingsResponse();
            zero.setCountertopLyzwaRecessMm(0);

            assertThat(CornerGeometrySettings.from(settings).lyzwaRecessMm()).isEqualTo(25);
            assertThat(CornerGeometrySettings.from(zero).lyzwaRecessMm()).isZero();
        }
    }
}
