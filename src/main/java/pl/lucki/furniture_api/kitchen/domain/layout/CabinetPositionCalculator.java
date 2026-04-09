package pl.lucki.furniture_api.kitchen.domain.layout;

import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Serwis obliczający pozycję Y szafek kuchennych na podstawie trybu pozycjonowania
 * i globalnych ustawień projektu (cokół, blat, blenda górna).
 */
@Service
@Slf4j
public class CabinetPositionCalculator {

    /**
     * Oblicza positionY dla szafki na podstawie jej typu i ustawień projektu.
     *
     * @param cabinet                 szafka do obliczenia pozycji
     * @param wallHeightMm            wysokość ściany w mm
     * @param plinthHeightMm          wysokość cokołu w mm
     * @param countertopThicknessMm   grubość blatu w mm
     * @param upperFillerHeightMm     wysokość blendy górnej w mm
     * @param maxBaseCorpusHeightMm   maksymalna wysokość korpusu dolnych szafek (do obliczenia blatu)
     * @return obliczona pozycja Y (od podłogi) w mm
     */
    public int calculatePositionY(
            ProjectCabinetRequest cabinet,
            int wallHeightMm,
            int plinthHeightMm,
            int countertopThicknessMm,
            int upperFillerHeightMm,
            int maxBaseCorpusHeightMm
    ) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();

        // Szafki dolne i słupki stoją na cokole
        if (type.isBaseCabinet() || type.isTallCabinet()) {
            return plinthHeightMm;
        }

        // Szafki wiszące — oblicz na podstawie trybu pozycjonowania
        if (type.isUpperCabinet()) {
            PositioningMode mode = cabinet.getPositioningMode();
            if (mode == null) {
                mode = PositioningMode.RELATIVE_TO_CEILING;
            }

            if (mode == PositioningMode.RELATIVE_TO_CEILING) {
                // top = wysokość ściany - blenda, bottom = top - wysokość szafki
                int positionY = wallHeightMm - upperFillerHeightMm - cabinet.getHeight();
                log.debug("Cabinet {} CEILING mode: wallHeight={} - filler={} - height={} = positionY={}",
                        cabinet.getCabinetId(), wallHeightMm, upperFillerHeightMm, cabinet.getHeight(), positionY);
                return Math.max(0, positionY);
            } else {
                // RELATIVE_TO_COUNTERTOP: bottom = blat + gap
                int countertopHeight = plinthHeightMm + maxBaseCorpusHeightMm + countertopThicknessMm;
                int gap = cabinet.getGapFromCountertopMm() != null ? cabinet.getGapFromCountertopMm() : 500;
                int positionY = countertopHeight + gap;
                log.debug("Cabinet {} COUNTERTOP mode: countertopHeight={} + gap={} = positionY={}",
                        cabinet.getCabinetId(), countertopHeight, gap, positionY);
                return positionY;
            }
        }

        return 0;
    }

    /**
     * Oblicza maksymalną wysokość korpusu spośród szafek dolnych.
     * Potrzebne do wyznaczenia wysokości blatu.
     *
     * @param cabinets lista szafek w projekcie
     * @return maksymalna wysokość korpusu, lub 720mm jako wartość domyślna
     */
    public int findMaxBaseCorpusHeight(List<ProjectCabinetRequest> cabinets) {
        // Uwzględniaj tylko szafki dolne z blatem (BOTTOM zone).
        // Wyklucz: słupki (TALL_CABINET — isTallCabinet), lodówkę w zabudowie (BASE_FRIDGE — FULL zone)
        // oraz wolnostojące AGD (freestanding — nie mają blatu), żeby nie zawyżać countertopHeight.
        // Dzięki temu szafka wisząca nad lodówką / obok słupka przechodzi validateWorkspaceGap (T1 fix).
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType().requiresCountertop())
                .mapToInt(ProjectCabinetRequest::getHeight)
                .max()
                .orElse(720);
    }

    /**
     * Waliduje minimalną przestrzeń roboczą między blatem a szafkami wiszącymi (min. 450mm).
     * Dotyczy tylko szafek w trybie RELATIVE_TO_COUNTERTOP.
     *
     * @param cabinets        lista szafek (z obliczonymi positionY)
     * @param countertopHeight wysokość blatu od podłogi w mm
     * @throws KitchenServiceValidationException jeśli odstęp < 450mm
     */
    public void validateWorkspaceGap(List<ProjectCabinetRequest> cabinets, int countertopHeight) {
        for (ProjectCabinetRequest cabinet : cabinets) {
            if (!cabinet.getKitchenCabinetType().isUpperCabinet()) {
                continue;
            }

            int positionY = cabinet.getPositionY();
            int gap = positionY - countertopHeight;

            if (gap < CabinetConstraints.MIN_WORKSPACE_GAP_MM) {
                throw new KitchenServiceValidationException(
                        "ex.workspace.gap.too.small",
                        String.format(
                                "Szafka wisząca '%s': minimalna odległość od blatu wynosi %dmm, aktualna: %dmm",
                                cabinet.getCabinetId(),
                                CabinetConstraints.MIN_WORKSPACE_GAP_MM,
                                gap
                        ),
                        Map.of(
                                "cabinetId", cabinet.getCabinetId(),
                                "minimumGap", String.valueOf(CabinetConstraints.MIN_WORKSPACE_GAP_MM),
                                "actualGap", String.valueOf(gap),
                                "countertopHeight", String.valueOf(countertopHeight),
                                "cabinetBottom", String.valueOf(positionY))
                );
            }
        }
    }
}
