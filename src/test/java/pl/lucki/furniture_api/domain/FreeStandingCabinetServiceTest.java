package pl.lucki.furniture_api.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.dto.MaterialRequest;
import pl.lucki.furniture_api.domain.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class FreeStandingCabinetServiceTest {

    @InjectMocks
    private FreeStandingCabinetService freeStandingCabinetService;

    @Test
    void calculateInternal_shouldCalculateCabinetComponents() {
        // given
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .height(BigDecimal.valueOf(180))
                .width(BigDecimal.valueOf(93.6))
                .depth(BigDecimal.valueOf(77))
                .shelfQuantity(2)
                .oneFront(true)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(BigDecimal.valueOf(1.8))
                        .boxColor("black")
                        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
                        .frontBoardThickness(BigDecimal.valueOf(1.8))
                        .frontColor("black")
                        .frontMaterial(MaterialTypeEnum.CHIPBOARD)
                        .build())
                .build();

        // when
        CabinetResponse response = freeStandingCabinetService.calculateInternal(cabinetRequest);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getBoardList()).hasSize(7);
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SIDE_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.WREATH_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SHELF_NAME.getName()));
    }

    @Test
    void calculateInternal_shouldCalculateCabinetComponents2() {
        // given
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .height(BigDecimal.valueOf(180))
                .width(BigDecimal.valueOf(93.6))
                .depth(BigDecimal.valueOf(77))
                .shelfQuantity(2)
                .oneFront(false)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(BigDecimal.valueOf(1.8))
                        .boxColor("black")
                        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
                        .frontBoardThickness(BigDecimal.valueOf(1.8))
                        .frontColor("black")
                        .frontMaterial(MaterialTypeEnum.CHIPBOARD)
                        .build())
                .build();

        // when
        CabinetResponse response = freeStandingCabinetService.calculateInternal(cabinetRequest);

        // then
        assertThat(response).isNotNull();
        assertThat(response.getBoardList()).hasSize(8);
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SIDE_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SIDE_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.WREATH_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getName()));
        assertThat(response.getBoardList()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SHELF_NAME.getName()));
    }


}
