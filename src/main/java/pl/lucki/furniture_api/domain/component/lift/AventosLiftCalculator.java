package pl.lucki.furniture_api.domain.component.lift;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.component.lift.AventosCatalog.Arm;
import pl.lucki.furniture_api.domain.component.lift.AventosCatalog.HandleWeightMode;
import pl.lucki.furniture_api.domain.component.lift.AventosCatalog.Mechanism;
import pl.lucki.furniture_api.domain.component.lift.AventosCatalog.SystemSpec;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Silnik doboru systemów Blum Aventos (HK top / HK-S / HF top) wg dokumentacji {@code _systems_doc/aventos_v1.md}.
 *
 * <p>Czysta klasa bez zależności (poza statycznym katalogiem {@link AventosCatalog}) — można ją tworzyć
 * bezpośrednio w testach. Realizuje algorytm §5: waga frontu → FG (z uchwytem) → {@code LF = KH × FG} → walidacja
 * wymiarów/wagi → wybór mocniejszego mechanizmu z nakładających się zakresów → ostrzeżenia graniczne → (HF) dobór
 * ramienia i liczby zawiasów. Świadomie NIE obsługuje SERVO-DRIVE.</p>
 *
 * <p>HF top wspiera fronty asymetryczne (§10.4): gdy {@code input.isAsymmetric()}, czynnikiem wysokości doboru jest
 * {@code TKH = 2 × wysokość górnego frontu + szczelina} (zamiast KH) — zarówno dla {@code LF = TKH × FG}, jak i dla
 * doboru kompletu ramion. Większy front musi być u góry; asymetria dla systemów jednofrontowych (HK) jest błędem.</p>
 */
@Component
public class AventosLiftCalculator {

    /**
     * Gęstości referencyjne BLUM (kg/m³): MDF 19 mm = 760, płyta wiórowa / domyślnie = 680 (§1.1).
     */
    private static final double DENSITY_MDF = 760.0;
    private static final double DENSITY_DEFAULT = 680.0;

    private static final double MM_IN_METER = 1000.0;
    private static final double BORDER_MARGIN_RATIO = 0.05;
    private static final double THIRD_MECHANISM_DIVISOR = 1.5;

    /**
     * Progi liczby zawiasów HF top (§10.9).
     */
    private static final int HF_KB_THREE_HINGES_MM = 1200;
    private static final int HF_KB_FOUR_HINGES_MM = 1800;
    private static final double HF_FG_THREE_HINGES_KG = 12.0;
    private static final double HF_FG_FOUR_HINGES_KG = 20.0;
    private static final int HF_FRONT_COUNT = 2;

    /**
     * Dobiera mechanizm Aventos dla pojedynczego frontu.
     *
     * @param input dane frontu i korpusu
     * @param type  system Aventos (HK top / HK-S / HF top)
     * @return wynik doboru (mechanizm + ostrzeżenia/błędy); {@code compatible=false} gdy doboru nie da się zrealizować
     */
    public AventosSelectionResult calculate(LiftCalculationInput input, LiftMechanismTypeEnum type) {
        SystemSpec spec = AventosCatalog.forType(type);
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        validateDimensions(spec, input, errors);

        double frontWeight = resolveFrontWeight(input);
        double fg = effectiveFrontWeight(spec.handleWeightMode(), frontWeight, input.handleWeightKg());
        if (spec.maxFrontWeightKg() != null && fg > spec.maxFrontWeightKg()) {
            errors.add("Efektywna waga frontu " + round2(fg) + " kg przekracza maksimum "
                    + spec.maxFrontWeightKg() + " kg dla " + type.name());
        }

        // Asymetryczny HF top: czynnikiem wysokości doboru jest TKH (= 2 × górny front + szczelina), nie KH (§10.4).
        Integer asymmetricTkh = resolveAsymmetricTkh(spec, input, errors);
        int liftHeightFactorMm = asymmetricTkh != null ? asymmetricTkh : input.cabinetHeightMm();
        double lf = liftHeightFactorMm * fg;

        SelectionAttempt selection = selectMechanism(spec, type, lf);
        boolean requiresThirdMechanism = false;

        if (shouldRetryWithThirdMechanism(input, spec, selection, lf)) {
            SelectionAttempt thirdMechanismSelection = selectMechanism(spec, type, lf / THIRD_MECHANISM_DIVISOR);
            if (thirdMechanismSelection.chosen() != null && thirdMechanismSelection.errors().isEmpty()) {
                selection = thirdMechanismSelection;
                requiresThirdMechanism = true;
            }
        }

        errors.addAll(selection.errors());
        warnings.addAll(selection.warnings());

        Mechanism chosen = selection.chosen();
        double effectiveLf = selection.effectiveLf();
        if (chosen == null && errors.isEmpty() && warnings.isEmpty()) {
            errors.add("Brak mechanizmu " + type.name() + " obejmującego LF=" + round0(effectiveLf));
        }

        // Tip-On wynika WYŁĄCZNIE z jawnej preferencji frontu bezuchwytowego (push-to-open). Nie wnioskujemy go
        // z handleWeightKg == 0.0 — front frezowany/bez uchwytu fizycznego (waga 0) nie jest automatycznie push-to-open.
        boolean requiresTipOn = spec.supportsTipOn() && input.preferTipOn();
        addTipOnSuggestion(requiresTipOn, warnings);

        List<String> alternatives = new ArrayList<>();
        String recommendedSku = null;
        if (chosen != null) {
            recommendedSku = resolveSku(chosen, requiresTipOn);
            addBorderWarnings(chosen, effectiveLf, warnings);
            alternatives = otherMatchingSkus(spec.mechanisms(), chosen, effectiveLf);
        }

        String armSku = selectArmSku(spec.arms(), liftHeightFactorMm, errors);
        int hingeCount = computeHingeCount(spec, input.cabinetWidthMm(), fg);

        boolean compatible = errors.isEmpty() && chosen != null;
        return new AventosSelectionResult(
                type, compatible, recommendedSku, alternatives,
                round2(frontWeight), round2(fg), round0(lf),
                armSku, hingeCount, warnings, errors,
                requiresThirdMechanism, requiresTipOn && recommendedSku != null,
                Math.max(1, input.frontQuantity()));
    }

