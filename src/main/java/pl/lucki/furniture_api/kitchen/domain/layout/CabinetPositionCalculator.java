package pl.lucki.furniture_api.kitchen.domain.layout;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetZoneResolver;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Serwis obliczający pozycję Y szafek kuchennych na podstawie trybu pozycjonowania i globalnych ustawień projektu
 * (cokół, blat, blenda górna).
 */
@Service
@Slf4j
public class CabinetPositionCalculator {

    /**
     * Oblicza positionY dla szafki na podstawie jej typu i ustawień projektu.
     *
     * @param cabinet               szafka do obliczenia pozycji
     * @param wallHeightMm          wysokość ściany w mm
     * @param plinthHeightMm        wysokość cokołu w mm
     * @param countertopThicknessMm grubość blatu w mm
     * @param upperFillerHeightMm   wysokość blendy górnej w mm
     * @param maxBaseCorpusHeightMm maksymalna wysokość korpusu dolnych szafek (do obliczenia blatu)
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
        return calculatePositionY(cabinet, wallHeightMm, plinthHeightMm, countertopThicknessMm,
                upperFillerHeightMm, maxBaseCorpusHeightMm, List.of());
    }

    /**
     * Oblicza positionY dla szafki.
     *
     * <p>Szafki wiszące w trybie RELATIVE_TO_CEILING zawsze pozycjonowane są od sufitu:
     * {@code wallHeight - fillerHeight - cabinetHeight}. Parametr {@code allCabinets} jest zachowany dla
     * kompatybilności API i może być używany przez zewnętrzne walidacje.</p>
     *
     * <p>Pole {@code gapFromAnchorMm} NIE wpływa na obliczoną pozycję — służy wyłącznie do
     * walidacji minimalnego odstępu od kotwicy (TALL_CABINET / BASE_FRIDGE) w
     * {@link pl.lucki.furniture_api.kitchen.domain.project.PlacementValidator}.</p>
     *
     * @param cabinet               szafka do obliczenia pozycji
     * @param wallHeightMm          wysokość ściany w mm
     * @param plinthHeightMm        wysokość cokołu w mm
     * @param countertopThicknessMm grubość blatu w mm
     * @param upperFillerHeightMm   wysokość blendy górnej w mm
     * @param maxBaseCorpusHeightMm maksymalna wysokość korpusu dolnych szafek
     * @param allCabinets           wszystkie szafki na ścianie (zachowane dla kompatybilności / walidacji)
     * @return obliczona pozycja Y (od podłogi) w mm
     */
    public int calculatePositionY(
            ProjectCabinetRequest cabinet,
            int wallHeightMm,
            int plinthHeightMm,
            int countertopThicknessMm,
            int upperFillerHeightMm,
            int maxBaseCorpusHeightMm,
            List<ProjectCabinetRequest> allCabinets
    ) {
        KitchenCabinetTypeEnum type = cabinet.getKitchenCabinetType();
        boolean upper = KitchenCabinetZoneResolver.isUpper(cabinet);

        // Szafki dolne i słupki stoją na cokole (górny narożnik ma typ CORNER_CABINET, ale wisi)
        if (!upper && (type.isBaseCabinet() || type.isTallCabinet())) {
            return plinthHeightMm;
        }

        // Szafki wiszące (w tym górny narożnik) — oblicz na podstawie trybu pozycjonowania
        if (upper) {
            PositioningMode mode = cabinet.getPositioningMode();
            if (mode == null) {
                mode = PositioningMode.RELATIVE_TO_CEILING;
            }

            if (mode == PositioningMode.RELATIVE_TO_CEILING) {
                // Szafka pozycjonowana od sufitu w dół. Słupki (TALL/BASE_FRIDGE) nie wpływają
                // na positionY — gapFromAnchorMm służy wyłącznie do walidacji minimalnego odstępu.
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
     * Szuka pełnowysokych szafek kotwic (TALL_CABINET, BASE_FRIDGE) w danym zasięgu X i zwraca maksymalną wysokość ich
     * wierzchołka od podłogi. Używana przez {@link pl.lucki.furniture_api.kitchen.domain.project.PlacementValidator} do
     * walidacji odstępu gapFromAnchorMm.
     *
     * @param cabinets       lista szafek
     * @param xStart         lewa krawędź szafki wiszącej (mm)
     * @param xEnd           prawa krawędź szafki wiszącej (mm)
     * @param plinthHeightMm wysokość cokołu (kotwica stoi na cokole, więc top = plinthH + height)
     * @return maks. top kotwicy, lub empty gdy brak kotwicy w zasięgu X
     */
    OptionalInt findMaxTallTopInXRange(
            List<ProjectCabinetRequest> cabinets,
            int xStart,
            int xEnd,
            int plinthHeightMm
    ) {
        // Kotwica = pełnowysoka szafka w strefie FULL: TALL_CABINET lub BASE_FRIDGE.
        // Spójne z frontendem (isFullHeightAnchor) i PlacementValidator.validateUpperAboveTallFits.
        return cabinets.stream()
                .filter(c -> c.getKitchenCabinetType() != null && c.getKitchenCabinetType().isFullHeightAnchor())
                .filter(c -> {
                    int tallXStart = c.getPositionX();
                    int tallXEnd = c.getPositionX() + c.getWidth();
                    // Overlap X (dotykanie się krawędziami = brak nakładania)
                    return xStart < tallXEnd && xEnd > tallXStart;
                })
                .mapToInt(c -> c.getKitchenCabinetType() == KitchenCabinetTypeEnum.PANTRY_PASSAGE
                        ? c.getHeight()
                        : plinthHeightMm + c.getHeight())
                .max();
    }

    /**
     * Oblicza maksymalną wysokość korpusu spośród szafek dolnych. Potrzebne do wyznaczenia wysokości blatu.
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
                .filter(KitchenCabinetZoneResolver::requiresCountertop)
                .mapToInt(ProjectCabinetRequest::getHeight)
                .max()
                .orElse(720);
    }

    /**
     * Waliduje minimalną przestrzeń roboczą między blatem a szafkami wiszącymi (min. 450mm). Dotyczy tylko szafek w
     * trybie RELATIVE_TO_COUNTERTOP.
     *
     * @param cabinets         lista szafek (z obliczonymi positionY)
     * @param countertopHeight wysokość blatu od podłogi w mm
     * @throws KitchenServiceValidationException jeśli odstęp < 450mm
     */
    public void validateWorkspaceGap(List<ProjectCabinetRequest> cabinets, int countertopHeight) {
        for (ProjectCabinetRequest cabinet : cabinets) {
            if (!KitchenCabinetZoneResolver.isUpper(cabinet)) {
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
