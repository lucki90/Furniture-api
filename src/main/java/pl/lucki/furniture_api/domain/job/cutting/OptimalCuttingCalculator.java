package pl.lucki.furniture_api.domain.job.cutting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.grain.GrainAxis;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.cutting.engine.CuttingOptimizationResult;
import pl.lucki.furniture_api.domain.job.cutting.engine.CuttingOptimizer;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.supplier.StockSheetSupplier;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;

/**
 * Fasada kalkulacji rozkroju płyt.
 *
 * <p>Grupuje formatki po materiale, pobiera dostępne arkusze, uruchamia deterministyczny silnik gilotynowy i mapuje
 * jego wynik na dotychczasowe DTO wyceny. Surowe układy arkuszy są zwracane razem z wyceną, dzięki czemu kolejne
 * warstwy mogą je wizualizować bez ponownego liczenia rozkroju.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OptimalCuttingCalculator {

    private static final int SQ_MM_IN_SQ_METER = 1_000_000;
    private static final int PRICE_SCALE = 6;
    private static final int DISPLAY_SCALE = 2;
    private final SheetConfigProvider sheetConfigProvider;
    private final JobCatalogService jobCatalogService;
    private final StockSheetSupplier stockSheetSupplier;
    private final CuttingOptimizer cuttingOptimizer = new CuttingOptimizer();

    /**
     * Oblicza prace cięcia i odpady dla podanego zestawu formatek z ustawieniami domyślnymi.
     *
     * @param boardSet zestaw formatek do wycięcia
     * @return wynik zawierający prace cięcia, odpady i układy arkuszy
     */
    public CuttingCalculationResult calculate(Set<BoardDto> boardSet) {
        return calculate(boardSet, CuttingSettings.DEFAULT);
    }

    /**
     * Oblicza prace cięcia, odpady i układy arkuszy dla podanego zestawu formatek.
     *
     * <p>Filtrowanie odpadu dotyczy wyłącznie wpisów {@link SheetWasteDto}. Praca cięcia i sam rozkrój powstają
     * zawsze, niezależnie od ustawień naliczania odpadu.</p>
     *
     * <p>Przy włączonej ciągłości słojów formatki wrażliwe na kierunek są przekazywane do silnika z zakazem
     * obrotu.</p>
     *
     * @param boardSet zestaw formatek do wycięcia
     * @param settings ustawienia rozkroju użytkownika
     * @return wynik zawierający prace cięcia, przefiltrowane odpady i układy arkuszy
     */
    public CuttingCalculationResult calculate(Set<BoardDto> boardSet, CuttingSettings settings) {
        if (boardSet == null || boardSet.isEmpty()) {
            return CuttingCalculationResult.empty();
        }

        List<CuttingDto> cuttingJobs = new ArrayList<>();
        List<SheetWasteDto> wasteComponents = new ArrayList<>();
        List<SheetLayout> sheetLayouts = new ArrayList<>();

        Map<BoardGroupingKey, List<BoardDto>> boardsMap = boardSet.stream()
                .flatMap(board -> Collections.nCopies(board.getQuantity(), board).stream())
                .collect(Collectors.groupingBy(
                        board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.getMaterial())
                ));

        boardsMap.forEach((key, boardDtoList) -> {
            validateMetadata(key);
            List<PanelSpec> panels = boardDtoList.stream()
                    .map(board -> toPanelSpec(board, settings.grainContinuityEnabled()))
                    .toList();
            CuttingOptimizationResult optimization = cuttingOptimizer.optimize(
                    stockSheetSupplier.sheetsFor(key, settings.sheetSizeMode()),
                    panels,
                    settings.kerfMm(),
                    settings.optimizationPriority());
            ensureAllPanelsPlaced(optimization);
            List<SheetLayout> layouts = optimization.layout().layouts();

            CuttingDto cuttingDto = createCuttingDto(key, layouts);
            cuttingJobs.add(cuttingDto);

            if (settings.wasteFilter().shouldCalculateWasteFor(key.material())) {
                SheetWasteDto wasteDto = createWasteDto(key, boardDtoList, layouts);
                wasteComponents.add(wasteDto);
            }
            sheetLayouts.addAll(layouts);
        });

        return new CuttingCalculationResult(cuttingJobs, wasteComponents, sheetLayouts);
    }

    private void validateMetadata(BoardGroupingKey key) {
        new CuttingDisplayInfo(key.boardThickness(), key.color(), key.material()).toTranslationKeys();
    }

    /**
     * Formatka w orientacji zgodnej ze słojem: wymiar wzdłuż słoja leży na długiej osi arkusza (wysokość
     * {@code PanelSpec}). Kierunek {@link GrainAxis#ANY} wolno obracać zawsze, kierunek stały — tylko przy wyłączonej
     * ciągłości słoi.
     */
    private PanelSpec toPanelSpec(BoardDto board, boolean grainContinuityEnabled) {
        GrainAxis grainAxis = board.getGrainAxis() != null
                ? board.getGrainAxis()
                : GrainDirections.DEFAULT.axisFor(board.getBoardName());
        boolean rotatable = !grainContinuityEnabled || grainAxis == GrainAxis.ANY;
        String boardRef = board.getBoardName() == null ? "BOARD" : board.getBoardName();
        String label = board.getBoardNameLabel() == null ? boardRef : board.getBoardNameLabel();
        return grainAxis == GrainAxis.ALONG_SIDE_X
                ? new PanelSpec(board.getSideY(), board.getSideX(), rotatable, boardRef, label)
                : new PanelSpec(board.getSideX(), board.getSideY(), rotatable, boardRef, label);
    }

    private void ensureAllPanelsPlaced(CuttingOptimizationResult optimization) {
        if (optimization.allPlaced()) {
            return;
        }
        PanelSpec panel = optimization.layout().unplaced().get(0);
        log.error("Formatka {} jest zbyt duża, żeby zmieścić się na dostępnym arkuszu", panel);
        throw new JobServiceException(
                "ex.calculation.job.rectangle.too.large",
                "Rectangle %s is too large to fit on a single sheet.".formatted(panel),
                Map.of("rectangle", panel.toString()));
    }

    private CuttingDto createCuttingDto(BoardGroupingKey key, List<SheetLayout> layouts) {
        long totalCuttingLength = layouts.stream().mapToLong(SheetLayout::cutLength).sum();
        // Hurtownie rozliczają rozpoczęty metr; mnożnik pozwala skalibrować ich narzut technologiczny.
        double totalCuttingInMeters = BigDecimal.valueOf(totalCuttingLength)
                .multiply(BigDecimal.valueOf(sheetConfigProvider.getCuttingLengthFactor()))
                .divide(BigDecimal.valueOf(sheetConfigProvider.getMmInMeter()), 0, RoundingMode.CEILING)
                .doubleValue();

        CuttingTypeEnum cuttingTypeEnum = CuttingTypeEnum.getByBoardThickness(
                key.boardThickness(), sheetConfigProvider.getCuttingThicknessThreshold());
        CuttingDisplayInfo cuttingInfo = new CuttingDisplayInfo(key.boardThickness(), key.color(), key.material());

        String jobCode = JobCategoryEnum.BOARD_CUTTING.name();
        String variantCode = cuttingTypeEnum.name();
        String translationKey = jobCatalogService.getVariant(jobCode, variantCode)
                .map(JobCatalogService.JobVariantDto::translationKey)
                .orElse(null);

        return CuttingDto.builder()
                .category(jobCode)
                .type(variantCode)
                .translationKey(translationKey)
                .quantity(totalCuttingInMeters)
                .additionalInfo(cuttingInfo.toTranslationKeys())
                .thickness(key.boardThickness())
                .material(key.material())
                .color(key.color())
                .build();
    }

    private SheetWasteDto createWasteDto(BoardGroupingKey key, List<BoardDto> boardDtoList,
                                         List<SheetLayout> layouts) {
        // Cena odpadu z pierwszej znalezionej płyty z ceną (jeśli jest).
        BigDecimal sheetWastePrice = boardDtoList.stream()
                .filter(boardDto -> boardDto.getPriceEntry() != null && boardDto.getPriceEntry().hasPrice())
                .map(boardDto -> boardDto.getPriceEntry().getPrice())
                .findFirst()
                .orElse(BigDecimal.ZERO);

        long totalWasteArea = layouts.stream().mapToLong(SheetLayout::freeArea).sum();
        double wasteArea = BigDecimal.valueOf(totalWasteArea)
                .divide(new BigDecimal(SQ_MM_IN_SQ_METER), PRICE_SCALE, RoundingMode.HALF_UP)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP)
                .doubleValue();

        WasteDisplayInfo wasteInfo = new WasteDisplayInfo(key.boardThickness(), key.color(), key.material());

        return SheetWasteDto.builder()
                .category(ComponentCategoryEnum.SHEET_WASTE.name())
                .model(wasteInfo.toModelKey())
                .quantity(wasteArea)
                .additionalInfo(wasteInfo.toTranslationKeys())
                .priceEntry(PriceEntryDto.builder()
                        .price(sheetWastePrice)
                        .unit("m2")
                        .build())
                .totalPrice(sheetWastePrice.multiply(BigDecimal.valueOf(wasteArea)))
                .build();
    }
}

