package pl.lucki.furniture_api.domain.component.lift;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Testy silnika doboru systemów Blum Aventos ({@link AventosLiftCalculator}) — czysta matematyka §5 dokumentacji
 * ({@code _systems_doc/aventos_v1.md}): waga frontu (gęstości MDF/płyta), efektywna waga FG (uchwyt), {@code LF = KH×FG},
 * walidacja wymiarów, wybór mocniejszego mechanizmu z nakładających się zakresów, ostrzeżenia graniczne, trzeci
 * mechanizm, Tip-On oraz (HF top) dobór ramienia i liczby zawiasów.
 */
class AventosLiftCalculatorTest {

    private final AventosLiftCalculator calculator = new AventosLiftCalculator();

    private static LiftCalculationInput.LiftCalculationInputBuilder baseFront() {
        return LiftCalculationInput.builder()
                .frontThicknessMm(18)
                .frontMaterial("MDF")
                .handleWeightKg(0.0)
                .frontQuantity(1)
                .context("test");
    }

    @Nested
    class WeightAndPowerFactor {

        @Test
        void shouldComputeMdfWeightEffectiveWeightAndLf() {
            // front 600×400×18 MDF (gęstość 760), uchwyt 0,5 kg liczony podwójnie (HK top), KH 400
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .handleWeightKg(0.5)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            // 0,4 × 0,6 × 0,018 × 760 = 3,28 kg
            assertThat(result.calculatedFrontWeightKg()).isEqualTo(3.28);
            // FG = 3,2832 + 2×0,5 = 4,28 kg
            assertThat(result.effectiveFrontWeightKg()).isEqualTo(4.28);
            // LF = 400 × 4,2832 = 1713
            assertThat(result.powerFactorLf()).isEqualTo(1713.0);
        }

        @Test
        void shouldUseDefaultDensityForNonMdfFront() {
            // front płyta wiórowa (gęstość 680): 0,4 × 0,6 × 0,018 × 680 = 2,94 kg
            LiftCalculationInput input = baseFront()
                    .frontMaterial("CHIPBOARD")
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.calculatedFrontWeightKg()).isEqualTo(2.94);
        }

