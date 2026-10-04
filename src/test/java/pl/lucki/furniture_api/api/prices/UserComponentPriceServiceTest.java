package pl.lucki.furniture_api.api.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Named.named;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.hibernate.validator.HibernateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse.CsvLineError;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserComponentPriceService")
class UserComponentPriceServiceTest {

    /**
     * Prawdziwy walidator Jakarta (Hibernate Validator) — import CSV musi stosować te same adnotacje DTO co REST.
     */
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private ComponentVariantRepository componentVariantRepository;
    @Mock
    private ComponentRepository componentRepository;
    @Mock
    private PriceCatalogService priceCatalogService;

    private UserComponentPriceService service;

    private ComponentEntity component;
    private ComponentVariantEntity variant;
    private PriceEntryEntity priceEntry;

    @BeforeEach
    void setUp() {
        service = new UserComponentPriceService(
                componentVariantRepository, componentRepository, priceCatalogService, VALIDATOR);

        component = new ComponentEntity();
        component.setId(10L);
        component.setCode("HINGE");
        component.setCategory("HINGE");
        component.setTranslationKey("COMPONENT.HINGE");
        component.setIsActive(true);

        priceEntry = PriceEntryEntity.builder()
                .id(100L)
                .name("HINGE GTV_STANDARD_QUIET")
                .unit("pcs")
                .currentPrice(new BigDecimal("2.50"))
                .build();

        variant = new ComponentVariantEntity();
        variant.setId(1L);
        variant.setComponent(component);
        variant.setModelCode("GTV_STANDARD_QUIET");
        variant.setAdditionalInfo(null);
        variant.setPriceEntryId(100L);
        variant.setIsActive(true);
    }

    @Nested
    @DisplayName("listAll()")
    class ListAll {

        @Test
        @DisplayName("returns all variants mapped to response DTOs")
        void returnsAllVariants() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            ComponentPriceResponse r = result.get(0);
            assertThat(r.getId()).isEqualTo(1L);
            assertThat(r.getComponentCode()).isEqualTo("HINGE");
            assertThat(r.getComponentName()).isEqualTo("COMPONENT.HINGE");
            assertThat(r.getCategory()).isEqualTo("HINGE");
            assertThat(r.getModelCode()).isEqualTo("GTV_STANDARD_QUIET");
            assertThat(r.getUnit()).isEqualTo("pcs");
            assertThat(r.getPricePerUnit()).isEqualByComparingTo("2.50");
            assertThat(r.isPriceConfigured()).isTrue();
            assertThat(r.isComponentActive()).isTrue();
            assertThat(r.isVariantActive()).isTrue();
            assertThat(r.getPriceEntryId()).isEqualTo(100L);
        }