/** Metadane prezentacyjne pracy cięcia; generują klucze tłumaczeń dla frontendu. */
record CuttingDisplayInfo(int thicknessMm, String color, String material) {

    private static final String MM_SUFFIX = " mm";
    private static final String COLOR_PREFIX = "COLOR.";
    private static final String MATERIAL_PREFIX = "MATERIAL.";

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new JobServiceException(
                    "ex.calculation.job.board.metadata.missing",
                    "Board " + fieldName + " is required to build cutting display metadata."
            );
        }
        return value;
    }

    List<String> toTranslationKeys() {
        return List.of(
                thicknessMm + MM_SUFFIX,
                COLOR_PREFIX + requireValue(color, "color").toUpperCase(),
                MATERIAL_PREFIX + requireValue(material, "material").toUpperCase()
        );
    }
}

/** Metadane prezentacyjne odpadu arkuszowego; generują klucze tłumaczeń i klucz modelu dla frontendu. */
record WasteDisplayInfo(int thicknessMm, String color, String material) {

    private static final String MM_SUFFIX = " mm";
    private static final String COLOR_PREFIX = "COLOR.";
    private static final String MATERIAL_PREFIX = "MATERIAL.";

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new JobServiceException(
                    "ex.calculation.job.board.metadata.missing",
                    "Board " + fieldName + " is required to build waste display metadata."
            );
        }
        return value;
    }

    String toModelKey() {
        return MATERIAL_PREFIX + requireValue(material, "material").toUpperCase();
    }

    List<String> toTranslationKeys() {
        return List.of(
                thicknessMm + MM_SUFFIX,
                COLOR_PREFIX + requireValue(color, "color").toUpperCase()
        );
    }
}
