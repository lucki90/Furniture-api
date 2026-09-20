package pl.lucki.furniture_api.domain.job.cutting.supplier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.job.cutting.BoardGroupingKey;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

import java.util.Arrays;
import java.util.List;

/**
 * Domyślny dostawca arkuszy — formaty handlowe z konfiguracji, bez magazynu.
 *
 * <p>Odwzorowuje dzisiejszy stan systemu: kupujemy nowe płyty w kilku standardowych formatach i żadnej z nich
 * realnie nie brakuje. Skończoność puli i tak musi być wyrażona, więc format kupowany „na żądanie” dostaje
 * {@link #ON_DEMAND_SHEET_COUNT} sztuk — packer widzi zwykłą, skończoną listę i ta sama pętla obsłuży później
 * realny magazyn z kilkoma sztukami danego arkusza.</p>
 */
@Component
@RequiredArgsConstructor
public class ConfigStockSheetSupplier implements StockSheetSupplier {

    /**
     * Liczba sztuk przypisywana formatowi kupowanemu na żądanie. Wysoka na tyle, żeby nie ograniczać rozkroju,
     * ale skończona, bo model puli nie zna nieskończoności.
     */
    static final int ON_DEMAND_SHEET_COUNT = 1000;

    private final SheetConfigProvider sheetConfigProvider;

    @Override
    public List<StockSheetSpec> sheetsFor(BoardGroupingKey key, WasteSheetSizeMode sheetSizeMode) {
        int[][] sizes = sheetConfigProvider.getAvailableSheetSizes(sheetSizeMode);
        return Arrays.stream(sizes)
                .map(size -> new StockSheetSpec(size[0], size[1], key.material(), key.color(), key.boardThickness(),
                        ON_DEMAND_SHEET_COUNT, SheetOrigin.NEW_SHEET))
                .toList();
    }
}
