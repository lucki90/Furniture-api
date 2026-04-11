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
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;

@Slf4j
@Service
public class EnclosureCalculationService {

    @Autowired(required = false)
    private PriceCatalogFacade priceCatalogFacade;

    private static final int BOARD_THICKNESS_MM = 18;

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

    private int resolveDistanceFromWall(ProjectCabinetRequest cabinet, UserSettingsResponse settings) {
        if (cabinet.getDistanceFromWallMm() != null) {
            return cabinet.getDistanceFromWallMm();
        }
        return settings.getDefaultDistanceFromWallMm();
    }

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

        CatalogPriceResult materialPrice = resolveNamedPrice(KitchenPriceCatalogKeys.ENCLOSURE_BOARD_PER_M2);
        CatalogPriceResult cuttingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.ENCLOSURE_CUTTING_PER_METER);

        List<EnclosureBoardDto> boards = new ArrayList<>();

        switch (config.getType()) {
            case SIDE_PLATE_WITH_PLINTH -> {
                if (isUpper) {
                    boards.add(createBoard("Płyta boczna", distMm, corpusH - frontGapMm, materialPrice));
                } else {
                    boards.add(createBoard("Płyta boczna", distMm, corpusH, materialPrice));
                    boards.add(createBoard("Cokół prostopadły", distMm, plinthH, materialPrice));
                }
            }
            case SIDE_PLATE_TO_FLOOR -> {
                if (isUpper) {
                    boards.add(createBoard("Płyta boczna do sufitu", distMm, corpusH - frontGapMm + upperFillerH,
                            materialPrice));
                } else {
                    boards.add(createBoard("Płyta boczna do podłogi", distMm, corpusH + plinthH, materialPrice));
                }
            }
            case PARALLEL_FILLER_STRIP -> {
                boards.add(createBoard("Blenda boczna", fillerWidthMm, corpusH - 2 * frontGapMm, materialPrice));
                if (config.isSupportPlate()) {
                    int supportW = Math.max(1, fillerWidthMm - supportWReduction);
                    int supportH = Math.max(1, corpusH - supportHReduction);
                    boards.add(createBoard("Podpora blendy", supportW, supportH, materialPrice));
                }
                int perpCount = isTall ? 2 : 1;
                for (int i = 0; i < perpCount; i++) {
                    boards.add(createBoard("Blenda prostopadła", fillerWidthMm, distMm, materialPrice));
                }
            }
            default -> log.warn("Unexpected EnclosureType {} in calculateEnclosureSide", config.getType());
        }

        BigDecimal materialCost = boards.stream()
                .map(EnclosureBoardDto::getMaterialCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cuttingCost = boards.stream()
                .map(b -> calculateCuttingCost(b.getWidthMm(), b.getHeightMm(), cuttingPrice.price()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<String> missingPriceEntries = missingEntries(materialPrice, cuttingPrice);
        BigDecimal totalCost = materialCost.add(cuttingCost);

        return EnclosureResponse.builder()
                .cabinetId(cabinet.getCabinetId())
                .leftSide(leftSide)
                .enclosureType(config.getType())
                .boards(boards)
                .materialCost(materialCost)
                .cuttingCost(cuttingCost)
                .totalCost(totalCost)
                .materialPriceConfigured(materialPrice.configured())
                .cuttingPriceConfigured(cuttingPrice.configured())
                .pricingComplete(missingPriceEntries.isEmpty())
                .missingPriceEntries(missingPriceEntries)
                .build();
    }

    private EnclosureBoardDto createBoard(String label, int widthMm, int heightMm, CatalogPriceResult materialPrice) {
        return EnclosureBoardDto.builder()
                .label(label)
                .widthMm(widthMm)
                .heightMm(heightMm)
                .thicknessMm(BOARD_THICKNESS_MM)
                .materialCost(calculateMaterialCost(widthMm, heightMm, materialPrice.price()))
                .materialPriceConfigured(materialPrice.configured())
                .build();
    }

    private BigDecimal calculateMaterialCost(int widthMm, int heightMm, BigDecimal pricePerM2) {
        BigDecimal areaM2 = BigDecimal.valueOf((long) widthMm * heightMm)
                .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP);
        return areaM2.multiply(pricePerM2).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateCuttingCost(int widthMm, int heightMm, BigDecimal pricePerMeter) {
        int perimeterMm = 2 * (widthMm + heightMm);
        BigDecimal perimeterM = BigDecimal.valueOf(perimeterMm)
                .divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP);
        return perimeterM.multiply(pricePerMeter).setScale(2, RoundingMode.HALF_UP);
    }

    private CatalogPriceResult resolveNamedPrice(String entryName) {
        if (priceCatalogFacade == null) {
            return CatalogPriceResult.missing(entryName);
        }

        PriceEntryDto price = priceCatalogFacade.getPriceByName(entryName).orElse(null);
        if (price == null || !price.hasPrice()) {
            return CatalogPriceResult.missing(entryName);
        }

        return CatalogPriceResult.configured(price.getPrice());
    }

    private List<String> missingEntries(CatalogPriceResult... results) {
        return java.util.Arrays.stream(results)
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }
}
