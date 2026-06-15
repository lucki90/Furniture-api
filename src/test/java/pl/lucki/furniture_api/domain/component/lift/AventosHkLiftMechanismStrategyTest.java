package pl.lucki.furniture_api.domain.component.lift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Testy realnych strategii Blum Aventos (HK top / HK-S / HF top) mapujących {@link AventosSelectionResult} na
 * komponenty BOM. Dobór liczy realny {@link AventosLiftCalculator}; {@link ComponentCatalogService} jest mockowany
 * (numery katalogowe nie są jeszcze zaszczepione → {@code translationKey=null}).
 */
@ExtendWith(MockitoExtension.class)
class AventosHkLiftMechanismStrategyTest {

    private final AventosLiftCalculator calculator = new AventosLiftCalculator();

    @Mock
    private ComponentCatalogService componentCatalogService;

    private static LiftCalculationInput.LiftCalculationInputBuilder mdfFront() {
        return LiftCalculationInput.builder()
                .frontThicknessMm(18)
                .frontMaterial("MDF")
                .handleWeightKg(0.0)
                .frontQuantity(1)
                .context("test");
    }

    @BeforeEach
    void stubCatalog() {
        lenient().when(componentCatalogService.getVariant(anyString(), anyString())).thenReturn(Optional.empty());
    }

    @Nested
    class HkTop {

        private AventosHkTopLiftMechanismStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new AventosHkTopLiftMechanismStrategy(calculator, componentCatalogService);
        }

        @Test
        void shouldReportHkTopTypeAndBeFrontMounted() {
            assertThat(strategy.type()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HK_TOP);
            assertThat(strategy.requiresClassicHinges()).isFalse();
        }

        @Test
        void shouldSelectStrongerOverlappingMechanism() {
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            assertThat(components).hasSize(1);
            ComponentDto mechanism = components.get(0);
            assertThat(mechanism.getCategory()).isEqualTo(ComponentCategoryEnum.LIFT.name());
            assertThat(mechanism.getModel()).isEqualTo("22K2500");
            assertThat(mechanism.getQuantity()).isEqualTo(1.0);
            assertThat(((LiftComponent) mechanism).getForce()).isEqualTo("LF=1313");
        }

        @Test
        void shouldRejectFrontHeavierThanMaximum() {
            // KH 600 × FG (front 1000×600×18 MDF ≈ 8.2 kg) → FG ok, ale ustawmy ekstremalnie ciężki override
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(900).frontHeightMm(600)
                    .frontWeightOverrideKg(20.0)
                    .cabinetHeightMm(600).cabinetWidthMm(900).internalDepthMm(560)
                    .build();

            assertThatThrownBy(() -> strategy.calculateLift(input))
                    .isInstanceOf(BaseCalculationException.class)
                    .satisfies(ex -> {
                        BaseCalculationException calc = (BaseCalculationException) ex;
                        assertThat(calc.getCode()).isEqualTo("ex.lift.aventos.not.compatible");
                        assertThat(calc.isUserInputError()).isTrue();
                        assertThat(calc.getArguments()).containsEntry("mechanism", "AVENTOS_HK_TOP");
                    });
        }

