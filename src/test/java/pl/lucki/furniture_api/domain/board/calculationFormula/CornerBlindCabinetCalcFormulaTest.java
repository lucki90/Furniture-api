package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Testy {@link CornerBlindCabinetCalcFormula} — formuła ślepego narożnika (Type B).
 *
 * <p>Pokrywają lukę regresyjną po Fazie 1 systemów narożnych: podział frontu ślepego na FS1
 * (widoczna część, materiał frontu) + FS2 (ukryta część, materiał korpusu) — książka Wasiak v.2.3 str. 169. Wcześniej
 * formuła nie miała żadnego dedykowanego testu jednostkowego.</p>
 *
 * <p>Wartości oczekiwane wyliczone z {@code UserDimensionSettings.defaults()}:
 * veneer=1, spaceBetweenSideAndFront=2, verticallySpaceBetweenTwoFronts=4, spaceBetweenWreathAndFront=3, frontShift=2,
 * hdfThickness=3, frontBoardThickness=18.</p>
 */
@DisplayName("CornerBlindCabinetCalcFormula — Type B (ślepy narożnik), split FS1/FS2")
class CornerBlindCabinetCalcFormulaTest {

    private CornerBlindCabinetCalcFormula formula;

    @BeforeEach
    void setUp() {
        formula = new CornerBlindCabinetCalcFormula();
    }

