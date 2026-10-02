package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;

/**
 * Ceny szafek w ofercie z narzutami — rozdział sum kategorii z wyceny projektu na szafki.
 *
 * <p>Wycena nakłada narzut na sumę każdej kategorii (płyty, komponenty, prace). Sumę kategorii po narzucie dzielimy
 * proporcjonalnie do kosztu netto szafek metodą największych reszt w groszach, więc wiersze oferty sumują się
 * dokładnie do „Sumy netto” — bez rozjazdów z zaokrągleń i bez pokazywania klientowi kosztu własnego.</p>
 */
final class OfferPriceAllocator {

    /** Koszt netto szafki w trzech kategoriach wyceny. */
    record CabinetCost(BigDecimal boards, BigDecimal components, BigDecimal jobs) {
    }

    private OfferPriceAllocator() {
    }

    /**
     * @return cena każdej szafki (w kolejności wejścia) jako suma jej udziałów w kategoriach po narzucie
     */
    static List<BigDecimal> allocate(
            List<CabinetCost> cabinets,
            BigDecimal boardsTotal,
            BigDecimal componentsTotal,
            BigDecimal jobsTotal) {
        long[] boards = allocateCents(cabinets, CabinetCost::boards, boardsTotal);
        long[] components = allocateCents(cabinets, CabinetCost::components, componentsTotal);
        long[] jobs = allocateCents(cabinets, CabinetCost::jobs, jobsTotal);
        return IntStream.range(0, cabinets.size())
                .mapToObj(index -> BigDecimal.valueOf(boards[index] + components[index] + jobs[index], 2))
                .toList();
    }

    private static long[] allocateCents(
            List<CabinetCost> cabinets,
            Function<CabinetCost, BigDecimal> weightOf,
            BigDecimal total) {
        long[] result = new long[cabinets.size()];
        List<BigDecimal> weights = cabinets.stream().map(weightOf).map(OfferPriceAllocator::nonNegative).toList();
        BigDecimal weightSum = weights.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalCents = nonNegative(total).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        if (totalCents == 0 || weightSum.signum() == 0) {
            return result;
        }

        BigDecimal[] remainders = new BigDecimal[result.length];
        long assigned = 0;
        for (int index = 0; index < result.length; index++) {
            BigDecimal exact = BigDecimal.valueOf(totalCents)
                    .multiply(weights.get(index))
                    .divide(weightSum, 12, RoundingMode.DOWN);
            result[index] = exact.setScale(0, RoundingMode.DOWN).longValueExact();
            remainders[index] = exact.subtract(BigDecimal.valueOf(result[index]));
            assigned += result[index];
        }

        long leftover = totalCents - assigned;
        List<Integer> byRemainder = IntStream.range(0, result.length).boxed()
                .sorted(Comparator.comparing((Integer index) -> remainders[index]).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
        for (int step = 0; step < leftover; step++) {
            result[byRemainder.get(step % byRemainder.size())]++;
        }
        return result;
    }

    private static BigDecimal nonNegative(BigDecimal value) {
        return value != null && value.signum() > 0 ? value : BigDecimal.ZERO;
    }
}
