package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Bundles all user-configurable settings affecting cutting optimisation:
 * waste filtering per material type and grain-direction continuity.
 */
public record CuttingSettings(
        WasteFilterSettings wasteFilter,
        boolean grainContinuityEnabled
) {

    /** No waste filtering, no grain continuity — safe default for standalone calculations. */
    public static final CuttingSettings ALL_ENABLED =
            new CuttingSettings(WasteFilterSettings.ALL_ENABLED, false);

    /** Application defaults: chipboard waste only, no grain continuity. */
    public static final CuttingSettings DEFAULT =
            new CuttingSettings(WasteFilterSettings.DEFAULT, false);

    /**
     * Builds from raw user-settings values.
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity) {
        return new CuttingSettings(
                new WasteFilterSettings(chipboard, hdf, mdf),
                grainContinuity
        );
    }
}