        @Test
        @DisplayName("returns empty list when no variants exist")
        void returnsEmptyList() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of());
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("handles missing price entry gracefully — pricePerUnit=null, unit=null")
        void handlesMissingPriceEntry() {
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList())).thenReturn(Map.of());

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0)).extracting(
                            ComponentPriceResponse::getPricePerUnit,
                            ComponentPriceResponse::getUnit,
                            ComponentPriceResponse::isPriceConfigured)
                    .containsExactly(null, null, false);
        }

        @Test
        @DisplayName("reflects component inactive flag in response")
        void reflectsComponentInactive() {
            component.setIsActive(false);
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            ComponentPriceResponse r = service.listAll().get(0);

            assertThat(r.isComponentActive()).isFalse();
        }

        @Test
        @DisplayName("reflects variant inactive flag in response")
        void reflectsVariantInactive() {
            variant.setIsActive(false);
            when(componentVariantRepository.findAllWithComponent()).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(anyList()))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            ComponentPriceResponse r = service.listAll().get(0);

            assertThat(r.isVariantActive()).isFalse();
        }

        @Test
        @DisplayName("passes distinct priceEntryIds to batch lookup")
        void passesBatchPriceIds() {
            ComponentVariantEntity variant2 = new ComponentVariantEntity();
            variant2.setId(2L);
            variant2.setComponent(component);
            variant2.setModelCode("GTV_SILENT_SOFT");
            variant2.setPriceEntryId(100L); // same price entry
            variant2.setIsActive(true);

            when(componentVariantRepository.findAllWithComponent())
                    .thenReturn(List.of(variant, variant2));
            when(priceCatalogService.findPricesBatch(List.of(100L)))
                    .thenReturn(Map.of(100L, PriceEntryDto.fromEntity(priceEntry)));

            List<ComponentPriceResponse> result = service.listAll();

            assertThat(result).hasSize(2);
            verify(priceCatalogService).findPricesBatch(List.of(100L));
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("updates price and returns updated response")
        void updatesPrice() {
            BigDecimal newPrice = new BigDecimal("3.00");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("pcs").currentPrice(newPrice).build();

            when(componentVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            ComponentPriceResponse result = service.update(1L,
                    UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            assertThat(result.getPricePerUnit()).isEqualByComparingTo("3.00");
            assertThat(result.isPriceConfigured()).isTrue();
            assertThat(result.getComponentCode()).isEqualTo("HINGE");
            assertThat(result.getModelCode()).isEqualTo("GTV_STANDARD_QUIET");
            verify(priceCatalogService).updatePrice(100L, newPrice);
        }

        @Test
        @DisplayName("throws IllegalArgumentException when variant not found")
        void throwsWhenNotFound() {
            when(componentVariantRepository.findById(anyLong())).thenReturn(Optional.empty());

            UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                    .pricePerUnit(new BigDecimal("5.00"))
                    .build();

            BaseNotFoundException exception = assertThrows(BaseNotFoundException.class,
                    () -> service.update(99L, request));

            assertEquals("ex.component.variant.not.found", exception.getCode());
            assertEquals("Component variant not found: 99", exception.getLogMessage());
        }

        @Test
        @DisplayName("delegates to priceCatalogService with correct variantId and price")
        void delegatesToCatalogService() {
            BigDecimal newPrice = new BigDecimal("7.50");
            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(100L).unit("pcs").currentPrice(newPrice).build();

            when(componentVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, newPrice)).thenReturn(updatedEntry);

            service.update(1L, UpdateComponentPriceRequest.builder().pricePerUnit(newPrice).build());

            verify(priceCatalogService).updatePrice(100L, newPrice);
        }
    }

    @Nested
    @DisplayName("CSV import")
    class CsvImport {

        @Test
        @DisplayName("returns CSV template with expected header")
        void returnsCsvTemplate() {
            // act
            byte[] result = service.getCsvTemplate();

            // assert
            assertThat(new String(result, StandardCharsets.UTF_8))
                    .startsWith("componentCode;modelCode;pricePerUnit");
        }

        @Test
        @DisplayName("updates existing variant in update-only mode")
        void updatesExistingVariant() {
            // arrange
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "components.csv",
                    "text/csv",
                    "componentCode;modelCode;pricePerUnit\nHINGE;GTV_STANDARD_QUIET;8.50\n"
                            .getBytes(StandardCharsets.UTF_8));

            when(componentRepository.findByCode("HINGE")).thenReturn(Optional.of(component));
            when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", "GTV_STANDARD_QUIET"))
                    .thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(100L, new BigDecimal("8.50"))).thenReturn(priceEntry);

            // act
            CsvImportResultResponse result = service.importCsv(file);

            // assert
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 1);
            assertThat(result.getErrors()).isEmpty();
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("8.50"));
        }

        @Test
        @DisplayName("returns error when variant is missing in update-only mode")
        void returnsErrorWhenVariantMissing() {
            // arrange
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "components.csv",
                    "text/csv",
                    "componentCode;modelCode;pricePerUnit\nHINGE;GTV_NEW;8.50\n"
                            .getBytes(StandardCharsets.UTF_8));

            when(componentRepository.findByCode("HINGE")).thenReturn(Optional.of(component));
            when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", "GTV_NEW"))
                    .thenReturn(Optional.empty());

            // act
            CsvImportResultResponse result = service.importCsv(file);

            // assert
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 0);
            assertThat(result.getErrors())
                    .singleElement()
                    .extracting(
                            CsvImportResultResponse.CsvLineError::getLineNumber,
                            CsvImportResultResponse.CsvLineError::getMessage)
                    .containsExactly(2, "Component variant not found for update: HINGE / GTV_NEW");
        }

        @Test
        @DisplayName("creates missing variant in admin upsert mode")
        void createsMissingVariantInAdminMode() {
            // arrange
            MockMultipartFile file = new MockMultipartFile(
                    "file",
                    "components.csv",
                    "text/csv",
                    "componentCode;modelCode;pricePerUnit\nHINGE;GTV_NEW;8.50\n"
                            .getBytes(StandardCharsets.UTF_8));
            PriceEntryEntity savedPriceEntry = PriceEntryEntity.builder()
                    .id(201L)
                    .name("HINGE GTV_NEW")
                    .unit("szt")
                    .currentPrice(new BigDecimal("8.50"))
                    .build();

            when(componentRepository.findByCode("HINGE")).thenReturn(Optional.of(component));
            when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", "GTV_NEW"))
                    .thenReturn(Optional.empty());
            when(priceCatalogService.save(any())).thenReturn(savedPriceEntry);
            when(componentVariantRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            // act
            CsvImportResultResponse result = service.importCsv(file, true);

            // assert
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(1, 0);
            assertThat(result.getErrors()).isEmpty();
            verify(priceCatalogService).save(any(PriceEntryEntity.class));
            verify(componentVariantRepository).save(any(ComponentVariantEntity.class));
        }
    }

    @Nested
    @DisplayName("importCsv() — zakres ceny zgodny z kontraktem UpdateComponentPriceRequest")
    class ImportCsvPriceContractTests {

        private static final String EXISTING_MODEL = "TEST";
        private static final String MISSING_MODEL = "GTV_NEW";
        private static final String MIN_PRICE_MESSAGE =
                "Nieprawidłowe dane wiersza — pricePerUnit: wartość musi wynosić co najmniej 0.01";
        private static final String MAX_PRICE_MESSAGE =
                "Nieprawidłowe dane wiersza — pricePerUnit: wartość może wynosić maksymalnie 99999.99";

        private final PriceEntryEntity createdPriceEntry = PriceEntryEntity.builder()
                .id(201L)
                .name("HINGE GTV_NEW")
                .unit("szt")
                .build();

        private CsvImportResultResponse importRows(boolean adminUpsert, String... rows) {
            String csv = UserComponentPriceService.CSV_HEADER + "\n" + String.join("\n", rows) + "\n";
            MockMultipartFile file = new MockMultipartFile(
                    "file", "components.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
            return adminUpsert ? service.importCsv(file, true) : service.importCsv(file);
        }

        /**
         * HINGE/TEST istnieje, HINGE/GTV_NEW nie istnieje. Stuby są lenient — odrzucony wiersz nie powinien do nich
         * dotrzeć, ale bez walidacji ceny zostałby zapisany.
         */
        private void stubCatalog() {
            lenient().when(componentRepository.findByCode("HINGE")).thenReturn(Optional.of(component));
            lenient().when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", EXISTING_MODEL))
                    .thenReturn(Optional.of(variant));
            lenient().when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", MISSING_MODEL))
                    .thenReturn(Optional.empty());
            lenient().when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            lenient().when(priceCatalogService.save(any())).thenReturn(createdPriceEntry);
            lenient().when(componentVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        }

        private void verifyNothingPersisted() {
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(priceCatalogService, never()).save(any());
            verify(componentVariantRepository, never()).save(any());
        }

        private void assertSingleRejection(CsvImportResultResponse result, String row) {
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 0);
            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(2);
                assertThat(error.getLine()).isEqualTo(row);
                assertThat(error.getMessage())
                        .startsWith("Nieprawidłowe dane wiersza — pricePerUnit: ")
                        .doesNotContain("Exception", "jakarta", "ConstraintViolation", "must ", "SQL");
            });
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @ValueSource(strings = {"0.001", "0,009", "100000", "99999.991", "100000,00"})
        @DisplayName("update-only, istniejący wariant: cena spoza zakresu DTO jest odrzucana przed updatePrice")
        void updateOnlyRejectsOutOfRangePriceForExistingVariant(String price) {
            stubCatalog();
            String row = "HINGE;" + EXISTING_MODEL + ";" + price;

            CsvImportResultResponse result = importRows(false, row);

            assertSingleRejection(result, row);
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @ValueSource(strings = {"0.001", "0,009", "100000", "99999.991", "100000,00"})
        @DisplayName("admin-upsert, istniejący wariant: cena spoza zakresu DTO jest odrzucana przed updatePrice")
        void adminUpsertRejectsOutOfRangePriceForExistingVariant(String price) {
            stubCatalog();
            String row = "HINGE;" + EXISTING_MODEL + ";" + price;

            CsvImportResultResponse result = importRows(true, row);

            assertSingleRejection(result, row);
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @ValueSource(strings = {"0.001", "0,009", "100000", "99999.991", "100000,00"})
        @DisplayName("admin-upsert, brakujący wariant: cena spoza zakresu DTO nie tworzy ceny ani wariantu")
        void adminUpsertRejectsOutOfRangePriceBeforeCreatingVariant(String price) {
            stubCatalog();
            String row = "HINGE;" + MISSING_MODEL + ";" + price;

            CsvImportResultResponse result = importRows(true, row);

            assertSingleRejection(result, row);
            verifyNothingPersisted();
        }

        @Test
        @DisplayName("komunikat po polsku podaje pole i limit z DTO, numer linii odpowiada plikowi")
        void messageNamesFieldAndDtoLimitInPolish() {
            stubCatalog();

            CsvImportResultResponse result = importRows(false,
                    "HINGE;TEST;0.001",
                    "HINGE;TEST;100000");

            assertThat(result.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getMessage)
                    .containsExactly(
                            tuple(2, MIN_PRICE_MESSAGE),
                            tuple(3, MAX_PRICE_MESSAGE));
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] locale walidatora {0}")
        @ValueSource(strings = {"en", "de", "pl"})
        @DisplayName("komunikat zakresu nie zależy od locale walidatora ani JVM")
        void rangeMessageDoesNotDependOnValidatorLocale(String languageTag) {
            stubCatalog();
            try (ValidatorFactory factory = Validation.byProvider(HibernateValidator.class)
                    .configure()
                    .defaultLocale(Locale.forLanguageTag(languageTag))
                    .buildValidatorFactory()) {
                service = new UserComponentPriceService(
                        componentVariantRepository, componentRepository, priceCatalogService, factory.getValidator());

                CsvImportResultResponse result = importRows(true,
                        "HINGE;TEST;0.001",
                        "HINGE;GTV_NEW;100000");

                assertThat(result.getErrors())
                        .extracting(CsvLineError::getMessage)
                        .containsExactly(MIN_PRICE_MESSAGE, MAX_PRICE_MESSAGE);
            }
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @ValueSource(strings = {"0", "0.00", "0,00", "-1", "-0,50"})
        @DisplayName("cena 0 i ujemna: zachowany komunikat „Cena musi być większa od 0” w obu trybach")
        void zeroOrNegativePriceKeepsExistingMessage(String price) {
            stubCatalog();
            String updateRow = "HINGE;" + EXISTING_MODEL + ";" + price;
            String createRow = "HINGE;" + MISSING_MODEL + ";" + price;

            CsvImportResultResponse updateOnly = importRows(false, updateRow);
            CsvImportResultResponse adminUpsert = importRows(true, updateRow, createRow);

            assertThat(updateOnly.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getMessage)
                    .containsExactly(tuple(2, "Cena musi być większa od 0"));
            assertThat(adminUpsert.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getMessage)
                    .containsExactly(
                            tuple(2, "Cena musi być większa od 0"),
                            tuple(3, "Cena musi być większa od 0"));
            assertThat(List.of(updateOnly, adminUpsert))
                    .extracting(CsvImportResultResponse::getAdded, CsvImportResultResponse::getUpdated)
                    .containsOnly(tuple(0, 0));
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @CsvSource(delimiter = '|', value = {
                "0.01|0.01", "0,01|0.01", "0.010|0.010", "8,505|8.505", "99999.99|99999.99", "99999,99|99999.99"})
        @DisplayName("granice 0.01 i 99999.99 (także z przecinkiem, bez limitu skali): update-only aktualizuje cenę")
        void updateOnlyAcceptsBoundaryPrices(String price, BigDecimal expected) {
            stubCatalog();

            CsvImportResultResponse result = importRows(false, "HINGE;" + EXISTING_MODEL + ";" + price);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 1);
            verify(priceCatalogService).updatePrice(100L, expected);
            verify(priceCatalogService, never()).save(any());
            verify(componentVariantRepository, never()).save(any());
        }

        @ParameterizedTest(name = "[{index}] cena {0}")
        @CsvSource(delimiter = '|', value = {
                "0.01|0.01", "0,01|0.01", "0.010|0.010", "8,505|8.505", "99999.99|99999.99", "99999,99|99999.99"})
        @DisplayName("granice 0.01 i 99999.99: admin-upsert tworzy brakujący aktywny wariant z ceną z CSV")
        void adminUpsertCreatesMissingVariantAtBoundaryPrices(String price, BigDecimal expected) {
            stubCatalog();

            CsvImportResultResponse result = importRows(true, "HINGE;" + MISSING_MODEL + ";" + price);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(1, 0);
            ArgumentCaptor<PriceEntryEntity> priceCaptor = ArgumentCaptor.forClass(PriceEntryEntity.class);
            verify(priceCatalogService).save(priceCaptor.capture());
            assertThat(priceCaptor.getValue().getCurrentPrice()).isEqualTo(expected);
            ArgumentCaptor<ComponentVariantEntity> variantCaptor =
                    ArgumentCaptor.forClass(ComponentVariantEntity.class);
            verify(componentVariantRepository).save(variantCaptor.capture());
            assertThat(variantCaptor.getValue()).extracting(
                            ComponentVariantEntity::getComponent,
                            ComponentVariantEntity::getModelCode,
                            ComponentVariantEntity::getPriceEntryId,
                            ComponentVariantEntity::getIsActive)
                    .containsExactly(component, MISSING_MODEL, 201L, true);
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
        }

        @Test
        @DisplayName("import mieszany update-only: zła cena odrzucona, poprawne wiersze przed i po niej zapisane")
        void mixedUpdateOnlyImportKeepsValidRows() {
            stubCatalog();

            CsvImportResultResponse result = importRows(false,
                    "HINGE;TEST;8.50",     // linia 2
                    "",                    // linia 3 — pusta, pomijana
                    "HINGE;TEST;100000",   // linia 4 — poza zakresem
                    "HINGE;TEST;9,99");    // linia 5

            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 2);
            assertThat(result.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getLine, CsvLineError::getMessage)
                    .containsExactly(tuple(4, "HINGE;TEST;100000", MAX_PRICE_MESSAGE));
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("8.50"));
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("9.99"));
            verify(priceCatalogService, times(2)).updatePrice(anyLong(), any());
            verify(priceCatalogService, never()).save(any());
            verify(componentVariantRepository, never()).save(any());
        }

        @Test
        @DisplayName("import mieszany admin-upsert: błędy ceny, liczby, kolumn i komponentu nie blokują reszty")
        void mixedAdminUpsertImportKeepsValidRowsAndExistingErrors() {
            stubCatalog();

            CsvImportResultResponse result = importRows(true,
                    "HINGE;TEST;8.50",                      // linia 2 — aktualizacja
                    "",                                     // linia 3 — pusta, pomijana
                    "HINGE;GTV_NEW;0.001",                  // linia 4 — poza zakresem (gałąź tworzenia)
                    UserComponentPriceService.CSV_HEADER,   // linia 5 — nagłówek, pomijany
                    "HINGE;TEST;abc",                       // linia 6 — błąd liczby
                    "HINGE;TEST",                           // linia 7 — zła liczba kolumn
                    "NIEZNANY;X;5.00",                      // linia 8 — nieznany komponent
                    "HINGE;GTV_NEW;12,40");                 // linia 9 — utworzenie

            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(1, 1);
            assertThat(result.getErrors())
                    .extracting(CsvLineError::getLineNumber)
                    .containsExactly(4, 6, 7, 8);
            assertThat(result.getErrors())
                    .extracting(CsvLineError::getMessage)
                    .satisfiesExactly(
                            message -> assertThat(message).isEqualTo(MIN_PRICE_MESSAGE),
                            message -> assertThat(message).startsWith("Błąd parsowania liczby: "),
                            message -> assertThat(message).isEqualTo("Oczekiwano 3 kolumn, znaleziono: 2"),
                            message -> assertThat(message).isEqualTo("Nieznany componentCode: NIEZNANY"));
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("8.50"));
            ArgumentCaptor<PriceEntryEntity> priceCaptor = ArgumentCaptor.forClass(PriceEntryEntity.class);
            verify(priceCatalogService).save(priceCaptor.capture());
            assertThat(priceCaptor.getValue().getCurrentPrice()).isEqualTo(new BigDecimal("12.40"));
            verify(componentVariantRepository).save(any(ComponentVariantEntity.class));
        }

        @Test
        @DisplayName("tryby: update-only nie tworzy brakującego wariantu z poprawną ceną, admin-upsert go tworzy")
        void updateOnlyDoesNotCreateMissingVariantButAdminUpsertDoes() {
            stubCatalog();
            String row = "HINGE;" + MISSING_MODEL + ";8.50";

            CsvImportResultResponse updateOnly = importRows(false, row);

            assertThat(updateOnly).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 0);
            assertThat(updateOnly.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getMessage)
                    .containsExactly(tuple(2, "Component variant not found for update: HINGE / GTV_NEW"));
            verifyNothingPersisted();

            CsvImportResultResponse adminUpsert = importRows(true, row);

            assertThat(adminUpsert).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(1, 0);
            assertThat(adminUpsert.getErrors()).isEmpty();
            verify(priceCatalogService).save(any(PriceEntryEntity.class));
            verify(componentVariantRepository).save(any(ComponentVariantEntity.class));
        }
    }

    @Nested
    @DisplayName("importCsv() — plik UTF-8 ze znacznikiem BOM")
    class ImportCsvUtf8BomTests {

        /**
         * Rzeczywiste bajty UTF-8 BOM. Po dekodowaniu dają znak U+FEFF, którego String.trim() nie usuwa.
         */
        private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        private static final String BOM_CHAR = "\uFEFF";
        private static final String EXISTING_MODEL = "MODEL";
        private static final String MISSING_MODEL = "NOWY_ŻÓŁTY";
        private static final String EXISTING_ROW = "HINGE;" + EXISTING_MODEL + ";8.50";
        private static final String MISSING_ROW = "HINGE;" + MISSING_MODEL + ";12,40";
        private static final String MISSING_FOR_UPDATE_MESSAGE =
                "Component variant not found for update: HINGE / " + MISSING_MODEL;

        @BeforeEach
        void setUpCatalog() {
            variant.setModelCode(EXISTING_MODEL);
            lenient().when(componentRepository.findByCode("HINGE")).thenReturn(Optional.of(component));
            lenient().when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", EXISTING_MODEL))
                    .thenReturn(Optional.of(variant));
            lenient().when(componentVariantRepository.findByComponentCodeAndModelCode("HINGE", MISSING_MODEL))
                    .thenReturn(Optional.empty());
            lenient().when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            lenient().when(priceCatalogService.save(any())).thenAnswer(inv -> {
                PriceEntryEntity entry = inv.getArgument(0);
                entry.setId(201L);
                return entry;
            });
            lenient().when(componentVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        }

        static Stream<Arguments> bomModesAndLineEndings() {
            return Stream.of(named("z BOM", true), named("bez BOM", false))
                    .flatMap(bom -> Stream.of(named("update-only", false), named("admin-upsert", true))
                            .flatMap(adminUpsert -> Stream.of(named("LF", "\n"), named("CRLF", "\r\n"))
                                    .map(eol -> Arguments.of(bom, adminUpsert, eol))));
        }

        static Stream<Arguments> filesWithoutDataRowsInBothModes() {
            return Stream.of(
                            named("pusty plik", new byte[0]),
                            named("sam BOM", utf8(true, "")),
                            named("BOM + LF", utf8(true, "\n")),
                            named("BOM + CRLF", utf8(true, "\r\n")),
                            named("BOM + nagłówek", utf8(true, UserComponentPriceService.CSV_HEADER)),
                            named("BOM + nagłówek + CRLF", utf8(true, UserComponentPriceService.CSV_HEADER + "\r\n")))
                    .flatMap(file -> Stream.of(named("update-only", false), named("admin-upsert", true))
                            .map(adminUpsert -> Arguments.of(file, adminUpsert)));
        }

        private static String lines(String eol, String... lines) {
            return String.join(eol, lines) + eol;
        }

        /**
         * Treść CSV zakodowana w UTF-8, opcjonalnie poprzedzona bajtami EF BB BF.
         */
        private static byte[] utf8(boolean bom, String content) {
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            if (!bom) {
                return bytes;
            }
            byte[] withBom = Arrays.copyOf(UTF8_BOM, UTF8_BOM.length + bytes.length);
            System.arraycopy(bytes, 0, withBom, UTF8_BOM.length, bytes.length);
            return withBom;
        }

        private CsvImportResultResponse importBytes(byte[] csv, boolean adminUpsert) {
            MockMultipartFile file = new MockMultipartFile("file", "components.csv", "text/csv", csv);
            return adminUpsert ? service.importCsv(file, true) : service.importCsv(file);
        }

        private void verifyNothingSelectedOrPersisted() {
            verify(componentRepository, never()).findByCode(any());
            verify(componentVariantRepository, never()).findByComponentCodeAndModelCode(any(), any());
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(priceCatalogService, never()).save(any());
            verify(componentVariantRepository, never()).save(any());
        }

        /**
         * Istniejący wariant jest aktualizowany w obu trybach. Brakujący — tworzony tylko w admin-upsert, w update-only
         * zgłaszany w swojej fizycznej linii.
         */
        private void assertExistingUpdatedAndMissingHandled(CsvImportResultResponse result, boolean adminUpsert,
                int missingRowLine) {
            if (adminUpsert) {
                assertThat(result.getErrors()).isEmpty();
            } else {
                assertThat(result.getErrors())
                        .extracting(CsvLineError::getLineNumber, CsvLineError::getLine, CsvLineError::getMessage)
                        .containsExactly(tuple(missingRowLine, MISSING_ROW, MISSING_FOR_UPDATE_MESSAGE));
            }
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(adminUpsert ? 1 : 0, 1);

            ArgumentCaptor<String> componentCodes = ArgumentCaptor.forClass(String.class);
            verify(componentRepository, times(2)).findByCode(componentCodes.capture());
            assertThat(componentCodes.getAllValues()).containsExactly("HINGE", "HINGE");
            verify(componentVariantRepository).findByComponentCodeAndModelCode("HINGE", EXISTING_MODEL);
            verify(componentVariantRepository).findByComponentCodeAndModelCode("HINGE", MISSING_MODEL);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("8.50"));
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            if (adminUpsert) {
                ArgumentCaptor<PriceEntryEntity> priceCaptor = ArgumentCaptor.forClass(PriceEntryEntity.class);
                verify(priceCatalogService, times(1)).save(priceCaptor.capture());
                assertThat(priceCaptor.getValue()).extracting(
                                PriceEntryEntity::getName,
                                PriceEntryEntity::getUnit,
                                PriceEntryEntity::getCurrentPrice)
                        .containsExactly("HINGE " + MISSING_MODEL, "szt", new BigDecimal("12.40"));
                ArgumentCaptor<ComponentVariantEntity> variantCaptor =
                        ArgumentCaptor.forClass(ComponentVariantEntity.class);
                verify(componentVariantRepository, times(1)).save(variantCaptor.capture());
                assertThat(variantCaptor.getValue()).extracting(
                                ComponentVariantEntity::getComponent,
                                ComponentVariantEntity::getModelCode,
                                ComponentVariantEntity::getPriceEntryId,
                                ComponentVariantEntity::getIsActive)
                        .containsExactly(component, MISSING_MODEL, 201L, true);
            } else {
                verify(priceCatalogService, never()).save(any());
                verify(componentVariantRepository, never()).save(any());
            }
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @MethodSource("bomModesAndLineEndings")
        @DisplayName("nagłówek: rozpoznany także po BOM, brak fikcyjnego błędu liczby w linii 1")
        void headerIsRecognizedWithAndWithoutBom(boolean bom, boolean adminUpsert, String eol) {
            CsvImportResultResponse result = importBytes(
                    utf8(bom, lines(eol, UserComponentPriceService.CSV_HEADER, EXISTING_ROW, MISSING_ROW)),
                    adminUpsert);

            assertExistingUpdatedAndMissingHandled(result, adminUpsert, 3);
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @MethodSource("bomModesAndLineEndings")
        @DisplayName("bez nagłówka: pierwszy wiersz po BOM zapisany, componentCode bez U+FEFF")
        void firstDataRowIsPersistedWithAndWithoutBom(boolean bom, boolean adminUpsert, String eol) {
            CsvImportResultResponse result = importBytes(
                    utf8(bom, lines(eol, EXISTING_ROW, MISSING_ROW)),
                    adminUpsert);

            assertExistingUpdatedAndMissingHandled(result, adminUpsert, 2);
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}")
        @MethodSource("filesWithoutDataRowsInBothModes")
        @DisplayName("pusty plik, sam BOM lub BOM z samym nagłówkiem: brak błędów i zapisów")
        void fileWithoutDataRowsImportsNothing(byte[] csv, boolean adminUpsert) {
            CsvImportResultResponse result = importBytes(csv, adminUpsert);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 0);
            verifyNothingSelectedOrPersisted();
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}, {2}")
        @MethodSource("bomModesAndLineEndings")
        @DisplayName("import mieszany: błędy z fizycznym numerem linii, walidacja ceny bez zmian, reszta zapisana")
        void mixedImportReportsPhysicalLineNumbers(boolean bom, boolean adminUpsert, String eol) {
            CsvImportResultResponse result = importBytes(utf8(bom, lines(eol,
                    UserComponentPriceService.CSV_HEADER,   // linia 1 — nagłówek (po BOM albo bez)
                    EXISTING_ROW,                           // linia 2 — aktualizacja
                    "",                                     // linia 3 — pusta, pomijana
                    "HINGE;MODEL;100000",                   // linia 4 — poza zakresem DTO
                    "HINGE;MODEL;abc",                      // linia 5 — błąd liczby
                    "HINGE;MODEL",                          // linia 6 — zła liczba kolumn
                    "NIEZNANY;X;5.00",                      // linia 7 — nieznany komponent
                    MISSING_ROW,                            // linia 8 — brakujący wariant
                    "HINGE;MODEL;9,99")),                   // linia 9 — aktualizacja
                    adminUpsert);

            List<Integer> expectedLines = adminUpsert ? List.of(4, 5, 6, 7) : List.of(4, 5, 6, 7, 8);
            assertThat(result.getErrors())
                    .extracting(CsvLineError::getLineNumber)
                    .containsExactlyElementsOf(expectedLines);
            assertThat(result.getErrors().subList(0, 4))
                    .extracting(CsvLineError::getMessage)
                    .satisfiesExactly(
                            message -> assertThat(message).isEqualTo("Nieprawidłowe dane wiersza — pricePerUnit: "
                                    + "wartość może wynosić maksymalnie 99999.99"),
                            message -> assertThat(message).startsWith("Błąd parsowania liczby: "),
                            message -> assertThat(message).isEqualTo("Oczekiwano 3 kolumn, znaleziono: 2"),
                            message -> assertThat(message).isEqualTo("Nieznany componentCode: NIEZNANY"));
            if (!adminUpsert) {
                assertThat(result.getErrors().get(4))
                        .extracting(CsvLineError::getLine, CsvLineError::getMessage)
                        .containsExactly(MISSING_ROW, MISSING_FOR_UPDATE_MESSAGE);
            }
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(adminUpsert ? 1 : 0, 2);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("8.50"));
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("9.99"));
            verify(priceCatalogService, times(2)).updatePrice(anyLong(), any());
            verify(priceCatalogService, times(adminUpsert ? 1 : 0)).save(any());
            verify(componentVariantRepository, times(adminUpsert ? 1 : 0)).save(any());
        }

        @Test
        @DisplayName("U+FEFF poza początkiem pliku nie jest usuwany: taki wiersz odrzucony z numerem linii")
        void byteOrderMarkInsideFileIsNotStripped() {
            String rowWithInnerBom = BOM_CHAR + EXISTING_ROW;

            CsvImportResultResponse result = importBytes(utf8(true, lines("\n",
                    UserComponentPriceService.CSV_HEADER,   // linia 1 — BOM na początku pliku
                    rowWithInnerBom,                        // linia 2 — U+FEFF wewnątrz pliku zostaje
                    "HINGE;MODEL;9,99")),                   // linia 3
                    false);

            assertThat(result.getErrors())
                    .extracting(CsvLineError::getLineNumber, CsvLineError::getLine, CsvLineError::getMessage)
                    .containsExactly(tuple(2, rowWithInnerBom, "Nieznany componentCode: " + BOM_CHAR + "HINGE"));
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(0, 1);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("9.99"));
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
        }

        @Test
        @DisplayName("usuwany jest tylko jeden BOM: drugi U+FEFF na początku pliku zostaje w linii 1")
        void onlyOneLeadingByteOrderMarkIsStripped() {
            String headerAfterSecondBom = BOM_CHAR + UserComponentPriceService.CSV_HEADER;

            CsvImportResultResponse result = importBytes(
                    utf8(true, lines("\n", headerAfterSecondBom, MISSING_ROW)),
                    true);

            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(1);
                assertThat(error.getLine()).isEqualTo(headerAfterSecondBom);
                assertThat(error.getMessage()).startsWith("Błąd parsowania liczby: ");
            });
            assertThat(result).extracting(
                            CsvImportResultResponse::getAdded,
                            CsvImportResultResponse::getUpdated)
                    .containsExactly(1, 0);
            verify(componentVariantRepository, times(1)).save(any());
        }
    }
}
