package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Bundles all user-configurable settings affecting cutting optimisation: waste filtering per material type,
 * grain-direction continuity, and sheet size mode.
 */
public record CuttingSettings(
        WasteFilterSettings wasteFilter,
        boolean grainContinuityEnabled,
        WasteSheetSizeMode sheetSizeMode
) {

    /**
     * No waste filtering, no grain continuity, full sheet — safe default for standalone calculations.
     */
    public static final CuttingSettings ALL_ENABLED =
            new CuttingSettings(WasteFilterSettings.ALL_ENABLED, false, WasteSheetSizeMode.FULL);

    /**
     * Application defaults: chipboard waste only, no grain continuity, full sheet.
     */
    public static final CuttingSettings DEFAULT =
            new CuttingSettings(WasteFilterSettings.DEFAULT, false, WasteSheetSizeMode.FULL);

    /**
     * Backward-compatible constructor — uses full sheet size mode.
     */
    public CuttingSettings(WasteFilterSettings wasteFilter, boolean grainContinuityEnabled) {
        this(wasteFilter, grainContinuityEnabled, WasteSheetSizeMode.FULL);
    }

    /**
     * Builds from raw user-settings values (without sheet size mode — defaults to FULL).
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity) {
        return new CuttingSettings(
                new WasteFilterSettings(chipboard, hdf, mdf),
                grainContinuity,
                WasteSheetSizeMode.FULL
        );
    }

    /**
     * Builds from raw user-settings values including sheet size mode.
     */
    public static CuttingSettings of(boolean chipboard, boolean hdf, boolean mdf, boolean grainContinuity,
            WasteSheetSizeMode sheetSizeMode) {
        return new CuttingSettings(
                new WasteFilterSettings(chipboard, hdf, mdf),
                grainContinuity,
                sheetSizeMode
        );
    }
}