    private SelectionAttempt selectMechanism(SystemSpec spec, LiftMechanismTypeEnum type, double effectiveLf) {
        List<String> selectionErrors = new ArrayList<>();
        List<String> selectionWarnings = new ArrayList<>();
        validateLfRange(spec, type, effectiveLf, selectionErrors, selectionWarnings);
        Mechanism chosen = selectionErrors.isEmpty() ? selectStrongestMechanism(spec.mechanisms(), effectiveLf) : null;
        return new SelectionAttempt(effectiveLf, chosen, selectionErrors, selectionWarnings);
    }

    private boolean shouldRetryWithThirdMechanism(
            LiftCalculationInput input,
            SystemSpec spec,
            SelectionAttempt selection,
            double lf) {
        return input.allowThirdMechanism()
                && spec.supportsThirdMechanism()
                && selection.chosen() == null
                && lf > spec.hardMaxLf();
    }

    private void validateDimensions(SystemSpec spec, LiftCalculationInput input, List<String> errors) {
        int kh = input.cabinetHeightMm();
        int kb = input.cabinetWidthMm();
        int lt = input.internalDepthMm();
        if (kh < spec.minKhMm() || kh > spec.maxKhMm()) {
            errors.add("Wysokość korpusu " + kh + " mm poza zakresem " + spec.minKhMm() + "–" + spec.maxKhMm()
                    + " mm dla " + spec.type().name());
        }
        if (kb > spec.maxKbMm()) {
            errors.add(
                    "Szerokość korpusu " + kb + " mm przekracza " + spec.maxKbMm() + " mm dla " + spec.type().name());
        }
        if (lt < spec.minInternalDepthMm()) {
            errors.add("Głębokość wewnętrzna " + lt + " mm poniżej " + spec.minInternalDepthMm()
                    + " mm dla " + spec.type().name());
        }
    }

    /**
     * Wylicza TKH dla asymetrycznego frontu HF top ({@code TKH = 2 × górny front + szczelina}, §10.4).
     *
     * @return TKH w mm albo {@code null}, gdy front jest symetryczny lub konfiguracja asymetrii jest błędna (błąd
     * trafia do listy {@code errors})
     */
    private Integer resolveAsymmetricTkh(SystemSpec spec, LiftCalculationInput input, List<String> errors) {
        if (!input.isAsymmetric()) {
            return null;
        }
        if (spec.frontCount() != HF_FRONT_COUNT) {
            errors.add("Fronty asymetryczne są dostępne wyłącznie dla systemu składanego HF top, nie dla "
                    + spec.type().name());
            return null;
        }
        int upper = input.asymmetricUpperFrontHeightMm();
        Integer lower = input.asymmetricLowerFrontHeightMm();
        if (lower != null && upper < lower) {
            errors.add("W przypadku asymetrycznego HF większy front powinien być u góry (górny " + upper
                    + " mm < dolny " + lower + " mm)");
            return null;
        }
        return 2 * upper + input.frontsGapMm();
    }

