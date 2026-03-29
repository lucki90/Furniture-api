package pl.lucki.furniture_api.infrastructure.service.pricing.imports;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceImportResultResponse;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;

/**
 * Unit tests for PriceImportService — import cen z CSV.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PriceImportService")
class PriceImportServiceTest {

    @Mock
    private PriceCatalogService priceCatalogService;
    @Mock
    private PriceHistoryService priceHistoryService;

    private PriceImportService service;

    @BeforeEach
    void setUp() {
        service = new PriceImportService(priceCatalogService, priceHistoryService);
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private MockMultipartFile csvFile(String name, String content) {
        return new MockMultipartFile(
                "file",
                name,
                "text/csv",
                content.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static final String CSV_HEADER = "name;unit;currency;currentPrice;sourceUrl;urlSelector;description\n";

    private PriceEntryEntity savedEntity(Long id, BigDecimal price) {
        return PriceEntryEntity.builder()
                .id(id)
                .name("Test")
                .unit("m2")
                .currency("PLN")
                .currentPrice(price)
                .isActive(true)
                .build();
    }

    // ── routing według rozszerzenia ──────────────────────────────────────────

    @Nested
    @DisplayName("Routing pliku (rozszerzenie)")
    class FileRoutingTests {

        @Test
        @DisplayName("Plik .csv — przetwarzany jako CSV")
        void csvFile_processedAsCsv() {
            when(priceCatalogService.save(any())).thenReturn(savedEntity(1L, BigDecimal.valueOf(80)));
            String content = CSV_HEADER + "Płyta wiórowa;m2;PLN;80.00;;; \n";
            MockMultipartFile file = csvFile("prices.csv", content);

            PriceImportResultResponse result = service.importPrices(file);

            assertThat(result.getSuccessfulImports()).isEqualTo(1);
        }

        @Test
        @DisplayName("Nieobsługiwane rozszerzenie (.pdf) — PriceImportException")
        void unsupportedExtension_throwsException() {
            MockMultipartFile file = csvFile("prices.pdf", "data");
            assertThatThrownBy(() -> service.importPrices(file))
                    .isInstanceOf(PriceImportException.class);
        }

        @Test
        @DisplayName("Brak nazwy pliku (null) — PriceImportException")
        void nullFilename_throwsException() {
            MockMultipartFile file = new MockMultipartFile("file", (String) null, "text/csv",
                    "data".getBytes());
            assertThatThrownBy(() -> service.importPrices(file))
                    .isInstanceOf(PriceImportException.class);
        }
    }

    // ── import CSV — poprawne wiersze ────────────────────────────────────────

    @Nested
    @DisplayName("Import CSV — poprawne dane")
    class CsvValidRowsTests {

        @Test
        @DisplayName("1 poprawny wiersz — successfulImports=1, errors=null/puste")
        void oneValidRow_success() {
            when(priceCatalogService.save(any())).thenReturn(savedEntity(1L, BigDecimal.valueOf(80)));
            String content = CSV_HEADER + "Płyta wiórowa;m2;PLN;80.00;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getSuccessfulImports()).isEqualTo(1);
            assertThat(result.getFailedImports()).isEqualTo(0);
            assertThat(result.getErrors()).isNullOrEmpty();
        }

        @Test
        @DisplayName("Cena z przecinkiem jako separatorem dziesiętnym (80,50) — parsowana poprawnie")
        void priceWithComma_parsedCorrectly() {
            when(priceCatalogService.save(any())).thenReturn(savedEntity(1L, BigDecimal.valueOf(80.5)));
            // Przy separatorze ; przecinek dziesiętny nie wymaga cudzysłowów
            String content = CSV_HEADER + "MDF;m2;PLN;80,50;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getSuccessfulImports()).isEqualTo(1);
        }

        @Test
        @DisplayName("3 poprawne wiersze — totalRows=3, successfulImports=3")
        void threeValidRows_allSuccessful() {
            when(priceCatalogService.save(any()))
                    .thenReturn(savedEntity(1L, BigDecimal.valueOf(80)))
                    .thenReturn(savedEntity(2L, BigDecimal.valueOf(90)))
                    .thenReturn(savedEntity(3L, BigDecimal.valueOf(100)));

            String content = CSV_HEADER
                    + "Płyta A;m2;PLN;80.00;;;\n"
                    + "Płyta B;m2;PLN;90.00;;;\n"
                    + "Płyta C;m2;PLN;100.00;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getTotalRows()).isEqualTo(3);
            assertThat(result.getSuccessfulImports()).isEqualTo(3);
        }

        @Test
        @DisplayName("Poprawny import — zapisuje cenę i historię")
        void validRow_savesEntityAndHistory() {
            PriceEntryEntity saved = savedEntity(1L, BigDecimal.valueOf(80));
            when(priceCatalogService.save(any())).thenReturn(saved);

            String content = CSV_HEADER + "Płyta wiórowa;m2;PLN;80.00;;;\n";
            service.importPrices(csvFile("p.csv", content));

            verify(priceCatalogService, times(1)).save(any());
            verify(priceHistoryService, times(1)).recordPriceChange(
                    eq(saved), eq(PriceHistoryService.SOURCE_IMPORT));
        }
    }

    // ── import CSV — błędne wiersze ──────────────────────────────────────────

    @Nested
    @DisplayName("Import CSV — błędne dane")
    class CsvInvalidRowsTests {

        @Test
        @DisplayName("Brak ceny (puste pole) — failedImports=1, errors z numerem wiersza")
        void missingPrice_reportedAsError() {
            String content = CSV_HEADER + "Płyta wiórowa;m2;PLN;;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getFailedImports()).isEqualTo(1);
            assertThat(result.getErrors()).isNotNull().hasSize(1);
            assertThat(result.getErrors().get(0).getRowNumber()).isEqualTo(2);
        }

        @Test
        @DisplayName("Nieprawidłowy format ceny (abc) — error z informacją o wierszu")
        void invalidPriceFormat_reportedAsError() {
            String content = CSV_HEADER + "Płyta wiórowa;m2;PLN;abc;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getFailedImports()).isEqualTo(1);
            assertThat(result.getErrors()).isNotNull().hasSize(1);
        }

        @Test
        @DisplayName("Za mało kolumn (< 4) — error z informacją o wierszu")
        void tooFewColumns_reportedAsError() {
            String content = CSV_HEADER + "Płyta wiórowa;m2\n";  // tylko 2 kolumny

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getFailedImports()).isEqualTo(1);
        }

        @Test
        @DisplayName("Brak jednostki (unit=null) — wiersz niepoprawny, failedImports=1")
        void missingUnit_failedImport() {
            String content = CSV_HEADER + "Płyta wiórowa;;PLN;80.00;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            // unit=null → isValid()=false → błąd
            assertThat(result.getFailedImports()).isEqualTo(1);
            verify(priceCatalogService, never()).save(any());
        }

        @Test
        @DisplayName("Mix: 2 poprawne + 1 błędny — successfulImports=2, failedImports=1")
        void mixedRows_partialSuccess() {
            when(priceCatalogService.save(any()))
                    .thenReturn(savedEntity(1L, BigDecimal.valueOf(80)))
                    .thenReturn(savedEntity(2L, BigDecimal.valueOf(90)));

            String content = CSV_HEADER
                    + "Płyta A;m2;PLN;80.00;;;\n"
                    + "Płyta B;m2;PLN;abc;;;\n"   // błędna cena
                    + "Płyta C;m2;PLN;90.00;;;\n";

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getSuccessfulImports()).isEqualTo(2);
            assertThat(result.getFailedImports()).isEqualTo(1);
        }

        @Test
        @DisplayName("Nagłówek pomijany — nie liczony jako wiersz danych")
        void headerSkipped_notCountedAsRow() {
            String content = CSV_HEADER;  // tylko nagłówek, brak danych

            PriceImportResultResponse result = service.importPrices(csvFile("p.csv", content));

            assertThat(result.getTotalRows()).isEqualTo(0);
            assertThat(result.getSuccessfulImports()).isEqualTo(0);
        }
    }
}
