package pl.lucki.furniture_api.domain.board.front.strategy;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerBlindCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Testy {@link CornerBlindPanelFrontCalcStrategy} — produkcja płyt frontów ślepego narożnika (Type B).
 *
 * <p>Pokrywają lukę regresyjną po Fazie 1: strategia tworzy front uchylny (FRONT_NAME) + panel ślepy.
 * Panel ślepy może być pojedynczy (materiał frontu) albo podzielony na FS1 (materiał frontu) +
 * FS2 (materiał korpusu) — książka Wasiak v.2.3 str. 169. Wcześniej brak dedykowanego testu.</p>
 *
 * <p>Strategia liczy wymiary przez realną {@link CornerBlindCabinetCalcFormula}, dlatego kalkulator jest
 * prawdziwy (nie mock), a wartości oczekiwane wyliczone z {@code UserDimensionSettings.defaults()}.</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("CornerBlindPanelFrontCalcStrategy — produkcja płyt FRONT_NAME + BLIND_PANEL (+HIDDEN)")
class CornerBlindPanelFrontCalcStrategyTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private ComponentCatalogService componentCatalogService;

    private CornerBlindPanelFrontCalcStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new CornerBlindPanelFrontCalcStrategy();
    }

    /**
     * Type B: request.width == widthA (preparer ustawia width=widthA), depth=510 stałe.
     *
     * @param fs1Mm blindPanelVisibleWidthMm (FS1); null → split wyłączony
     */
    private CabinetRequest buildRequest(int width, Integer frontUchylnyWidthMm, Integer fs1Mm, boolean varnished) {
        return CabinetRequest.builder()
                .width(width)
                .height(720)
                .depth(510)
                .needBacks(true)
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

    private BoardCalculationContext context(CabinetRequest request) {
        return BoardCalculationContext.builder()
                .cabinetRequest(request)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(new CornerBlindCabinetCalcFormula())
                .componentCatalogService(componentCatalogService)
                .build();
    }

    private BoardDto boardNamed(List<BoardDto> boards, BoardNameEnum name) {
        return boards.stream()
                .filter(b -> name.name().equals(b.getBoardName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Brak płyty " + name + " w wyniku: " + boards));
    }

    // ==================== SPLIT WŁĄCZONY (FS1 + FS2) ====================

    @Nested
    @DisplayName("Split włączony (blindPanelVisibleWidthMm ustawione) → 3 płyty")
    class SplitEnabledTests {

        @Test
        @DisplayName("varnished fs1=150: FRONT_NAME(714×496) + BLIND_PANEL/FS1(714×150) + HIDDEN/FS2(714×342)")
        void shouldProduceThreeBoardsWhenSplitEnabled() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, 150, true)));

            assertThat(boards).hasSize(3);

            BoardDto active = boardNamed(boards, BoardNameEnum.FRONT_NAME);
            assertThat(active.getSideX()).isEqualTo(714);
            assertThat(active.getSideY()).isEqualTo(496);
            assertThat(active.getMaterial()).isEqualTo("MDF");
            assertThat(active.getVeneerX()).isZero();
            assertThat(active.getVeneerY()).isZero();

            BoardDto fs1 = boardNamed(boards, BoardNameEnum.BLIND_PANEL);
            assertThat(fs1.getSideX()).isEqualTo(714);
            assertThat(fs1.getSideY()).isEqualTo(150);
            assertThat(fs1.getMaterial()).isEqualTo("MDF");
            assertThat(fs1.getColor()).isEqualTo("RAL9016");

            BoardDto fs2 = boardNamed(boards, BoardNameEnum.BLIND_PANEL_HIDDEN);
            assertThat(fs2.getSideX()).isEqualTo(714);
            assertThat(fs2.getSideY()).isEqualTo(342);
        }

        @Test
        @DisplayName("FS2 (ukryta) z materiału KORPUSU, bez okleiny (veneerX=veneerY=0)")
        void hiddenPanelShouldUseBoxMaterialWithoutVeneer() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, 150, true)));

            BoardDto fs2 = boardNamed(boards, BoardNameEnum.BLIND_PANEL_HIDDEN);
            assertThat(fs2.getMaterial()).isEqualTo("CHIPBOARD");
            assertThat(fs2.getColor()).isEqualTo("BODY");
            assertThat(fs2.getVeneerColor()).isEqualTo("BODY_V");
            assertThat(fs2.getBoardThickness()).isEqualTo(18);
            assertThat(fs2.getVeneerX()).isZero();
            assertThat(fs2.getVeneerY()).isZero();
        }

        @Test
        @DisplayName("okleinowany (veneer=2): FRONT_NAME(712×494), FS1=148, FS2=340; fronty z okleiną, FS2 bez")
        void shouldAccountForVeneerWhenVeneered() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, 150, false)));

            assertThat(boards).hasSize(3);

            BoardDto active = boardNamed(boards, BoardNameEnum.FRONT_NAME);
            assertThat(active.getSideX()).isEqualTo(712);
            assertThat(active.getSideY()).isEqualTo(494);
            assertThat(active.getVeneerX()).isEqualTo(2);
            assertThat(active.getVeneerY()).isEqualTo(2);

            BoardDto fs1 = boardNamed(boards, BoardNameEnum.BLIND_PANEL);
            assertThat(fs1.getSideY()).isEqualTo(148);
            assertThat(fs1.getVeneerX()).isEqualTo(2);

            BoardDto fs2 = boardNamed(boards, BoardNameEnum.BLIND_PANEL_HIDDEN);
            assertThat(fs2.getSideY()).isEqualTo(340);
            assertThat(fs2.getVeneerX()).isZero();
            assertThat(fs2.getVeneerY()).isZero();
        }

        @Test
        @DisplayName("fs1 >= całkowita szerokość panelu → brak FS2 (clamp do 0), tylko 2 płyty")
        void shouldOmitHiddenPanelWhenFs1CoversWholePanel() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, 600, true)));

            assertThat(boards).hasSize(2);
            assertThat(boards).noneMatch(b -> BoardNameEnum.BLIND_PANEL_HIDDEN.name().equals(b.getBoardName()));
        }
    }

    // ==================== SPLIT WYŁĄCZONY (single panel) ====================

    @Nested
    @DisplayName("Split wyłączony (blindPanelVisibleWidthMm == null) → 2 płyty")
    class SplitDisabledTests {

        @Test
        @DisplayName("fs1=null: FRONT_NAME(714×496) + BLIND_PANEL(714×492) z materiału frontu, brak HIDDEN")
        void shouldProduceTwoBoardsWhenSplitDisabled() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, null, true)));

            assertThat(boards).hasSize(2);

            BoardDto active = boardNamed(boards, BoardNameEnum.FRONT_NAME);
            assertThat(active.getSideY()).isEqualTo(496);

            BoardDto blind = boardNamed(boards, BoardNameEnum.BLIND_PANEL);
            assertThat(blind.getSideX()).isEqualTo(714);
            assertThat(blind.getSideY()).isEqualTo(492);
            assertThat(blind.getMaterial()).isEqualTo("MDF");

            assertThat(boards).noneMatch(b -> BoardNameEnum.BLIND_PANEL_HIDDEN.name().equals(b.getBoardName()));
        }

        @Test
        @DisplayName("fs1=0 traktowany jak brak splitu → 2 płyty, brak HIDDEN")
        void zeroFs1ShouldDisableSplit() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(1000, 500, 0, true)));

            assertThat(boards).hasSize(2);
            assertThat(boards).noneMatch(b -> BoardNameEnum.BLIND_PANEL_HIDDEN.name().equals(b.getBoardName()));
        }
    }
}
