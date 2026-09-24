package pl.lucki.furniture_api.domain.job.cutting;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.CutDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.OffcutDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.PlacementDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.SheetDto;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.OffcutCandidate;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.offcut.OffcutClassifier;
import pl.lucki.furniture_api.domain.job.cutting.offcut.OffcutPolicy;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/**
 * Buduje odpowiedź wizualizacji na podstawie tego samego wyniku rozkroju, którego używa wycena inline.
 * Pole nazwane w kontrakcie JSON odpadem oznacza sumę wolnych prostokątów ({@link SheetLayout#freeArea()});
 * materiał zabrany przez rzaz jest raportowany niezależnie i nie jest doliczany do tej wartości.
 */
@Service
@RequiredArgsConstructor
public class CuttingLayoutService {

    private final OptimalCuttingCalculator cuttingCalculator;
    private final UserSettingsService userSettingsService;
    private final OffcutClassifier offcutClassifier = new OffcutClassifier(OffcutPolicy.defaultPolicy());

    /**
     * Liczy rozkrój listy formatek z BOM-u według bieżących ustawień użytkownika.
     *
     * @param boards formatki zwrócone wcześniej przez backend
     * @return kompletny opis layoutu do wizualizacji
     */
    public CuttingLayoutResponse calculate(List<BoardDto> boards) {
        List<BoardDto> safeBoards = boards == null ? List.of() : boards;
        CuttingSettings settings = toCuttingSettings(userSettingsService.getSettings());
        CuttingCalculationResult calculation = cuttingCalculator.calculate(
                new LinkedHashSet<>(safeBoards), settings);
        return toResponse(calculation.sheetLayouts());
    }

    private CuttingSettings toCuttingSettings(UserSettingsResponse settings) {
        WasteFilterSettings wasteFilter = new WasteFilterSettings(
                Boolean.TRUE.equals(settings.getWasteChipboardEnabled()),
                Boolean.TRUE.equals(settings.getWasteHdfEnabled()),
                Boolean.TRUE.equals(settings.getWasteMdfEnabled()));
        return new CuttingSettings(
                wasteFilter,
                Boolean.TRUE.equals(settings.getGrainContinuityEnabled()),
                WasteSheetSizeMode.fromString(settings.getDefaultSheetSizeMode()),
                CuttingSettings.resolveKerfMm(settings.getCuttingKerfMm()),
                OptimizationPriority.fromString(settings.getCuttingOptimizationPriority()));
    }

    private CuttingLayoutResponse toResponse(List<SheetLayout> layouts) {
        List<SheetDto> sheets = java.util.stream.IntStream.range(0, layouts.size())
                .mapToObj(index -> toSheetDto(index + 1, layouts.get(index)))
                .toList();
        long totalSheetArea = layouts.stream().mapToLong(SheetLayout::sheetArea).sum();
        long totalUsedArea = layouts.stream().mapToLong(SheetLayout::usedArea).sum();
        long totalWasteArea = layouts.stream().mapToLong(SheetLayout::freeArea).sum();
        long totalKerfArea = layouts.stream().mapToLong(SheetLayout::kerfArea).sum();
        long totalCutLength = layouts.stream().mapToLong(SheetLayout::cutLength).sum();
        int totalCutCount = layouts.stream().mapToInt(SheetLayout::cutCount).sum();
        double utilization = totalSheetArea == 0 ? 0.0 : (double) totalUsedArea / totalSheetArea;
        return new CuttingLayoutResponse(
                sheets,
                sheets.size(),
                totalCutLength,
                totalCutCount,
                totalSheetArea,
                totalUsedArea,
                totalWasteArea,
                totalKerfArea,
                utilization);
    }

    private SheetDto toSheetDto(int index, SheetLayout layout) {
        Set<OffcutKey> usefulOffcuts = new HashSet<>();
        for (OffcutCandidate candidate : offcutClassifier.classify(layout)) {
            usefulOffcuts.add(new OffcutKey(
                    candidate.x(), candidate.y(), candidate.width(), candidate.height()));
        }
        List<OffcutDto> offcuts = layout.freeRectangles().stream()
                .map(node -> toOffcutDto(node, usefulOffcuts))
                .toList();
        return new SheetDto(
                index,
                layout.stockSpec().width(),
                layout.stockSpec().height(),
                layout.stockSpec().material(),
                layout.stockSpec().color(),
                layout.stockSpec().thickness(),
                layout.stockSpec().origin().name(),
                layout.kerfMm(),
                layout.placements().stream()
                        .map(placement -> new PlacementDto(
                                placement.x(), placement.y(), placement.width(), placement.height(),
                                placement.rotated(), placement.boardRef(), placement.label()))
                        .toList(),
                layout.cuts().stream()
                        .map(cut -> new CutDto(
                                cut.axis().name(), cut.coord(), cut.from(), cut.to(), cut.length(), cut.depth()))
                        .toList(),
                offcuts,
                layout.usedArea(),
                layout.freeArea(),
                layout.kerfArea(),
                layout.cutLength(),
                layout.cutCount(),
                layout.utilization());
    }

    private OffcutDto toOffcutDto(CutNode node, Set<OffcutKey> usefulOffcuts) {
        OffcutKey key = new OffcutKey(node.x(), node.y(), node.width(), node.height());
        return new OffcutDto(
                node.x(), node.y(), node.width(), node.height(), node.area(), usefulOffcuts.contains(key));
    }

    private record OffcutKey(int x, int y, int width, int height) {
    }
}