        @Test
        void shouldNotUseTipOnVariantEvenWhenFrontPrefersIt() {
            // [P2] HK top nie wspiera Tip-On — front bezuchwytowy push-to-open dostaje standardowy SKU (bez ...T06).
            // Wcześniej katalog oznaczał HK top jako supportsTipOn, mimo że V2A ogranicza Tip-On do HK-S.
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .preferTipOn(true)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            assertThat(components).hasSize(1);
            assertThat(components.get(0).getModel()).doesNotEndWith("T06");
        }
    }

    @Nested
    class HkS {

        private AventosHkSLiftMechanismStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new AventosHkSLiftMechanismStrategy(calculator, componentCatalogService);
        }

        @Test
        void shouldReportHkSTypeAndBeFrontMounted() {
            assertThat(strategy.type()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HK_S);
            assertThat(strategy.requiresClassicHinges()).isFalse();
        }

        @Test
        void shouldSelectMechanismForSmallFront() {
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .cabinetHeightMm(350).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            assertThat(components).hasSize(1);
            assertThat(components.get(0).getModel()).isNotBlank();
            assertThat(components.get(0).getCategory()).isEqualTo(ComponentCategoryEnum.LIFT.name());
        }

        @Test
        void shouldReturnTipOnVariantForHandlelessFront() {
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .preferTipOn(true)
                    .cabinetHeightMm(350).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            // front bezuchwytowy push-to-open (preferTipOn) → wariant Tip-On (model kończy się na ...T06)
            assertThat(components.get(0).getModel()).endsWith("T06");
        }

        @Test
        void shouldReturnStandardVariantForHandledFront() {
            // ten sam front bez preferTipOn (z uchwytem) → standardowy SKU mechanizmu, NIE wariant Tip-On
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .cabinetHeightMm(350).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            assertThat(components.get(0).getModel()).doesNotEndWith("T06");
        }

        @Test
        void shouldRejectFrontOverMaxLfAsUserInputError() {
            // ciężki front → LF > 2215 (hardMax HK-S) → ostrzeżenie + brak mechanizmu → 422
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(900).frontHeightMm(600)
                    .cabinetHeightMm(400).cabinetWidthMm(900).internalDepthMm(300)
                    .build();

            assertThatThrownBy(() -> strategy.calculateLift(input))
                    .isInstanceOf(BaseCalculationException.class)
                    .satisfies(ex -> {
                        BaseCalculationException calc = (BaseCalculationException) ex;
                        assertThat(calc.getCode()).isEqualTo("ex.lift.aventos.not.compatible");
                        assertThat(calc.isUserInputError()).isTrue();
                        assertThat(calc.getArguments()).containsEntry("mechanism", "AVENTOS_HK_S");
                    });
        }

        @Test
        void shouldNotEmitThirdMechanismWhenStandardSelectionFitsEvenIfAllowed() {
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .frontWeightOverrideKg(3.0)
                    .allowThirdMechanism(true)
                    .cabinetHeightMm(400).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            assertThat(components).hasSize(1);
            assertThat(components.get(0).getModel()).isEqualTo("20K2E00.06");
            assertThat(components.get(0).getAdditionalInfo()).isNull();
        }

        @Test
        void shouldEmitDedicatedThirdMechanismLineWhenHeavyFrontRescuedByThirdMechanism() {
            // [P1] ten sam ciężki front (LF > 2215) z opcją trzeciego mechanizmu: effectiveLf = LF/1.5 → wraca w zakres,
            // dobór akceptuje front. Wymóg trzeciego mechanizmu MUSI być widoczny w BOM jako osobny, oznaczony wariant
            // *_SINGLE (ilość = liczba frontów) — inaczej użytkownik/wycena nie wiedzą, że trzeba dokupić dodatkowy
            // pojedynczy mechanizm (§9.6 aventos_v1.md).
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(900).frontHeightMm(600)
                    .allowThirdMechanism(true)
                    .cabinetHeightMm(400).cabinetWidthMm(900).internalDepthMm(300)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            // dobór akceptowalny → 2 wiersze LIFT: standardowa para + trzeci pojedynczy mechanizm *_SINGLE
            assertThat(components).hasSize(2);
            assertThat(components).allSatisfy(c ->
                    assertThat(c.getCategory()).isEqualTo(ComponentCategoryEnum.LIFT.name()));
            assertThat(components)
                    .extracting(ComponentDto::getModel)
                    .containsExactlyInAnyOrder("20K2E00.06", "20K2E00.06_SINGLE");

            // jeden wiersz to standardowy mechanizm (bez uwagi), drugi to oznaczony trzeci mechanizm
            List<ComponentDto> thirdMechanism = components.stream()
                    .filter(c -> c.getAdditionalInfo() != null
                            && c.getAdditionalInfo()
                            .contains(AbstractAventosLiftMechanismStrategy.THIRD_MECHANISM_NOTE))
                    .toList();
            assertThat(thirdMechanism).hasSize(1);
            assertThat(thirdMechanism.get(0).getModel()).isEqualTo("20K2E00.06_SINGLE");
            assertThat(thirdMechanism.get(0).getQuantity()).isEqualTo(1.0);

            List<ComponentDto> standardMechanism = components.stream()
                    .filter(c -> c.getAdditionalInfo() == null || c.getAdditionalInfo().isEmpty())
                    .toList();
            assertThat(standardMechanism).hasSize(1);
            assertThat(standardMechanism.get(0).getModel()).isEqualTo("20K2E00.06");
        }
    }

    @Nested
    class HfTop {

        private AventosHfTopLiftMechanismStrategy strategy;

        @BeforeEach
        void setUp() {
            strategy = new AventosHfTopLiftMechanismStrategy(calculator, componentCatalogService);
        }

        @Test
        void shouldReportHfTopTypeAndBeFrontMounted() {
            assertThat(strategy.type()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HF_TOP);
            assertThat(strategy.requiresClassicHinges()).isFalse();
        }

        @Test
        void shouldEmitMechanismArmAndHingesForSymmetricBiFold() {
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(800).frontHeightMm(800)
                    .cabinetHeightMm(800).cabinetWidthMm(900).internalDepthMm(560)
                    .build();

            List<ComponentDto> components = strategy.calculateLift(input);

            // 1 mechanizm (LIFT) + 1 ramię (LIFT) + 2 zawiasy (HINGE: górny CLIP top + środkowy)
            assertThat(components).hasSize(4);

            List<ComponentDto> lifts = components.stream()
                    .filter(c -> ComponentCategoryEnum.LIFT.name().equals(c.getCategory()))
                    .toList();
            assertThat(lifts).hasSize(2);
            assertThat(lifts).anySatisfy(c -> assertThat(c.getModel()).isEqualTo("22F2501"));
            assertThat(lifts).anySatisfy(c -> assertThat(c.getModel()).isEqualTo("22F3501"));

            List<ComponentDto> hinges = components.stream()
                    .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
                    .toList();
            assertThat(hinges).hasSize(2);
            assertThat(hinges).allSatisfy(c -> assertThat(c.getQuantity()).isEqualTo(2.0));
            assertThat(hinges).anySatisfy(c ->
                    assertThat(c.getModel()).isEqualTo(AventosHfTopLiftMechanismStrategy.HINGE_MODEL_CLIP_TOP_120));
            assertThat(hinges).anySatisfy(c -> assertThat(c.getModel())
                    .isEqualTo(AventosHfTopLiftMechanismStrategy.HINGE_MODEL_CENTER_FINGER_SAFETY));
        }

        @Test
        void shouldUseThreeHingesForWideHeavyFront() {
            // KB ≥ 1200 → 3 zawiasy (front szeroki, ale LF w zakresie HF top)
            LiftCalculationInput input = mdfFront()
                    .frontWidthMm(1300).frontHeightMm(700)
                    .cabinetHeightMm(700).cabinetWidthMm(1300).internalDepthMm(560)
                    .build();

            List<ComponentDto> hinges = strategy.calculateLift(input).stream()
                    .filter(c -> ComponentCategoryEnum.HINGE.name().equals(c.getCategory()))
                    .toList();

            assertThat(hinges).isNotEmpty();
            assertThat(hinges).allSatisfy(c -> assertThat(c.getQuantity()).isEqualTo(3.0));
        }
    }
}