        @Test
        void shouldHonorFrontWeightOverride() {
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .frontWeightOverrideKg(10.0)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.calculatedFrontWeightKg()).isEqualTo(10.0);
        }
    }

    @Nested
    class MechanismSelection {

        @Test
        void shouldPickStrongerOverlappingMechanism() {
            // LF=1313 leży w zakresie 22K2300 (420–1610) i 22K2500 (930–2800) → wybór mocniejszego (wyższy minLF)
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.recommendedMechanismSku()).isEqualTo("22K2500");
            assertThat(result.alternativeMechanismSkus()).contains("22K2300");
        }

        @Test
        void shouldRejectFrontWhenInternalDepthBelowMinimum() {
            // LT 150 mm < 187 mm (minimum HK top) → błąd głębokości wewnętrznej, brak doboru
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(150)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isFalse();
            assertThat(result.errors()).anyMatch(e -> e.contains("Głębokość wewnętrzna"));
        }

        @Test
        void shouldAcceptFrontWhenInternalDepthAtMinimum() {
            // LT 187 mm = minimum HK top (granica włącznie) → dobór przechodzi
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(187)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.errors()).isEmpty();
        }

        @Test
        void shouldRejectFrontOutsideHeightRange() {
            // KH 100 mm < 205 mm (minimum HK top) → błąd wymiaru, brak doboru
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(100)
                    .cabinetHeightMm(100).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isFalse();
            assertThat(result.errors()).isNotEmpty();
        }

        @Test
        void shouldEmitBorderWarningNearLowerBoundOfChosenMechanism() {
            // override FG=8,25; LF = 400×8,25 = 3300 → mechanizm 22K2900 (3200–9000), blisko dolnej granicy
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .frontWeightOverrideKg(8.25)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.recommendedMechanismSku()).isEqualTo("22K2900");
            assertThat(result.warnings()).anyMatch(w -> w.contains("blisko dolnej granicy"));
        }
    }

    @Nested
    class HkS {

        @Test
        void shouldReturnTipOnSkuForHandlelessFront() {
            // override FG=3,0; LF = 400×3,0 = 1200 → mechanizm 20K2E00 (960–2215); front bezuchwytowy push-to-open
            // (preferTipOn) → wariant Tip-On
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .frontWeightOverrideKg(3.0)
                    .preferTipOn(true)
                    .cabinetHeightMm(400).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_S);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiresTipOn()).isTrue();
            assertThat(result.recommendedMechanismSku()).endsWith("T06");
        }

        @Test
        void shouldNotUseTipOnForHandledFrontEvenWithZeroHandleWeight() {
            // ten sam front, ale BEZ preferTipOn (np. uchwyt frezowany/standardowy, waga uchwytu 0) → standardowy SKU,
            // NIE wariant Tip-On (regresja [P1 #3]: Tip-On nie wynika już z handleWeightKg == 0.0)
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .frontWeightOverrideKg(3.0)
                    .cabinetHeightMm(400).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_S);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiresTipOn()).isFalse();
            assertThat(result.recommendedMechanismSku()).doesNotEndWith("T06");
        }

        @Test
        void shouldNotUseThirdMechanismWhenStandardSelectionFits() {
            // allowThird nie wymusza trzeciego mechanizmu, gdy standardowy dobór mieści się w zakresie.
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(450).frontHeightMm(350)
                    .frontWeightOverrideKg(3.0)
                    .allowThirdMechanism(true)
                    .cabinetHeightMm(400).cabinetWidthMm(450).internalDepthMm(300)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_S);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiresThirdMechanism()).isFalse();
            assertThat(result.recommendedMechanismSku()).isEqualTo("20K2E00.06");
        }

        @Test
        void shouldWarnButNotSelectWhenLfExceedsHardMax() {
            // override FG=4,0; LF = 600×4,0 = 2400 > 2215 (hardMax HK-S, warning-only) → brak mechanizmu
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(600)
                    .frontWeightOverrideKg(4.0)
                    .cabinetHeightMm(600).cabinetWidthMm(600).internalDepthMm(300)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_S);

            assertThat(result.compatible()).isFalse();
            assertThat(result.recommendedMechanismSku()).isNull();
            assertThat(result.warnings()).anyMatch(w -> w.contains("trzeci mechanizm"));
        }

        @Test
        void shouldRescueOverMaxFrontWhenThirdMechanismAllowed() {
            // ten sam zbyt ciężki front (LF = 2400 > 2215), ale allowThird → effectiveLf = 2400/1,5 = 1600
            // → mechanizm 20K2E00 (960–2215) dobrany, front staje się kompatybilny (regresja [P1]: ścieżka
            // trzeciego mechanizmu była martwa, bo ComponentService.buildLiftInput hardkodował allowThirdMechanism=false)
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(600)
                    .frontWeightOverrideKg(4.0)
                    .allowThirdMechanism(true)
                    .cabinetHeightMm(600).cabinetWidthMm(600).internalDepthMm(300)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_S);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiresThirdMechanism()).isTrue();
            assertThat(result.recommendedMechanismSku()).isNotNull();
            assertThat(result.warnings()).noneMatch(w -> w.contains("przekracza maksimum"));
        }
    }

    @Nested
    class HkTopTipOn {

        @Test
        void shouldNeverApplyTipOnForHkTopEvenWhenFrontPrefersIt() {
            // HK top NIE wspiera wariantu Tip-On (supportsTipOn=false po [P2]) — nawet front bezuchwytowy push-to-open
            // (preferTipOn) dostaje standardowy SKU bez flagi i bez ostrzeżenia Tip-On. Wcześniej HK top był oznaczany
            // Tip-On mimo że V2A ogranicza Tip-On do HK-S.
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .preferTipOn(true)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiresTipOn()).isFalse();
            assertThat(result.recommendedMechanismSku()).startsWith("22K");
            assertThat(result.warnings()).noneMatch(w -> w.contains("Tip-On"));
        }
    }

    @Nested
    class HfTop {

        @Test
        void shouldSelectArmByCabinetHeightAndTwoHingesForLightFront() {
            // KH 550 → ramię 22F3201 (480–610); FG=5 kg, KB 600 → 2 zawiasy
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(550)
                    .frontWeightOverrideKg(5.0)
                    .cabinetHeightMm(550).cabinetWidthMm(600).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiredArmSku()).isEqualTo("22F3201");
            assertThat(result.requiredHingeCount()).isEqualTo(2);
        }

        @Test
        void shouldUseFourHingesForVeryHeavyFront() {
            // FG=20 kg ≥ 20 → 4 zawiasy; KH 700 → ramię 22F3501
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(800).frontHeightMm(700)
                    .frontWeightOverrideKg(20.0)
                    .cabinetHeightMm(700).cabinetWidthMm(800).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiredArmSku()).isEqualTo("22F3501");
            assertThat(result.requiredHingeCount()).isEqualTo(4);
        }

        @Test
        void shouldUseThreeHingesForWideFront() {
            // KB 1300 ≥ 1200 → 3 zawiasy
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(1300).frontHeightMm(700)
                    .frontWeightOverrideKg(8.0)
                    .cabinetHeightMm(700).cabinetWidthMm(1300).internalDepthMm(560)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.requiredHingeCount()).isEqualTo(3);
        }
    }

    @Nested
    class HfTopAsymmetric {

        @Test
        void shouldUseTkhInsteadOfKhForLfAndArmSelection() {
            // Asymetryczny HF top (§10.4): TKH = 2 × górny front + szczelina = 2×550 + 3 = 1103.
            // LF = TKH × FG = 1103 × 5 = 5515 (symetrycznie byłoby 700 × 5 = 3500) → mocniejszy 22F2501 (2700–13500).
            // Ramię też wg TKH 1103 → 22F3901 (840–1200); wg KH 700 byłoby 22F3501 (600–910).
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(700)
                    .frontWeightOverrideKg(5.0)
                    .cabinetHeightMm(700).cabinetWidthMm(600).internalDepthMm(560)
                    .asymmetricUpperFrontHeightMm(550)
                    .asymmetricLowerFrontHeightMm(147)
                    .frontsGapMm(3)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.powerFactorLf()).isEqualTo(5515.0);
            assertThat(result.recommendedMechanismSku()).isEqualTo("22F2501");
            assertThat(result.requiredArmSku()).isEqualTo("22F3901");
        }

        @Test
        void shouldRejectAsymmetryForSingleFrontSystem() {
            // Asymetria na systemie jednofrontowym (HK top, frontCount=1) → błąd doboru
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(400)
                    .cabinetHeightMm(400).cabinetWidthMm(600).internalDepthMm(560)
                    .asymmetricUpperFrontHeightMm(250)
                    .frontsGapMm(3)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            assertThat(result.compatible()).isFalse();
            assertThat(result.errors()).anyMatch(e -> e.contains("Fronty asymetryczne są dostępne wyłącznie"));
        }

        @Test
        void shouldRejectWhenUpperFrontSmallerThanLower() {
            // Reguła „większy front u góry": górny 300 < dolny 500 → błąd, TKH nie liczone
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(850)
                    .frontWeightOverrideKg(5.0)
                    .cabinetHeightMm(850).cabinetWidthMm(600).internalDepthMm(560)
                    .asymmetricUpperFrontHeightMm(300)
                    .asymmetricLowerFrontHeightMm(500)
                    .frontsGapMm(3)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isFalse();
            assertThat(result.errors()).anyMatch(e -> e.contains("większy front powinien być u góry"));
        }

        @Test
        void shouldSkipUpperLowerRuleWhenLowerHeightUnknown() {
            // Brak wysokości dolnego frontu (null) → reguła „większy u góry" pominięta, TKH liczone normalnie
            LiftCalculationInput input = baseFront()
                    .frontWidthMm(600).frontHeightMm(700)
                    .frontWeightOverrideKg(5.0)
                    .cabinetHeightMm(700).cabinetWidthMm(600).internalDepthMm(560)
                    .asymmetricUpperFrontHeightMm(550)
                    .frontsGapMm(3)
                    .build();

            AventosSelectionResult result = calculator.calculate(input, LiftMechanismTypeEnum.AVENTOS_HF_TOP);

            assertThat(result.compatible()).isTrue();
            assertThat(result.powerFactorLf()).isEqualTo(5515.0);
        }
    }
}
