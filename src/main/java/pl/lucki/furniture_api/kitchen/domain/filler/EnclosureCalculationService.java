package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureBoardDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenPriceCatalogKeys;
import pl.lucki.furniture_api.kitchen.domain.pricing.CatalogPriceResult;
import pl.lucki.furniture_api.kitchen.domain.pricing.KitchenPriceResolver;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@Slf4j
@Service
public class EnclosureCalculationService {

    private static final int BOARD_THICKNESS_MM = 18;
    private PriceCatalogFacade priceCatalogFacade;

    public EnclosureCalculationService() {
        this(null);
    }

    @Autowired
    public EnclosureCalculationService(@Nullable PriceCatalogFacade priceCatalogFacade) {
        this.priceCatalogFacade = priceCatalogFacade;
    }

    public List<EnclosureResponse> calculateEnclosures(
            List<ProjectCabinetRequest> cabinets,
            UserSettingsResponse globalSettings) {
        return calculateEnclosures(cabinets, globalSettings, defaultPlinthHeightMm(globalSettings));
    }

    private List<EnclosureResponse> calculateEnclosures(
            List<ProjectCabinetRequest> cabinets,
            UserSettingsResponse globalSettings,
            int plinthHeightMm) {

        List<EnclosureResponse> result = new ArrayList<>();

        if (cabinets == null || cabinets.isEmpty()) {
            return result;
        }

        for (ProjectCabinetRequest cabinet : cabinets) {
            int distMm = resolveDistanceFromWall(cabinet, globalSettings);

            EnclosureConfig left = cabinet.getLeftEnclosure();
            if (left != null && left.getType() != null && left.getType() != EnclosureType.NONE) {
                result.add(calculateEnclosureSide(cabinet, left, true, distMm, plinthHeightMm, globalSettings));
            }

            EnclosureConfig right = cabinet.getRightEnclosure();
            if (right != null && right.getType() != null && right.getType() != EnclosureType.NONE) {
                result.add(calculateEnclosureSide(cabinet, right, false, distMm, plinthHeightMm, globalSettings));
            }
        }

        log.debug("Enclosure calculation complete: {} enclosure(s) generated for {} cabinet(s)",
                result.size(), cabinets.size());
        return result;
    }

    public List<EnclosureResponse> calculateEnclosures(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            UserSettingsResponse globalSettings) {
        int plinthHeightMm = resolvePlinthHeightMm(wall, globalSettings);
        if (wall == null || wall.getWallType() != WallTypeEnum.ISLAND) {
            return calculateEnclosures(cabinets, globalSettings, plinthHeightMm);
        }
        return calculateIslandEnclosures(wall, cabinets, plinthHeightMm, globalSettings);
    }

