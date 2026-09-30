package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

class InsetFrontCabinetCalcFormulaTest {

    private InsetFrontCabinetCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new InsetFrontCabinetCalcFormula();
        formula.setSettings(UserDimensionSettings.defaults());
    }

    @Test
    void shouldCalculateReferenceSingleDoorDimensionsWithVeneer() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 1);

        assertThat(formula.singleFrontWidth(request, 2)).isEqualTo(558);
        assertThat(formula.frontHeight(request, 2)).isEqualTo(676);
    }

    @Test
    void shouldCalculateReferenceTwoDoorDimensionsWithVeneer() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 1);

        assertThat(formula.doubleFrontWidths(request, 2)).containsExactly(276, 276);
    }

    @Test
    void shouldCalculateReferenceThreeEqualDrawerFrontsWithVeneerPerFront() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 3);

        assertThat(formula.drawerEqualFrontHeights(request, 2)).containsExactly(222, 222, 222);
    }

    @Test
    void shouldDistributeOddMillimeterAcrossTwoDoorsWithoutLosingIt() {
        CabinetRequest request = request(601, 720, 500, 18, 18, 1);

        List<Integer> rawWidths = formula.doubleFrontWidths(request, 2);

        assertThat(rawWidths).containsExactly(277, 276);
        assertThat(rawWidths.stream().mapToInt(Integer::intValue).sum() + 4).isEqualTo(557);
    }

    @Test
    void shouldDistributeOddMillimeterAcrossEqualDrawersWithoutLosingIt() {
        CabinetRequest request = request(600, 721, 500, 18, 18, 3);

        assertThat(formula.drawerEqualFrontHeights(request, 2)).containsExactly(223, 222, 222);
    }

    @Test
    void shouldCalculateMixedLowTopDrawerLayoutInsideOpening() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 3);

        assertThat(formula.drawerMixedLowTopFrontHeights(request, 2, 141))
                .containsExactly(139, 264, 263);
    }

    @Test
    void shouldKeepCorpusAtFrontPlaneAndRecessShelfBehindInsetFront() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 1);

        assertThat(formula.sideDepth(request)).isEqualTo(499);
        assertThat(formula.wreathDepth(request)).isEqualTo(499);
        assertThat(formula.shelfDepth(request)).isEqualTo(477);
    }

    @Test
    void shouldCombineInsetGeometryWithBottomWreathOnFloorCarcass() {
        InsetFrontCabinetCalcFormula bottomOnFloorInset = new InsetFrontCabinetCalcFormula(
                new BottomWreathOnFloorCalcFormula());
        bottomOnFloorInset.setSettings(UserDimensionSettings.defaults());
        CabinetRequest request = request(600, 720, 500, 18, 18, 1);

        assertThat(bottomOnFloorInset.sideHeight(request)).isEqualTo(700);
        assertThat(bottomOnFloorInset.sideVeneerY()).isEqualTo(1);
        assertThat(bottomOnFloorInset.bottomWreathWidth(request)).isEqualTo(598);
        assertThat(bottomOnFloorInset.bottomWreathVeneerX()).isEqualTo(2);
        assertThat(bottomOnFloorInset.singleFrontWidth(request, 0)).isEqualTo(560);
        assertThat(bottomOnFloorInset.frontHeight(request, 0)).isEqualTo(678);
        assertThat(bottomOnFloorInset.sideDepth(request)).isEqualTo(499);
        assertThat(bottomOnFloorInset.shelfDepth(request)).isEqualTo(477);
    }

    @Test
    void shouldUseOvenLowerSectionAsInsetOpening() {
        InsetFrontCabinetCalcFormula ovenInset = new InsetFrontCabinetCalcFormula(new OvenCabinetCalcFormula());
        ovenInset.setSettings(UserDimensionSettings.defaults());
        CabinetRequest request = request(600, 800, 560, 18, 18, 1);
        request.setOvenApronEnabled(false);

        assertThat(ovenInset.frontHeight(request, 2)).isEqualTo(138);
        assertThat(ovenInset.singleFrontWidth(request, 2)).isEqualTo(558);
    }

    @Test
    void shouldCreateSegmentFormulaForClearOpening() {
        CabinetRequest request = request(600, 2000, 560, 18, 18, 2);
        int topOpening = formula.segmentOpeningHeight(request, 1200, 0);
        int lowerOpening = formula.segmentOpeningHeight(request, 800, 1);

        assertThat(topOpening).isEqualTo(1164);
        assertThat(lowerOpening).isEqualTo(782);
        assertThat(formula.forOpeningHeight(topOpening).frontHeight(request, 2)).isEqualTo(1156);
        assertThat(formula.forOpeningHeight(lowerOpening).drawerEqualFrontHeights(request, 2))
                .containsExactly(385, 384);
    }

    @Test
    void shouldRespectStandardAndGroovedHdfDepthRules() {
        CabinetRequest request = request(600, 720, 500, 18, 18, 1);
        request.setNeedBacks(true);

        assertThat(formula.sideDepth(request)).isEqualTo(496);
        assertThat(formula.wreathDepth(request)).isEqualTo(496);

        request.setBackInGroove(true);
        assertThat(formula.sideDepth(request)).isEqualTo(499);
        assertThat(formula.wreathDepth(request)).isEqualTo(479);
        assertThat(formula.shelfDepth(request)).isEqualTo(457);
    }

    @Test
    void shouldRejectNonPositiveFrontDimension() {
        CabinetRequest request = request(40, 720, 500, 18, 18, 1);

        assertThatThrownBy(() -> formula.singleFrontWidth(request, 2))
                .isInstanceOf(BoardServiceException.class)
                .extracting("code")
                .isEqualTo("ex.cabinet.front.dimension.not.positive");
    }

    private CabinetRequest request(int width, int height, int depth, int boxThickness, int frontThickness,
            int drawerQuantity) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(boxThickness)
                        .frontBoardThickness(frontThickness)
                        .build())
                .drawerRequest(DrawerRequest.builder().drawerQuantity(drawerQuantity).build())
                .build();
    }
}
