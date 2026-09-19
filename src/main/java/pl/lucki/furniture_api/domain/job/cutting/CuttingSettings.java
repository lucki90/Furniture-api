package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Komplet ustawień użytkownika wpływających na rozkrój: filtr odpadu per rodzaj materiału, ciągłość słoi, tryb
 * arkusza, rzaz oraz priorytet optymalizacji.
 *
 * @param wasteFilter           dla których materiałów liczymy odpad
 * @param grainContinuityEnabled czy pilnujemy kierunku słoi (zakaz obrotu formatki)
 * @param sheetSizeMode         pełny arkusz czy format „na żądanie"
 * @param kerfMm                rzaz, czyli grubość tarczy piły — ile materiału zabiera każde cięcie
 * @param optimizationPriority  czego pilnujemy przy wyborze zwycięskiego rozkroju
 */
public record CuttingSettings(
        WasteFilterSettings wasteFilter,
        boolean grainContinuityEnabled,
        WasteSheetSizeMode sheetSizeMode,
        int kerfMm,
        OptimizationPriority optimizationPriority
) {

    /**
     * Rzaz przyjmowany, gdy ustawienia go nie podają — typowa tarcza do formatówki.
     */
    public static final int DEFAULT_KERF_MM = 3;

    /**
     * Bez filtrowania odpadu, bez ciągłości słoi, pełny arkusz — bezpieczny domyślny zestaw dla kalkulacji
     * pojedynczej szafki.
     */
    public static final CuttingSettings ALL_ENABLED =
            new CuttingSettings(WasteFilterSettings.ALL_ENABLED, false);

    /**
     * Domyślne ustawienia aplikacji: odpad tylko dla płyty wiórowej, bez ciągłości słoi, pełny arkusz.
     */
    public static final CuttingSettings DEFAULT =
            new CuttingSettings(WasteFilterSettings.DEFAULT, false);

    /**
     * Rzaz nie może być ujemny, bo cięcie zawsze zabiera materiał albo nic nie zabiera; brak priorytetu traktujemy
     * jak domyślny zamiast przewlekać {@code null} do funkcji celu.
     */
    public CuttingSettings {
        if (kerfMm < 0) {
            throw new IllegalArgumentException("Grubość rzazu nie może być ujemna, otrzymano: " + kerfMm);
        }
        if (optimizationPriority == null) {
            optimizationPriority = OptimizationPriority.defaultPriority();
        }
    }

    /**
     * Skrót dla wywołań, które znają tylko filtr odpadu i ciągłość słoi — reszta parametrów domyślna.
     */
    public CuttingSettings(WasteFilterSettings wasteFilter, boolean grainContinuityEnabled) {
        this(wasteFilter, grainContinuityEnabled, WasteSheetSizeMode.FULL);
    }

    /**
     * Skrót dla wywołań bez parametrów rozkroju gilotynowego — rzaz i priorytet domyślne.
     */
    public CuttingSettings(WasteFilterSettings wasteFilter, boolean grainContinuityEnabled,
            WasteSheetSizeMode sheetSizeMode) {
        this(wasteFilter, grainContinuityEnabled, sheetSizeMode, DEFAULT_KERF_MM,
                OptimizationPriority.defaultPriority());
    }

    /**
     * Zamienia rzaz z ustawień użytkownika na wartość domenową. Wiersze zapisane przed wprowadzeniem tego pola
     * przychodzą z {@code null}, więc brak wartości traktujemy jak typową tarczę zamiast przerywać kalkulację.
     */
    public static int resolveKerfMm(Integer kerfMm) {
        return kerfMm == null ? DEFAULT_KERF_MM : kerfMm;
    }

    /**
     * Buduje ustawienia z surowych wartości użytkownika (bez trybu arkusza — przyjmujemy pełny).
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity) {
        return of(chipboard, hdf, mdf, grainContinuity, WasteSheetSizeMode.FULL);
    }

    /**
     * Buduje ustawienia z surowych wartości użytkownika wraz z trybem arkusza.
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity,
            WasteSheetSizeMode sheetSizeMode) {
        return of(chipboard, hdf, mdf, grainContinuity, sheetSizeMode, DEFAULT_KERF_MM,
                OptimizationPriority.defaultPriority());
    }

    /**
     * Buduje pełny komplet ustawień z surowych wartości użytkownika.
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity,
            WasteSheetSizeMode sheetSizeMode, int kerfMm, OptimizationPriority optimizationPriority) {
        return new CuttingSettings(
                new WasteFilterSettings(chipboard, hdf, mdf),
                grainContinuity,
                sheetSizeMode,
                kerfMm,
                optimizationPriority
        );
    }
}
