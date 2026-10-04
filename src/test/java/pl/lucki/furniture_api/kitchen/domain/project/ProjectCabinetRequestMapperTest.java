package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

/**
 * Szafka z kontraktu projektu jako request kalkulacji: cokół ściany i front domyślny dostaje tylko przejście
 * spiżarniowe.
 */
@DisplayName("ProjectCabinetRequestMapper")
class ProjectCabinetRequestMapperTest {

    private static ProjectCabinetRequest cabinet(KitchenCabinetTypeEnum type) {
        ProjectCabinetRequest request = new ProjectCabinetRequest();
        request.setKitchenCabinetType(type);
        request.setWidth(600);
        request.setHeight(720);
        request.setDepth(500);
        return request;
    }

    @Test
    @DisplayName("zwykła szafka: wymiary z kontraktu, bez frontu z typu i bez cokołu ściany")
    void regularCabinet() {
        CabinetRequest request = ProjectCabinetRequestMapper.toCabinetRequest(
                cabinet(KitchenCabinetTypeEnum.BASE_ONE_DOOR), UserDimensionSettings.defaults(), 100, 40);

        assertThat(request.getWidth()).isEqualTo(600);
        assertThat(request.getFrontType()).isNull();
        assertThat(request.getAttachedPlinthHeightMm()).isNull();
        assertThat(request.getAttachedPlinthSetbackMm()).isNull();
    }

    @Test
    @DisplayName("przejście spiżarniowe: front domyślnie dwoje drzwi, cokół ściany; bez cokołu cofnięcie 0")
    void pantryPassage() {
        CabinetRequest withPlinth = ProjectCabinetRequestMapper.toCabinetRequest(
                cabinet(KitchenCabinetTypeEnum.PANTRY_PASSAGE), UserDimensionSettings.defaults(), 100, 40);
        CabinetRequest withoutPlinth = ProjectCabinetRequestMapper.toCabinetRequest(
                cabinet(KitchenCabinetTypeEnum.PANTRY_PASSAGE), UserDimensionSettings.defaults(), 0, 40);

        assertThat(withPlinth.getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        assertThat(withPlinth.getAttachedPlinthHeightMm()).isEqualTo(100);
        assertThat(withPlinth.getAttachedPlinthSetbackMm()).isEqualTo(40);
        assertThat(withoutPlinth.getAttachedPlinthSetbackMm()).isZero();
    }
}
