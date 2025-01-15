//package pl.lucki.furniture_api.domain;
//
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.junit.jupiter.MockitoExtension;
//import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
//import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;
//import pl.lucki.furniture_api.domain.dto.CabinetRequest;
//import pl.lucki.furniture_api.domain.dto.CabinetResponse;
//import pl.lucki.furniture_api.domain.dto.MaterialRequest;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//@ExtendWith(MockitoExtension.class)
//class AloneStandingCabinetServiceTest {
//
//    @InjectMocks
//    private AloneStandingCabinetService aloneStandingCabinetService;
//
//    @Test
//    void calculateInternal_shouldCalculateCabinetComponents() {
//        // given
//        CabinetRequest cabinetRequest = CabinetRequest.builder()
//                .height(1800)
//                .width(936)
//                .depth(101)
//                .shelfQuantity(2)
//                .materialRequest(MaterialRequest.builder()
//                        .boxBoardThickness(18)
//                        .boxColor("black")
//                        .boxMaterial(MaterialTypeEnum.CHIPBOARD)
//                        .frontBoardThickness(18)
//                        .frontColor("black")
//                        .frontMaterial(MaterialTypeEnum.CHIPBOARD)
//                        .build())
//                .build();
//
//        // when
//        CabinetResponse response = aloneStandingCabinetService.calculateInternal(cabinetRequest);
//
//        // then
//        assertThat(response).isNotNull();
//        assertThat(response.getBoards()).hasSize(7);
//        assertThat(response.getBoards()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SIDE_NAME.getKey()));
//        assertThat(response.getBoards()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.WREATH_NAME.getKey()));
//        assertThat(response.getBoards()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.FRONT_NAME.getKey()));
//        assertThat(response.getBoards()).anyMatch(board -> board.getBoardName().equals(BoardNameEnum.SHELF_NAME.getKey()));
//    }
//
//}
