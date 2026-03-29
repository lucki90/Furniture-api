package pl.lucki.furniture_api.infrastructure.service.pricing.imports;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.read.listener.PageReadListener;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceImportResultResponse;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceImportResultResponse.ImportError;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;

/**
 * @deprecated Zastąpiony przez {@link pl.lucki.furniture_api.api.prices.UserBoardPriceService#importCsv}.
 * Ten serwis tworzył jedynie PriceEntryEntity (flat, bez powiązania z materiałem/kolorem/grubością).
 * Nowa implementacja tworzy BoardVariantEntity + PriceEntryEntity z pełnymi metadanymi
 * i obsługuje upsert po (materialCode+thicknessMm+colorCode+varnished).
 * <p>
 * Zachowany tymczasowo na potrzeby importu z plików Excel (importFromExcel).
 * Po dodaniu obsługi Excel do UserBoardPriceService — usunąć całkowicie.
 */
@Deprecated(since = "2026-03-27", forRemoval = true)
@Service
@RequiredArgsConstructor
@Slf4j
public class PriceImportService {

    private final PriceCatalogService priceCatalogService;
    private final PriceHistoryService priceHistoryService;

    /**
     * Importuje ceny z pliku CSV lub Excel.
     *
     * @param file plik do importu
     * @return wynik importu z listą błędów
     */
    @Transactional
    public PriceImportResultResponse importPrices(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw PriceImportException.unsupportedFileType("null");
        }

        String filenameLower = filename.toLowerCase();

        if (filenameLower.endsWith(".csv")) {
            return importFromCsv(file);
        } else if (filenameLower.endsWith(".xlsx") || filenameLower.endsWith(".xls")) {
            return importFromExcel(file);
        } else {
            throw PriceImportException.unsupportedFileType(filename);
        }
    }

    /**
     * Importuje ceny z pliku CSV.
     */
    private PriceImportResultResponse importFromCsv(MultipartFile file) {
        List<PriceImportRow> rows = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))
                .withCSVParser(new CSVParserBuilder().withSeparator(';').build())
                .withSkipLines(1) // Pomiń nagłówek
                .build()) {

            List<String[]> lines = reader.readAll();
            int rowNumber = 2; // Zaczynamy od 2 (po nagłówku)

            for (String[] line : lines) {
                addParsedCsvLine(line, rowNumber, rows, errors);
                rowNumber++;
            }

        } catch (IOException | CsvException e) {
            log.error("Failed to parse CSV file", e);
            throw PriceImportException.parseError(e.getMessage());
        }

        return processImportRows(rows, errors);
    }

    private void addParsedCsvLine(String[] line, int rowNumber, List<PriceImportRow> rows, List<ImportError> errors) {
        try {
            PriceImportRow row = parseCsvLine(line, rowNumber);
            rows.add(row);
        } catch (Exception e) {
            errors.add(ImportError.builder()
                    .rowNumber(rowNumber)
                    .message(e.getMessage())
                    .build());
        }
    }

    /**
     * Parsuje linię CSV na obiekt PriceImportRow.
     */
    private PriceImportRow parseCsvLine(String[] line, int rowNumber) {
        if (line.length < 4) {
            throw new IllegalArgumentException("Row " + rowNumber + " has less than 4 columns");
        }

        return PriceImportRow.builder()
                .name(getValueOrNull(line, 0))
                .unit(getValueOrNull(line, 1))
                .currency(getValueOrNull(line, 2))
                .currentPrice(parsePrice(getValueOrNull(line, 3), rowNumber))
                .sourceUrl(getValueOrNull(line, 4))
                .urlSelector(getValueOrNull(line, 5))
                .description(getValueOrNull(line, 6))
                .build();
    }

    private String getValueOrNull(String[] line, int index) {
        if (index >= line.length) {
            return null;
        }
        String value = line[index].trim();
        return value.isEmpty() ? null : value;
    }

    private BigDecimal parsePrice(String value, int rowNumber) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Price is required in row " + rowNumber);
        }
        try {
            // Obsłuż przecinek jako separator dziesiętny
            String normalized = value.replace(",", ".");
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price format in row " + rowNumber + ": " + value);
        }
    }

    /**
     * Importuje ceny z pliku Excel.
     */
    private PriceImportResultResponse importFromExcel(MultipartFile file) {
        List<PriceImportRow> rows = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();

        try {
            EasyExcelFactory.read(file.getInputStream(), PriceImportRow.class,
                            new PageReadListener<PriceImportRow>(rows::addAll))
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            log.error("Failed to parse Excel file", e);
            throw PriceImportException.parseError(e.getMessage());
        }

        return processImportRows(rows, errors);
    }

    /**
     * Przetwarza wiersze importu i zapisuje do bazy.
     */
    private PriceImportResultResponse processImportRows(List<PriceImportRow> rows, List<ImportError> errors) {
        int successCount = 0;
        int rowNumber = 2; // Zaczynamy od 2 (po nagłówku)

        for (PriceImportRow row : rows) {
            try {
                if (!row.isValid()) {
                    errors.add(ImportError.builder()
                            .rowNumber(rowNumber)
                            .message("Missing required fields (unit, currentPrice)")
                            .build());
                    rowNumber++;
                    continue;
                }

                saveImportedPrice(row);
                successCount++;

            } catch (Exception e) {
                log.warn("Failed to import row {}: {}", rowNumber, e.getMessage());
                errors.add(ImportError.builder()
                        .rowNumber(rowNumber)
                        .message(e.getMessage())
                        .build());
            }
            rowNumber++;
        }

        return PriceImportResultResponse.builder()
                .totalRows(rows.size())
                .successfulImports(successCount)
                .failedImports(errors.size())
                .errors(errors.isEmpty() ? null : errors)
                .build();
    }

    /**
     * Zapisuje zaimportowaną cenę do bazy.
     */
    private void saveImportedPrice(PriceImportRow row) {
        PriceEntryEntity entity = PriceEntryEntity.builder()
                .name(row.getName())
                .description(row.getDescription())
                .unit(row.getUnit())
                .currency(row.getCurrency() != null ? row.getCurrency() : "PLN")
                .currentPrice(row.getCurrentPrice())
                .sourceUrl(row.getSourceUrl())
                .urlSelector(row.getUrlSelector())
                .isActive(true)
                .build();

        PriceEntryEntity saved = priceCatalogService.save(entity);

        // Zapisz początkową cenę w historii
        priceHistoryService.recordPriceChange(saved, PriceHistoryService.SOURCE_IMPORT);

        log.debug("Imported price entry|id={}|name={}|price={}",
                saved.getId(), saved.getName(), saved.getCurrentPrice());
    }
}