    public int calculateOuterWidthMm(EnclosureConfig config, int fillerWidthMm) {
        if (config == null || config.getType() == null || config.getType() == EnclosureType.NONE) {
            return 0;
        }

        if (config.getType() == EnclosureType.PARALLEL_FILLER_STRIP) {
            return config.getFillerWidthOverrideMm() != null
                    ? config.getFillerWidthOverrideMm()
                    : fillerWidthMm;
        }

        return BOARD_THICKNESS_MM;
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
            int plinthHeightMm,
            UserSettingsResponse settings) {

        int corpusH = cabinet.getHeight();
        int fillerWidthMm = (config.getFillerWidthOverrideMm() != null)
                ? config.getFillerWidthOverrideMm()
                : settings.getDefaultFillerWidthMm();
        int supportHReduction = settings.getDefaultSupportHeightReductionMm();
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
                    boards.add(createBoard("Cokół prostopadły", distMm, plinthHeightMm, materialPrice));
                }
            }
            case SIDE_PLATE_TO_FLOOR -> {
                if (isUpper) {
                    boards.add(createBoard("Płyta boczna do sufitu", distMm, corpusH - frontGapMm + upperFillerH,
                            materialPrice));
                } else {
                    boards.add(createBoard("Płyta boczna do podłogi", distMm, corpusH + plinthHeightMm,
                            materialPrice));
                }
            }
            case PARALLEL_FILLER_STRIP -> {
                boards.add(createBoard("Blenda boczna", fillerWidthMm, corpusH - 2 * frontGapMm, materialPrice));
                if (config.isSupportPlate()) {
                    // Bug-fix 2026-06-08: podpora blendy równoległej musi być (prawie) tak szeroka jak sama blenda.
                    // supportWidthReductionMm (~50mm) jest skalibrowane pod płyty boczne, gdzie szerokość = distMm (~560mm).
                    // Dla wąskiej blendy (fillerWidthMm ~50mm) odejmowanie 50mm dawało 0 → clamp do 1mm (podpora "1mm grubości").
                    // Podpora ma być równa szerokości blendy (klamp do >=1 tylko jako zabezpieczenie przed degeneracją).
                    int supportW = Math.max(1, fillerWidthMm);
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

    private List<EnclosureResponse> calculateIslandEnclosures(
            ProjectWallRequest wall,
            List<ProjectCabinetRequest> cabinets,
            int plinthHeightMm,
            UserSettingsResponse settings) {
        List<EnclosureResponse> result = new ArrayList<>(calculateEnclosures(cabinets, settings, plinthHeightMm));
        if (cabinets == null || cabinets.isEmpty()) {
            return result;
        }

        int maxCabinetHeight = cabinets.stream()
                .mapToInt(ProjectCabinetRequest::getHeight)
                .max()
                .orElse(0);
        int panelHeightMm = maxCabinetHeight + plinthHeightMm;
        int islandDepthMm = wall.getIslandDepthMm() != null ? wall.getIslandDepthMm() : 900;
        IslandAdjacentSideEnum adjacent = wall.getAdjacentToWall() != null
                ? wall.getAdjacentToWall()
                : IslandAdjacentSideEnum.NONE;
        boolean hasBackCabinets = cabinets.stream()
                .anyMatch(cabinet -> cabinet.getCabinetSide() == CabinetSideEnum.BACK);

        CatalogPriceResult materialPrice = resolveNamedPrice(KitchenPriceCatalogKeys.ENCLOSURE_BOARD_PER_M2);
        CatalogPriceResult cuttingPrice = resolveNamedPrice(KitchenPriceCatalogKeys.ENCLOSURE_CUTTING_PER_METER);

        if (Boolean.TRUE.equals(wall.getLeftSidePanelEnabled()) && adjacent != IslandAdjacentSideEnum.LEFT) {
            result.add(buildIslandPanelResponse(
                    "ISLAND_LEFT_PANEL",
                    true,
                    EnclosureType.SIDE_PLATE_TO_FLOOR,
                    "Panel boczny wyspy",
                    islandDepthMm,
                    panelHeightMm,
                    materialPrice,
                    cuttingPrice));
        }

        if (Boolean.TRUE.equals(wall.getRightSidePanelEnabled()) && adjacent != IslandAdjacentSideEnum.RIGHT) {
            result.add(buildIslandPanelResponse(
                    "ISLAND_RIGHT_PANEL",
                    false,
                    EnclosureType.SIDE_PLATE_TO_FLOOR,
                    "Panel boczny wyspy",
                    islandDepthMm,
                    panelHeightMm,
                    materialPrice,
                    cuttingPrice));
        }

        if (Boolean.TRUE.equals(wall.getBackBlendaEnabled())
                && adjacent != IslandAdjacentSideEnum.BACK
                && !hasBackCabinets) {
            result.add(buildIslandPanelResponse(
                    "ISLAND_BACK_BLENDA",
                    false,
                    EnclosureType.PARALLEL_FILLER_STRIP,
                    "Tylna blenda dekoracyjna wyspy",
                    wall.getWidthMm(),
                    panelHeightMm,
                    materialPrice,
                    cuttingPrice));
        }

        return result;
    }

    private int resolvePlinthHeightMm(@Nullable ProjectWallRequest wall, UserSettingsResponse settings) {
        if (wall != null && wall.getPlinth() != null && wall.getPlinth().getHeightMm() != null) {
            return wall.getPlinth().getHeightMm();
        }
        return defaultPlinthHeightMm(settings);
    }

    private int defaultPlinthHeightMm(UserSettingsResponse settings) {
        return settings.getDefaultPlinthHeightMm() != null
                ? settings.getDefaultPlinthHeightMm()
                : 100;
    }

    private EnclosureResponse buildIslandPanelResponse(
            String cabinetId,
            boolean leftSide,
            EnclosureType enclosureType,
            String label,
            int widthMm,
            int heightMm,
            CatalogPriceResult materialPrice,
            CatalogPriceResult cuttingPrice) {
        EnclosureBoardDto board = createBoard(label, widthMm, heightMm, materialPrice);
        BigDecimal materialCost = board.getMaterialCost();
        BigDecimal cuttingCost = calculateCuttingCost(widthMm, heightMm, cuttingPrice.price());
        List<String> missingPriceEntries = missingEntries(materialPrice, cuttingPrice);

        return EnclosureResponse.builder()
                .cabinetId(cabinetId)
                .leftSide(leftSide)
                .enclosureType(enclosureType)
                .boards(List.of(board))
                .materialCost(materialCost)
                .cuttingCost(cuttingCost)
                .totalCost(materialCost.add(cuttingCost))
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
        return KitchenPriceResolver.resolveNamedPrice(entryName, priceCatalogFacade);
    }

    private List<String> missingEntries(CatalogPriceResult... results) {
        return java.util.Arrays.stream(results)
                .map(CatalogPriceResult::missingEntry)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }
}
