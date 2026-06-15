package pl.lucki.furniture_api.domain.board.front.strategy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Testy {@link UpwardsFrontStrategy} — front otwierany do góry (klapa / front składany HF).
 *
 * <p>Tryb symetryczny ({@code hfUpperFrontHeightMm == null}) musi pozostać identyczny z V1 (1 płyta
 * FRONT_NAME na całą wysokość). Tryb asymetryczny (Aventos HF top, doc §10.4) produkuje 2 osobne płyty FRONT_NAME:
 * górną o nominalnej wysokości {@code hfUpperFrontHeightMm} i dolną z reszty wysokości pomniejszonej o szczelinę między
 * frontami.</p>
 *
 * <p>Strategia liczy wymiary realną {@link StandardCabinetTypeCalcFormula}; wartości oczekiwane wynikają
 * z {@code UserDimensionSettings.defaults()}: spaceBetweenWreathAndFront=3, spaceBetweenSideAndFront=2,
 * horizontallySpaceBetweenTwoFronts=3, veneerMm=1. Dla szafki 600×700: lakierowana → totalBoardH=694, frontW=596;
 * okleinowana (veneerQ=2) → totalBoardH=692, frontW=594.</p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UpwardsFrontStrategy — klapa symetryczna (V1) i fronty asymetryczne HF (TKH)")
class UpwardsFrontStrategyTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private ComponentCatalogService componentCatalogService;

    private UpwardsFrontStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new UpwardsFrontStrategy();
    }

    /**
     * Szafka UPPER_LIFT_UP 600×700×340 (wisząca, bez przedłużanego frontu).
     *
     * @param hfUpperMm nominalna wysokość górnego frontu HF; null → tryb symetryczny
     */
    private CabinetRequest buildRequest(Integer hfUpperMm, boolean varnished) {
        return buildRequest(hfUpperMm, varnished, null);
    }

    /**
     * @param mechanism mechanizm podnośnika; {@code null} albo nie-składany → pojedyncza klapa w trybie symetrycznym,
     *                  {@link LiftMechanismTypeEnum#AVENTOS_HF_TOP} → front składany (dwa skrzydła)
     */
    private CabinetRequest buildRequest(Integer hfUpperMm, boolean varnished, LiftMechanismTypeEnum mechanism) {
        return CabinetRequest.builder()
                .width(600)
                .height(700)
                .depth(340)
                .varnishedFront(varnished)
                .hfUpperFrontHeightMm(hfUpperMm)
                .liftMechanismType(mechanism)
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
                .boardCalculator(new StandardCabinetTypeCalcFormula())
                .componentCatalogService(componentCatalogService)
                .build();
    }

    // ==================== TRYB SYMETRYCZNY (V1) ====================

    @Nested
    @DisplayName("Tryb symetryczny (hfUpperFrontHeightMm == null) → 1 płyta na całą wysokość")
    class SymmetricTests {

        @Test
        @DisplayName("lakierowana 600×700: 1× FRONT_NAME 694×596 bez okleiny")
        void shouldProduceSingleFullHeightFront() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(null, true)));

            assertThat(boards).hasSize(1);
            BoardDto front = boards.get(0);
            assertThat(front.getBoardName()).isEqualTo(BoardNameEnum.FRONT_NAME.name());
            assertThat(front.getSideX()).isEqualTo(694);
            assertThat(front.getSideY()).isEqualTo(596);
            assertThat(front.getMaterial()).isEqualTo("MDF");
            assertThat(front.getVeneerX()).isZero();
            assertThat(front.getVeneerY()).isZero();
        }

        @Test
        @DisplayName("okleinowana 600×700: 1× FRONT_NAME 692×594 z okleiną 2/2")
        void shouldAccountForVeneerInSymmetricMode() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(null, false)));

            assertThat(boards).hasSize(1);
            BoardDto front = boards.get(0);
            assertThat(front.getSideX()).isEqualTo(692);
            assertThat(front.getSideY()).isEqualTo(594);
            assertThat(front.getVeneerX()).isEqualTo(2);
            assertThat(front.getVeneerY()).isEqualTo(2);
        }
    }

    // ==================== TRYB ASYMETRYCZNY (HF top, doc §10.4) ====================

    @Nested
    @DisplayName("Tryb asymetryczny (hfUpperFrontHeightMm != null) → 2 płyty FRONT_NAME")
    class AsymmetricTests {

        @Test
        @DisplayName("lakierowana, górny=550: górna płyta 550×596, dolna 141×596 (694−3−550)")
        void shouldSplitIntoUpperAndLowerBoardsWhenVarnished() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(550, true)));

            assertThat(boards).hasSize(2);
            assertThat(boards).allMatch(b -> BoardNameEnum.FRONT_NAME.name().equals(b.getBoardName()));

            BoardDto upper = boards.get(0);
            assertThat(upper.getSideX()).isEqualTo(550);
            assertThat(upper.getSideY()).isEqualTo(596);

            BoardDto lower = boards.get(1);
            assertThat(lower.getSideX()).isEqualTo(141);
            assertThat(lower.getSideY()).isEqualTo(596);
        }

        @Test
        @DisplayName("okleinowana, górny=550: górna płyta 548×594 (550−2 okleina), dolna 139×594 (692−3−550)")
        void shouldSplitIntoUpperAndLowerBoardsWhenVeneered() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(550, false)));

            assertThat(boards).hasSize(2);

            BoardDto upper = boards.get(0);
            assertThat(upper.getSideX()).isEqualTo(548);
            assertThat(upper.getSideY()).isEqualTo(594);
            assertThat(upper.getVeneerX()).isEqualTo(2);
            assertThat(upper.getVeneerY()).isEqualTo(2);

            BoardDto lower = boards.get(1);
            assertThat(lower.getSideX()).isEqualTo(139);
            assertThat(lower.getSideY()).isEqualTo(594);
        }

        @Test
        @DisplayName("górny front większy od dolnego — reguła „większy u góry” spełniona przez wymiary płyt")
        void upperBoardShouldBeTallerThanLowerInTypicalSetup() {
            List<BoardDto> boards = strategy.calcFronts(context(buildRequest(550, true)));

            assertThat(boards.get(0).getSideX()).isGreaterThan(boards.get(1).getSideX());
        }

        @Test
        @DisplayName("nominal górnego ≤ okleina (okleinowana, górny=2 → płyta 0mm) → BoardServiceException")
        void shouldRejectUpperBoardCollapsedByVeneer() {
            BoardCalculationContext ctx = context(buildRequest(2, false));

            assertThatThrownBy(() -> strategy.calcFronts(ctx))
                    .isInstanceOfSatisfying(BoardServiceException.class, ex -> {
                        assertThat(ex.getCode()).isEqualTo("ex.validation.failed");
                        assertThat(ex.getLogMessage()).contains("górnego frontu").contains("nie jest dodatnia");
                    });
        }

        @Test
        @DisplayName("górny zbyt wysoki (lakierowana, górny=691 → dolna płyta 0mm) → BoardServiceException")
        void shouldRejectWhenUpperFrontLeavesNoRoomForLowerBoard() {
            BoardCalculationContext ctx = context(buildRequest(691, true));

            assertThatThrownBy(() -> strategy.calcFronts(ctx))
                    .isInstanceOfSatisfying(BoardServiceException.class, ex -> {
                        assertThat(ex.getCode()).isEqualTo("ex.validation.failed");
                        assertThat(ex.getLogMessage()).contains("dolnego frontu").contains("nie jest dodatnia");
                    });
        }
    }

    // ==================== FRONT SKŁADANY SYMETRYCZNY (HF top bez podanej wysokości górnego frontu) ====================

    @Nested
    @DisplayName("Front składany HF top + hfUpperFrontHeightMm == null → 2 płyty FRONT_NAME podzielone 50/50")
    class FoldingSymmetricTests {

        @Test
        @DisplayName("lakierowana 600×700: górna 346×596, dolna 345×596 (691 = 694−3, większe skrzydło u góry)")
        void shouldSplitInHalfWhenVarnished() {
            List<BoardDto> boards =
                    strategy.calcFronts(context(buildRequest(null, true, LiftMechanismTypeEnum.AVENTOS_HF_TOP)));

            assertThat(boards).hasSize(2);
            assertThat(boards).allMatch(b -> BoardNameEnum.FRONT_NAME.name().equals(b.getBoardName()));

            BoardDto upper = boards.get(0);
            assertThat(upper.getSideX()).isEqualTo(346);
            assertThat(upper.getSideY()).isEqualTo(596);

            BoardDto lower = boards.get(1);
            assertThat(lower.getSideX()).isEqualTo(345);
            assertThat(lower.getSideY()).isEqualTo(596);

            // Suma płyt = łączna wysokość frontu pomniejszona o szczelinę między skrzydłami
            assertThat(upper.getSideX() + lower.getSideX()).isEqualTo(691);
            assertThat(upper.getSideX()).isGreaterThanOrEqualTo(lower.getSideX());
        }

        @Test
        @DisplayName("okleinowana 600×700: górna 345×594, dolna 344×594 (689 = 692−3) z okleiną 2/2")
        void shouldSplitInHalfWhenVeneered() {
            List<BoardDto> boards =
                    strategy.calcFronts(context(buildRequest(null, false, LiftMechanismTypeEnum.AVENTOS_HF_TOP)));

            assertThat(boards).hasSize(2);

            BoardDto upper = boards.get(0);
            assertThat(upper.getSideX()).isEqualTo(345);
            assertThat(upper.getSideY()).isEqualTo(594);
            assertThat(upper.getVeneerX()).isEqualTo(2);
            assertThat(upper.getVeneerY()).isEqualTo(2);

            BoardDto lower = boards.get(1);
            assertThat(lower.getSideX()).isEqualTo(344);
            assertThat(lower.getSideY()).isEqualTo(594);

            assertThat(upper.getSideX() + lower.getSideX()).isEqualTo(689);
        }

        @Test
        @DisplayName("mechanizm nie-składany (GAS_GTV) + null → nadal 1 płyta na całą wysokość (V1)")
        void shouldKeepSingleBoardForNonFoldingMechanism() {
            List<BoardDto> boards =
                    strategy.calcFronts(context(buildRequest(null, true, LiftMechanismTypeEnum.GAS_GTV)));

            assertThat(boards).hasSize(1);
            assertThat(boards.get(0).getSideX()).isEqualTo(694);
        }
    }
}
