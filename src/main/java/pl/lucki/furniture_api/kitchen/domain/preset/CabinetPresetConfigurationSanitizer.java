package pl.lucki.furniture_api.kitchen.domain.preset;

import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;

/**
 * Jedyne miejsce, które decyduje, co z szafki projektu trafia do presetu: bez pozycji na ścianie (także trybu
 * i odstępu wiszącej), bez materiałów i bez nazwy oraz identyfikatora szafki.
 */
public final class CabinetPresetConfigurationSanitizer {

    private CabinetPresetConfigurationSanitizer() {
    }

    /**
     * @param copy kopia konfiguracji (modyfikowana w miejscu)
     * @return ta sama kopia bez pól pozycji i materiałów
     */
    public static ProjectCabinetRequest strip(ProjectCabinetRequest copy) {
        copy.setCabinetId(null);
        copy.setName(null);
        copy.setPositionX(0);
        copy.setPositionY(0);
        copy.setPositioningMode(null);
        copy.setGapFromCountertopMm(null);
        copy.setGapFromAnchorMm(null);
        copy.setGapBeforeMm(null);
        copy.setCabinetSide(null);
        copy.setMaterialRequest(null);
        copy.setMaterialPresetCode(null);
        copy.setVarnishedFront(false);
        return copy;
    }
}
