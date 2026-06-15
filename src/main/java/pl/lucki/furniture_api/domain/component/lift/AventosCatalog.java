package pl.lucki.furniture_api.domain.component.lift;

import java.util.List;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;

/**
 * Dane konfiguracyjne systemów Blum Aventos (zakresy wymiarów, mechanizmy, ramiona).
 *
 * <p>Zgodnie z dokumentacją ({@code _systems_doc/aventos_v1.md} §11) numery katalogowe są traktowane jako
 * <strong>dane konfiguracyjne</strong>, a nie logika biznesowa — trzymamy je w jednym miejscu jako niemutowalne
 * rekordy, zamiast rozsiewać po kodzie. Zakres bez SERVO-DRIVE (mechaniczne BLUMOTION, opcjonalnie TIP-ON).</p>
 *
 * <p>Źródło danych: katalog Blum 2024/2025 (HK top str. 50, HK-S str. 60, HF top — karta techniczna).</p>
 */
public final class AventosCatalog {

    private static final SystemSpec HK_TOP = new SystemSpec(
            LiftMechanismTypeEnum.AVENTOS_HK_TOP,
            1, 205, 600, 1800, 187,
            18.0, HandleWeightMode.DOUBLE_HANDLE_WEIGHT,
            420, 9000, false, false, false,
            List.of(
                    new Mechanism(420, 1610, "22K2300", null),
                    new Mechanism(930, 2800, "22K2500", null),
                    new Mechanism(1730, 5200, "22K2700", null),
                    new Mechanism(3200, 9000, "22K2900", null)),
            List.of());
    private static final SystemSpec HK_S = new SystemSpec(
            LiftMechanismTypeEnum.AVENTOS_HK_S,
            1, 180, 600, 1800, 163,
            null, HandleWeightMode.DOUBLE_HANDLE_WEIGHT,
            220, 2215, true, true, true,
            List.of(
                    new Mechanism(220, 500, "20K2B00.06", "20K2B00T06"),
                    new Mechanism(400, 1000, "20K2C00.06", "20K2C00T06"),
                    new Mechanism(960, 2215, "20K2E00.06", "20K2E00T06")),
            List.of());
    private static final SystemSpec HF_TOP = new SystemSpec(
            LiftMechanismTypeEnum.AVENTOS_HF_TOP,
            2, 480, 1200, 1800, 264,
            null, HandleWeightMode.SINGLE_HANDLE_WEIGHT,
            1350, 19300, false, true, false,
            List.of(
                    new Mechanism(1350, 6750, "22F2201", null),
                    new Mechanism(2700, 13500, "22F2501", null),
                    new Mechanism(10000, 19300, "22F2801", null)),
            List.of(
                    new Arm(480, 610, "22F3201"),
                    new Arm(600, 910, "22F3501"),
                    new Arm(840, 1200, "22F3901")));

    private AventosCatalog() {
    }

    /**
     * Zwraca specyfikację systemu Aventos dla danego mechanizmu.
     *
     * @param type mechanizm Aventos (HK top / HK-S / HF top)
     * @return specyfikacja systemu
     * @throws IllegalArgumentException gdy mechanizm nie jest systemem Aventos obsługiwanym przez katalog
     */
    public static SystemSpec forType(LiftMechanismTypeEnum type) {
        return switch (type) {
            case AVENTOS_HK_TOP -> HK_TOP;
            case AVENTOS_HK_S -> HK_S;
            case AVENTOS_HF_TOP -> HF_TOP;
            default -> throw new IllegalArgumentException("No Aventos catalog entry for mechanism: " + type);
        };
    }

    /**
     * Sposób doliczenia wagi uchwytu do efektywnej wagi frontu (FG).
     */
    public enum HandleWeightMode {
        /**
         * FG = waga frontu + 2× waga uchwytu (HK top, HK-S).
         */
        DOUBLE_HANDLE_WEIGHT,
        /**
         * FG = suma wag frontów + waga uchwytu (HF top).
         */
        SINGLE_HANDLE_WEIGHT
    }

    /**
     * Mechanizm podnośnika i zakres współczynnika mocy LF, dla którego jest dobierany.
     */
    public record Mechanism(int minLf, int maxLf, String sku, String tipOnSku) {

    }

    /**
     * Komplet ramion dobierany po wysokości korpusu (KH lub TKH dla frontów asymetrycznych).
     */
    public record Arm(int minHeightMm, int maxHeightMm, String sku) {

    }

    /**
     * Komplet danych jednego systemu Aventos.
     */
    public record SystemSpec(
            LiftMechanismTypeEnum type,
            int frontCount,
            int minKhMm,
            int maxKhMm,
            int maxKbMm,
            int minInternalDepthMm,
            Double maxFrontWeightKg,
            HandleWeightMode handleWeightMode,
            int hardMinLf,
            int hardMaxLf,
            boolean overMaxIsWarningOnly,
            boolean supportsThirdMechanism,
            boolean supportsTipOn,
            List<Mechanism> mechanisms,
            List<Arm> arms) {

    }
}