    private void validateLfRange(SystemSpec spec, LiftMechanismTypeEnum type, double effectiveLf,
            List<String> errors, List<String> warnings) {
        if (effectiveLf < spec.hardMinLf()) {
            errors.add("LF=" + round0(effectiveLf) + " poniżej minimum " + spec.hardMinLf() + " — front za lekki / za "
                    + "niski dla " + type.name());
            return;
        }
        if (effectiveLf > spec.hardMaxLf()) {
            if (spec.overMaxIsWarningOnly()) {
                warnings.add("LF=" + round0(effectiveLf) + " poza standardowym zakresem dwóch mechanizmów "
                        + type.name() + " — rozważ trzeci mechanizm.");
            } else {
                errors.add("LF=" + round0(effectiveLf) + " przekracza maksimum " + spec.hardMaxLf()
                        + " dla " + type.name());
            }
        }
    }

    private double resolveFrontWeight(LiftCalculationInput input) {
        if (input.frontWeightOverrideKg() != null) {
            return input.frontWeightOverrideKg();
        }
        double density = MaterialCode.BOARD_MDF.equalsIgnoreCase(input.frontMaterial()) ? DENSITY_MDF : DENSITY_DEFAULT;
        return (input.frontHeightMm() / MM_IN_METER)
                * (input.frontWidthMm() / MM_IN_METER)
                * (input.frontThicknessMm() / MM_IN_METER)
                * density;
    }

    private double effectiveFrontWeight(HandleWeightMode mode, double frontWeight, double handleWeight) {
        return mode == HandleWeightMode.DOUBLE_HANDLE_WEIGHT
                ? frontWeight + 2 * handleWeight
                : frontWeight + handleWeight;
    }

    private Mechanism selectStrongestMechanism(List<Mechanism> mechanisms, double effectiveLf) {
        Mechanism best = null;
        for (Mechanism mechanism : mechanisms) {
            if (covers(mechanism, effectiveLf) && (best == null || mechanism.minLf() > best.minLf())) {
                best = mechanism;
            }
        }
        return best;
    }

    private List<String> otherMatchingSkus(List<Mechanism> mechanisms, Mechanism chosen, double effectiveLf) {
        List<String> result = new ArrayList<>();
        for (Mechanism mechanism : mechanisms) {
            if (mechanism != chosen && covers(mechanism, effectiveLf)) {
                result.add(mechanism.sku());
            }
        }
        return result;
    }

    private boolean covers(Mechanism mechanism, double effectiveLf) {
        return effectiveLf >= mechanism.minLf() && effectiveLf <= mechanism.maxLf();
    }

    private String resolveSku(Mechanism mechanism, boolean requiresTipOn) {
        return requiresTipOn && mechanism.tipOnSku() != null ? mechanism.tipOnSku() : mechanism.sku();
    }

    private void addBorderWarnings(Mechanism mechanism, double effectiveLf, List<String> warnings) {
        double margin = (mechanism.maxLf() - mechanism.minLf()) * BORDER_MARGIN_RATIO;
        if (effectiveLf <= mechanism.minLf() + margin) {
            warnings.add("LF=" + round0(effectiveLf) + " blisko dolnej granicy zakresu mechanizmu "
                    + mechanism.sku() + " — zweryfikuj dobór w konfiguratorze BLUM.");
        } else if (effectiveLf >= mechanism.maxLf() - margin) {
            warnings.add("LF=" + round0(effectiveLf) + " blisko górnej granicy zakresu mechanizmu "
                    + mechanism.sku() + " — zweryfikuj dobór w konfiguratorze BLUM.");
        }
    }

    private void addTipOnSuggestion(boolean requiresTipOn, List<String> warnings) {
        if (requiresTipOn) {
            warnings.add("Front bez uchwytu (push-to-open) — zastosowano otwieranie Tip-On.");
        }
    }

    private String selectArmSku(List<Arm> arms, int cabinetHeightMm, List<String> errors) {
        if (arms.isEmpty()) {
            return null;
        }
        Arm best = null;
        for (Arm arm : arms) {
            if (cabinetHeightMm >= arm.minHeightMm() && cabinetHeightMm <= arm.maxHeightMm()
                    && (best == null || arm.minHeightMm() > best.minHeightMm())) {
                best = arm;
            }
        }
        if (best == null) {
            errors.add("Brak ramienia HF top dla wysokości korpusu " + cabinetHeightMm + " mm");
            return null;
        }
        return best.sku();
    }

    private int computeHingeCount(SystemSpec spec, int cabinetWidthMm, double fg) {
        if (spec.frontCount() != HF_FRONT_COUNT) {
            return 0;
        }
        if (cabinetWidthMm >= HF_KB_FOUR_HINGES_MM || fg >= HF_FG_FOUR_HINGES_KG) {
            return 4;
        }
        if (cabinetWidthMm >= HF_KB_THREE_HINGES_MM || fg >= HF_FG_THREE_HINGES_KG) {
            return 3;
        }
        return 2;
    }

    private double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private double round0(double value) {
        return BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).doubleValue();
    }

    private record SelectionAttempt(
            double effectiveLf,
            Mechanism chosen,
            List<String> errors,
            List<String> warnings) {

    }
}
