package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureBoardDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;

/**
 * Serwis kalkulacji obudów bocznych szafek (płyty boczne, cokół prostopadły, blendy równoległe). Każda szafka może mieć
 * niezależną obudowę po stronie lewej i/lub prawej.
 */
@Slf4j
@Service
public class EnclosureCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    /**
     * Standardowa grubość płyty obudowy w mm.
     */
    private static final int BOARD_THICKNESS_MM = 18;

    /**
     * Cena za m² płyty (placeholder – docelowo z PriceCatalogFacade).
     */
    private static final BigDecimal PRICE_PER_M2 = BigDecimal.valueOf(80.0);

    /**
     * Cena cięcia za metr (placeholder).
     */
    private static final BigDecimal PRICE_PER_M_CUTTING = BigDecimal.valueOf(2.0);

    /**
     * Oblicza obudowy dla wszystkich szafek na ścianie.
     *
     * @param cabinets       lista szafek z konfigurowanymi obudowami
     * @param globalSettings globalne ustawienia użytkownika (domyślne wymiary)
     * @return lista odpowiedzi – po jednej per strona (lewa/prawa) per szafka z obudową ≠ NONE
     */
    public List<EnclosureResponse> calculateEnclosures(
            List<ProjectCabinetRequest> cabinets,
            UserSettingsResponse globalSettings) {

        List<EnclosureResponse> result = new ArrayList<>();

        if (cabinets == null || cabinets.isEmpty()) {
            return result;
        }

        for (ProjectCabinetRequest cabinet : cabinets) {
            int distMm = resolveDistanceFromWall(cabinet, globalSettings);

            EnclosureConfig left = cabinet.getLeftEnclosure();
            if (left != null && left.getType() != null && left.getType() != EnclosureType.NONE) {
                result.add(calculateEnclosureSide(cabinet, left, true, distMm, globalSettings));
            }

            EnclosureConfig right = cabinet.getRightEnclosure();
            if (right != null && right.getType() != null && right.getType() != EnclosureType.NONE) {
                result.add(calculateEnclosureSide(cabinet, right, false, distMm, globalSettings));
            }
        }

        log.debug("Enclosure calculation complete: {} enclosure(s) generated for {} cabinet(s)",
                result.size(), cabinets.size());
        return result;
    }

    // ── private helpers ───────────────────────────────────────────────────────

    /**
     * Wyznacza głębokość zabudowy dla szafki: per-szafka (jeśli ustawiona) lub z ustawień globalnych.
     */
    private int resolveDistanceFromWall(ProjectCabinetRequest cabinet, UserSettingsResponse settings) {
        if (cabinet.getDistanceFromWallMm() != null) {
            return cabinet.getDistanceFromWallMm();
        }
        return settings.getDefaultDistanceFromWallMm();
    }

    /**
     * Oblicza obudowę dla jednej strony jednej szafki.
     */
    private EnclosureResponse calculateEnclosureSide(
            ProjectCabinetRequest cabinet,
            EnclosureConfig config,
            boolean leftSide,
            int distMm,
            UserSettingsResponse settings) {

        int corpusH = cabinet.getHeight();
        int plinthH = settings.getDefaultPlinthHeightMm();
        int fillerWidthMm = (config.getFillerWidthOverrideMm() != null)
                ? config.getFillerWidthOverrideMm()
                : settings.getDefaultFillerWidthMm();
        int supportHReduction = settings.getDefaultSupportHeightReductionMm();
        int supportWReduction = settings.getDefaultSupportWidthReductionMm();
        int frontGapMm = settings.getDefaultFrontGapMm();
        int upperFillerH = settings.getDefaultUpperFillerHeightMm();
        boolean isUpper = cabinet.getKitchenCabinetType().isUpperCabinet();
        boolean isTall = cabinet.getKitchenCabinetType().isTallCabinet();

        List<EnclosureBoardDto> boards = new ArrayList<>();

        switch (config.getType()) {
            case SIDE_PLATE_WITH_PLINTH -> {
                if (isUpper) {
                    // Szafka wisząca — płyta boczna bez cokołu.
                    // H = frontHeight + SPACE_BETWEEN_WREATH_AND_FRONT
                    //   = (corpusH - 2×gap) + gap = corpusH - gap
                    // Blenda górna nakłada się od góry → płyta NIE musi sięgać do sufitu.
                    boards.add(createBoard("Płyta boczna", distMm, corpusH - frontGapMm));
                } else {
                    // Szafka dolna/słupek — płyta boczna (D × H_corpus) + cokół prostopadły (D × H_plinth)
                    boards.add(createBoard("Płyta boczna", distMm, corpusH));
                    boards.add(createBoard("Cokół prostopadły", distMm, plinthH));
                }
            }
            case SIDE_PLATE_TO_FLOOR -> {
                if (isUpper) {
                    // "Płyta boczna do sufitu" — H = corpusH - frontGap + upperFillerH
                    boards.add(createBoard("Płyta boczna do sufitu", distMm, corpusH - frontGapMm + upperFillerH));
                } else {
                    // Szafka dolna/słupek — jedna płyta od podłogi do wierzchu korpusu (D × (H_corpus + H_plinth))
                    boards.add(createBoard("Płyta boczna do podłogi", distMm, corpusH + plinthH));
                }
            }
            case PARALLEL_FILLER_STRIP -> {
                // Blenda równoległa: wysokość = korpus minus prześwit frontu z góry i dołu
                boards.add(createBoard("Blenda boczna", fillerWidthMm, corpusH - 2 * frontGapMm));
                if (config.isSupportPlate()) {
                    // Podpora blendy: szerokość = fillerWidthMm - redukcja (mniejsza niż blenda)
                    int supportW = Math.max(1, fillerWidthMm - supportWReduction);
                    int supportH = Math.max(1, corpusH - supportHReduction);
                    boards.add(createBoard("Podpora blendy", supportW, supportH));
                }
                // Blenda prostopadła: zamknięcie przestrzeni (W=fillerWidthMm, D=distMm)
                // Słupek (TALL_CABINET) → 2 sztuki (góra i dół), pozostałe → 1 sztuka
                int perpCount = isTall ? 2 : 1;
                for (int i = 0; i < perpCount; i++) {
                    boards.add(createBoard("Blenda prostopadła", fillerWidthMm, distMm));
                }
            }
            default -> {
                // NONE – nie powinno tu trafić, ale bezpiecznie zwrócimy pustą listę
                log.warn("Unexpected EnclosureType {} in calculateEnclosureSide", config.getType());
            }
        }

        BigDecimal materialCost = boards.stream()
                .map(EnclosureBoardDto::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cuttingCost = boards.stream()
                .map(b -> calculateCuttingCost(b.getWidthMm(), b.getHeightMm()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCost = materialCost.add(cuttingCost);

        return EnclosureResponse.builder()
                .cabinetId(cabinet.getCabinetId())
                .leftSide(leftSide)
                .enclosureType(config.getType())
                .boards(boards)
                .materialCost(materialCost)
                .cuttingCost(cuttingCost)
                .totalCost(totalCost)
                .build();
    }

    /**
     * Tworzy DTO płyty z obliczonym kosztem materiału.
     */
    private EnclosureBoardDto createBoard(String label, int widthMm, int heightMm) {
        return EnclosureBoardDto.builder()
                .label(label)
                .widthMm(widthMm)
                .heightMm(heightMm)
                .thicknessMm(BOARD_THICKNESS_MM)
                .materialCost(calculateMaterialCost(widthMm, heightMm))
                .build();
    }

    /**
     * Koszt materiału = powierzchnia (m²) × cena za m².
     */
    private BigDecimal calculateMaterialCost(int widthMm, int heightMm) {
        BigDecimal areaM2 = BigDecimal.valueOf((long) widthMm * heightMm)
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);
        return areaM2.multiply(getCatalogPriceOrDefault(KitchenPriceCatalogKeys.ENCLOSURE_BOARD_PER_M2, PRICE_PER_M2))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Koszt cięcia = obwód (m) × cena za metr.
     */
    private BigDecimal calculateCuttingCost(int widthMm, int heightMm) {
        int perimeterMm = 2 * (widthMm + heightMm);
        BigDecimal perimeterM = BigDecimal.valueOf(perimeterMm)
                .divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        return perimeterM.multiply(getCatalogPriceOrDefault(
                        KitchenPriceCatalogKeys.ENCLOSURE_CUTTING_PER_METER,
                        PRICE_PER_M_CUTTING))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getCatalogPriceOrDefault(String entryName, BigDecimal fallbackPrice) {
        if (priceCatalogFacade == null) {
            return fallbackPrice;
        }

        PriceEntryDto price = priceCatalogFacade.getPriceByName(entryName).orElse(null);
        if (price == null || !price.hasPrice()) {
            return fallbackPrice;
        }

        return price.getPrice();
    }
}