    /**
     * Type B: request.width == widthA (preparer ustawia width=widthA), depth=510 stałe.
     *
     * @param frontUchylnyWidthMm szerokość frontu uchylnego (Y); null → fallback
     * @param fs1Mm               blindPanelVisibleWidthMm (FS1); null → split wyłączony
     */
    private CabinetRequest buildRequest(int width, Integer frontUchylnyWidthMm, Integer fs1Mm,
            boolean varnished, boolean needBacks) {
        return CabinetRequest.builder()
                .width(width)
                .height(720)
                .depth(510)
                .needBacks(needBacks)
                .varnishedFront(varnished)
                .cornerRequest(CornerCabinetRequest.builder()
                        .widthA(width)
                        .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                        .frontUchylnyWidthMm(frontUchylnyWidthMm)
                        .blindPanelVisibleWidthMm(fs1Mm)
                        .build())
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .frontBoardThickness(18)
                        .boxColor("BODY").boxVeneerColor("BODY_V").boxMaterial("CHIPBOARD")
                        .frontColor("RAL9016").frontVeneerColor("RAL_V").frontMaterial("MDF")
                        .build())
                .build();
    }

    // ==================== TYPE FLAGS ====================

    @Test
    @DisplayName("isCornerBlind() == true, isCornerLShaped() == false")
    void shouldBeMarkedAsBlindNotLShaped() {
        assertThat(formula.isCornerBlind()).isTrue();
        assertThat(formula.isCornerLShaped()).isFalse();
    }

    @Test
    @DisplayName("topStripWidthMm() == 100 (paski 100mm, książka str. 40)")
    void shouldUse100mmTopStrip() {
        assertThat(formula.topStripWidthMm()).isEqualTo(100);
    }

    // ==================== ACTIVE FRONT (front uchylny) ====================

    @Test
    @DisplayName("blindPanelWidth (total): (1000-500) - 2×2 - 4 - 0 = 492 (varnished)")
    void blindPanelWidth_shouldFillRemainingSpace() {
        CabinetRequest req = buildRequest(1000, 500, null, true, true);
        assertThat(formula.blindPanelWidth(req, 0)).isEqualTo(492);
    }

    // ==================== BLIND PANEL TOTAL ====================

    @Test
    @DisplayName("blindPanelWidth okleinowany mniejszy o veneerAdjustment(2): 490")
    void blindPanelWidth_veneered() {
        CabinetRequest req = buildRequest(1000, 500, null, false, true);
        assertThat(formula.blindPanelWidth(req, 2)).isEqualTo(490);
    }

    @Test
    @DisplayName("frontHeight varnished: 720 - 2×3 - 0 = 714; okleinowany: 712")
    void frontHeight_shouldSubtractWreathGapsAndVeneer() {
        CabinetRequest req = buildRequest(1000, 500, null, true, true);
        assertThat(formula.frontHeight(req, 0)).isEqualTo(714);
        assertThat(formula.frontHeight(req, 2)).isEqualTo(712);
    }

    // ==================== FS1 / FS2 SPLIT ====================

    @Test
    @DisplayName("sideDepth z plecami: 510 - 18 - 2 - 1 - 3(HDF) = 486; bez pleców: 489")
    void sideDepth_shouldSubtractFrontHdfAndVeneer() {
        assertThat(formula.sideDepth(buildRequest(1000, 500, null, true, true))).isEqualTo(486);
        assertThat(formula.sideDepth(buildRequest(1000, 500, null, true, false))).isEqualTo(489);
    }

    // ==================== FRONT HEIGHT ====================

    @Test
    @DisplayName("wreathDepth z plecami (standard): 510 - 18 - 2 - 1 - 3 = 486")
    void wreathDepth_shouldMatchSideDepthForStandardBack() {
        assertThat(formula.wreathDepth(buildRequest(1000, 500, null, true, true))).isEqualTo(486);
    }

    // ==================== DEPTH (sides / wreath) ====================

    @Nested
    @DisplayName("singleFrontWidth — front uchylny")
    class SingleFrontWidthTests {

        @Test
        @DisplayName("varnished: frontUchylny=500 → 500 - 2×2 - 0 = 496")
        void shouldUseFrontUchylnyWidthVarnished() {
            CabinetRequest req = buildRequest(1000, 500, null, true, true);
            assertThat(formula.singleFrontWidth(req, 0)).isEqualTo(496);
        }

        @Test
        @DisplayName("okleinowany (veneer=2): 500 - 2×2 - 2 = 494")
        void shouldUseFrontUchylnyWidthVeneered() {
            CabinetRequest req = buildRequest(1000, 500, null, false, true);
            assertThat(formula.singleFrontWidth(req, 2)).isEqualTo(494);
        }

        @Test
        @DisplayName("fallback gdy frontUchylnyWidthMm == null → używa request.width (1000 - 4 = 996)")
        void shouldFallbackToCabinetWidth() {
            CabinetRequest req = buildRequest(1000, null, null, true, true);
            assertThat(formula.singleFrontWidth(req, 0)).isEqualTo(996);
        }
    }

    @Nested
    @DisplayName("Split FS1 (widoczna) / FS2 (ukryta)")
    class SplitTests {

        @Test
        @DisplayName("split wyłączony (fs1=null): FS1 = cały blindPanelWidth (492), FS2 = 0")
        void noSplit_shouldReturnFullPanelAsFs1AndZeroFs2() {
            CabinetRequest req = buildRequest(1000, 500, null, true, true);
            assertThat(formula.blindPanelVisibleWidth(req, 0)).isEqualTo(492);
            assertThat(formula.blindPanelHiddenWidth(req, 0)).isZero();
        }

        @Test
        @DisplayName("split włączony (fs1=150): FS1 = 150 - 0 = 150, FS2 = 492 - 150 = 342")
        void split_shouldSplitVisibleAndHidden() {
            CabinetRequest req = buildRequest(1000, 500, 150, true, true);
            assertThat(formula.blindPanelVisibleWidth(req, 0)).isEqualTo(150);
            assertThat(formula.blindPanelHiddenWidth(req, 0)).isEqualTo(342);
        }

        @Test
        @DisplayName("split okleinowany (fs1=150, veneer=2): FS1 = 148, FS2 = 490 - 150 = 340")
        void split_veneered() {
            CabinetRequest req = buildRequest(1000, 500, 150, false, true);
            assertThat(formula.blindPanelVisibleWidth(req, 2)).isEqualTo(148);
            assertThat(formula.blindPanelHiddenWidth(req, 2)).isEqualTo(340);
        }

        @Test
        @DisplayName("FS2 nie schodzi poniżej zera (Math.max) gdy fs1 > całkowita szerokość panelu")
        void hiddenWidth_shouldClampToZero() {
            CabinetRequest req = buildRequest(1000, 500, 600, true, true);
            assertThat(formula.blindPanelHiddenWidth(req, 0)).isZero();
        }

        @Test
        @DisplayName("fs1 <= 0 traktowany jak brak splitu (FS2 = 0)")
        void zeroFs1_shouldDisableSplit() {
            CabinetRequest req = buildRequest(1000, 500, 0, true, true);
            assertThat(formula.blindPanelHiddenWidth(req, 0)).isZero();
        }
    }
}
