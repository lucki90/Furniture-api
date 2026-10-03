package pl.lucki.furniture_api.domain.component.lift;

import lombok.Builder;

/**
 * Komplet danych wejściowych do doboru podnośnika klapy (front {@code FrontTypeEnum.UPWARDS}).
 *
 * <p>Strategia {@code GAS_GTV} korzysta wyłącznie z {@link #frontWidthMm}, {@link #frontHeightMm} i {@link #context}.
 * Strategie Blum Aventos (HK top / HK-S / HF top) potrzebują dodatkowo wymiarów korpusu (KH/KB/LT), grubości i
 * materiału frontu (do policzenia wagi) oraz opcji zaawansowanych (waga uchwytu, trzeci mechanizm, Tip-On).</p>
 *
 * @param frontWidthMm                 szerokość frontu w mm (z {@code BoardDto.sideY} dla UPWARDS)
 * @param frontHeightMm                wysokość frontu w mm (z {@code BoardDto.sideX} dla UPWARDS)
 * @param frontThicknessMm             grubość płyty frontu w mm (FD) — do policzenia wagi
 * @param frontMaterial                kod materiału frontu (np. {@code MDF}, {@code CHIPBOARD}) — wybiera gęstość
 * @param cabinetHeightMm              wysokość korpusu w mm (KH) — czynnik LF
 * @param cabinetWidthMm               szerokość korpusu w mm (KB) — limit systemu + liczba zawiasów HF
 * @param internalDepthMm              głębokość wewnętrzna korpusu w mm (LT) — minimalna głębokość systemu
 * @param frontWeightOverrideKg        ręczne nadpisanie wagi frontu (np. lakier/szkło/aluminium); {@code null} = licz
 *                                     ze wzoru
 * @param handleWeightKg               waga uchwytu w kg (0 dla frontu bezuchwytowego)
 * @param allowThirdMechanism          opcja zaawansowana: trzeci mechanizm zwiększa dopuszczalny LF o 50% (HK-S / HF
 *                                     top)
 * @param preferTipOn                  preferuj wariant Tip-On gdy system go wspiera (HK-S)
 * @param frontQuantity                liczba frontów {@code FRONT_NAME} reprezentowanych przez tę płytę
 * @param asymmetricUpperFrontHeightMm nominalna wysokość GÓRNEGO frontu w mm dla asymetrycznego HF top
 *                                     ({@code TKH = 2 × górny + szczelina}, §10.4); {@code null} = front symetryczny
 * @param asymmetricLowerFrontHeightMm nominalna wysokość DOLNEGO frontu w mm (asymetryczny HF top) — do walidacji
 *                                     reguły „większy front u góry"; {@code null} = front symetryczny
 * @param frontsGapMm                  szczelina pozioma między frontami w mm (składnik TKH); istotne tylko przy
 *                                     asymetrii
 * @param dropDown                     klapa opadająca (segment słupka {@code DOWNWARDS}) — siłowniki odwrócone;
 *                                     obsługuje ją wyłącznie strategia GTV
 * @param context                      opcjonalny kontekst diagnostyczny do logów / komunikatów błędów
 */
@Builder
public record LiftCalculationInput(
        int frontWidthMm,
        int frontHeightMm,
        int frontThicknessMm,
        String frontMaterial,
        int cabinetHeightMm,
        int cabinetWidthMm,
        int internalDepthMm,
        Double frontWeightOverrideKg,
        double handleWeightKg,
        boolean allowThirdMechanism,
        boolean preferTipOn,
        int frontQuantity,
        Integer asymmetricUpperFrontHeightMm,
        Integer asymmetricLowerFrontHeightMm,
        int frontsGapMm,
        boolean dropDown,
        String context) {

    /**
     * Czy dobór dotyczy asymetrycznego frontu składanego HF top (różne wysokości skrzydeł).
     */
    public boolean isAsymmetric() {
        return asymmetricUpperFrontHeightMm != null;
    }
}
