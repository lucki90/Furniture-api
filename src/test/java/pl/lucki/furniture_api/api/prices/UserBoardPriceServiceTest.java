package pl.lucki.furniture_api.api.prices;

import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.InstanceOfAssertFactories.STRING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Named.named;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mock.web.MockMultipartFile;
import pl.lucki.furniture_api.api.prices.dto.request.CreateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.BoardPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.exception.ForbiddenException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserBoardPriceService")
class UserBoardPriceServiceTest {

    /**
     * Prawdziwy walidator Jakarta (Hibernate Validator) — import CSV musi stosować te same adnotacje DTO co REST.
     */
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private BoardVariantRepository boardVariantRepository;
    @Mock
    private MaterialRepository materialRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private PriceCatalogService priceCatalogService;
    @Mock
    private TranslationService translationService;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private UserBoardPriceService service;

    private AppUserEntity user;
    private MaterialEntity material;
    private PriceEntryEntity priceEntry;
    private BoardVariantEntity variant;

    @BeforeEach
    void setUp() {
        service = new UserBoardPriceService(boardVariantRepository, materialRepository, appUserRepository,
                priceCatalogService, translationService, currentUserProvider, VALIDATOR);
        org.mockito.Mockito.lenient().when(currentUserProvider.getCurrentUserId()).thenReturn(3L);

        user = new AppUserEntity();
        user.setId(3L);

        material = MaterialEntity.builder()
                .id(10L)
                .code("CHIPBOARD")
                .translationKey("Płyta wiórowa")
                .build();

        priceEntry = PriceEntryEntity.builder()
                .id(100L)
                .name("CHIPBOARD 18mm WHITE")
                .unit("m2")
                .currentPrice(new BigDecimal("45.00"))
                .build();

        variant = BoardVariantEntity.builder()
                .id(1L)
                .material(material)
                .thicknessMm(18)
                .colorCode("WHITE")
                .colorName("Biały")
                .colorHex("#F5F5F0")
                .varnished(false)
                .priceEntryId(100L)
                .active(true)
                .createdBy(user)
                .build();
    }

    @Nested
    @DisplayName("listForUser()")
    class ListForUserTests {

        @Test
        @DisplayName("returns responses with price from priceMap")
        void returnsBoardsWithPrice() {
            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(List.of(100L)))
                    .thenReturn(Map.of(100L, PriceEntryDto.builder().id(100L).price(new BigDecimal("45.00")).build()));

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getMaterialCode()).isEqualTo("CHIPBOARD");
            assertThat(result.get(0).getPricePerM2()).isEqualByComparingTo("45.00");
            assertThat(result.get(0).getColorHex()).isEqualTo("#F5F5F0");
            assertThat(result.get(0).isPriceConfigured()).isTrue();
            assertThat(result.get(0).getSource()).isEqualTo("OWN");
        }

        @Test
        @DisplayName("null priceEntry → pricePerM2 is null (no NPE)")
        void missingPriceEntryIsNull() {
            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getPricePerM2()).isNull();
            assertThat(result.get(0).isPriceConfigured()).isFalse();
        }

        @Test
        @DisplayName("variant without createdBy → source=GLOBAL")
        void systemVariantHasGlobalSource() {
            BoardVariantEntity systemVariant = BoardVariantEntity.builder()
                    .id(2L)
                    .material(material)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .priceEntryId(100L)
                    .active(true)
                    .createdBy(null)  // system variant with null createdBy
                    .build();

            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(systemVariant));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getSource()).isEqualTo("GLOBAL");
        }
    }

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("creates PriceEntry and BoardVariant, returns response")
        void createsVariant() {
            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            CreateBoardPriceRequest req = CreateBoardPriceRequest.builder()
                    .materialCode("CHIPBOARD")
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .colorName("Biały")
                    .colorHex("#F5F5F0")
                    .varnished(false)
                    .pricePerM2(new BigDecimal("45.00"))
                    .build();

            BoardPriceResponse result = service.create(req);

            verify(priceCatalogService).save(any(PriceEntryEntity.class));
            verify(boardVariantRepository).save(any(BoardVariantEntity.class));
            assertThat(result.getMaterialCode()).isEqualTo("CHIPBOARD");
            assertThat(result.getPricePerM2()).isEqualByComparingTo("45.00");
            assertThat(result.isPriceConfigured()).isTrue();
        }

        @Test
        @DisplayName("throws when material not found")
        void throwsOnUnknownMaterial() {
            when(materialRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

            CreateBoardPriceRequest req = CreateBoardPriceRequest.builder()
                    .materialCode("UNKNOWN")
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .pricePerM2(new BigDecimal("45.00"))
                    .build();

            BaseNotFoundException exception = assertThrows(BaseNotFoundException.class,
                    () -> service.create(req));

            assertEquals("ex.material.not.found", exception.getCode());
            assertEquals("Material not found: UNKNOWN", exception.getLogMessage());

        }

        @Test
        @DisplayName("PriceEntry name = materialCode + thicknessMm + colorCode")
        void priceEntryNameIsComposed() {
            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.create(CreateBoardPriceRequest.builder()
                    .materialCode("CHIPBOARD")
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .pricePerM2(new BigDecimal("45.00"))
                    .build());

            ArgumentCaptor<PriceEntryEntity> captor = ArgumentCaptor.forClass(PriceEntryEntity.class);
            verify(priceCatalogService).save(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo("CHIPBOARD 18mm WHITE");
            assertThat(captor.getValue().getUnit()).isEqualTo("m2");
        }
    }

    @Nested
    @DisplayName("update()")
    class UpdateTests {

        @Test
        @DisplayName("updates price via PriceCatalogService")
        void updatesPrice() {
            when(boardVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            BoardPriceResponse result = service.update(1L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("55.00"))
                    .build());

            verify(priceCatalogService).updatePrice(100L, new BigDecimal("55.00"));
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("updates colorName and colorHex when provided")
        void updatesColorFields() {
            when(boardVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(anyLong(), any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.update(1L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("55.00"))
                    .colorName("Biały Matt")
                    .colorHex("#FFFFFF")
                    .build());

            assertThat(variant.getColorName()).isEqualTo("Biały Matt");
            assertThat(variant.getColorHex()).isEqualTo("#FFFFFF");
        }

        @Test
        @DisplayName("does not overwrite colorHex when null in request")
        void doesNotClearColorHexWhenNull() {
            when(boardVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(anyLong(), any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.update(1L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("55.00"))
                    .colorHex(null)
                    .build());

            assertThat(variant.getColorHex()).isEqualTo("#F5F5F0");
        }

        @Test
        @DisplayName("throws when variant not found")
        void throwsOnMissingVariant() {
            when(boardVariantRepository.findById(99L)).thenReturn(Optional.empty());

            UpdateBoardPriceRequest request = UpdateBoardPriceRequest.builder()
                    .pricePerM2(BigDecimal.ONE).build();

            BaseNotFoundException exception = assertThrows(BaseNotFoundException.class,
                    () -> service.update(99L, request));

            assertEquals("ex.board.variant.not.found", exception.getCode());
            assertEquals("Board variant not found: 99", exception.getLogMessage());
        }

        @Test
        @DisplayName("throws ForbiddenException when variant belongs to another user")
        void throwsOnOwnershipViolation() {
            AppUserEntity otherUser = new AppUserEntity();
            otherUser.setId(99L);
            BoardVariantEntity foreignVariant = BoardVariantEntity.builder()
                    .id(5L)
                    .material(material)
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .priceEntryId(100L)
                    .active(true)
                    .createdBy(otherUser)
                    .build();

            when(boardVariantRepository.findById(5L)).thenReturn(Optional.of(foreignVariant));

            UpdateBoardPriceRequest request = UpdateBoardPriceRequest.builder()
                    .pricePerM2(BigDecimal.ONE)
                    .build();

            assertThatThrownBy(() -> service.update(5L, request))
                    .isInstanceOf(ForbiddenException.class)
                    .extracting("code")
                    .isEqualTo("ex.auth.board.variant.access.denied");
        }
    }

    @Nested
    @DisplayName("deactivate()")
    class DeactivateTests {

        @Test
        @DisplayName("sets active=false and saves")
        void setsActiveFalseAndSaves() {
            when(boardVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.deactivate(1L);

            assertThat(variant.isActive()).isFalse();
            verify(boardVariantRepository).save(variant);
        }

        @Test
        @DisplayName("throws BaseNotFoundException when variant not found")
        void throwsWhenNotFound() {
            when(boardVariantRepository.findById(99L)).thenReturn(Optional.empty());

            BaseNotFoundException ex = assertThrows(BaseNotFoundException.class,
                    () -> service.deactivate(99L));

            assertEquals("ex.board.variant.not.found", ex.getCode());
        }

        @Test
        @DisplayName("throws ForbiddenException for another user's variant")
        void throwsOnOwnershipViolation() {
            AppUserEntity other = new AppUserEntity();
            other.setId(999L);
            BoardVariantEntity foreignVariant = BoardVariantEntity.builder()
                    .id(5L).material(material).thicknessMm(18).colorCode("WHITE")
                    .priceEntryId(100L).active(true).createdBy(other).build();

            when(boardVariantRepository.findById(5L)).thenReturn(Optional.of(foreignVariant));

            assertThatThrownBy(() -> service.deactivate(5L))
                    .isInstanceOf(ForbiddenException.class)
                    .extracting("code").isEqualTo("ex.auth.board.variant.access.denied");
        }
    }

    @Nested
    @DisplayName("deactivateBulk()")
    class DeactivateBulkTests {

        @Test
        @DisplayName("deactivates own variants and returns count")
        void deactivatesOwnVariants() {
            BoardVariantEntity v2 = BoardVariantEntity.builder()
                    .id(2L).material(material).thicknessMm(18).colorCode("BLACK")
                    .priceEntryId(101L).active(true).createdBy(user).build();

            when(boardVariantRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(variant, v2));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            int count = service.deactivateBulk(List.of(1L, 2L));

            assertThat(count).isEqualTo(2);
            assertThat(variant.isActive()).isFalse();
            assertThat(v2.isActive()).isFalse();
        }

        @Test
        @DisplayName("creates shadow for GLOBAL variant and deactivates OWN variant in same bulk call")
        void createsShadorForGlobalVariants() {
            BoardVariantEntity globalVariant = BoardVariantEntity.builder()
                    .id(2L).material(material).thicknessMm(18).colorCode("BLACK")
                    .priceEntryId(101L).active(true).createdBy(null).build(); // null = GLOBAL

            PriceEntryEntity dummyPrice = PriceEntryEntity.builder()
                    .id(999L).name("shadow").unit("m2").currentPrice(BigDecimal.ZERO).build();

            when(boardVariantRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(variant, globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "BLACK", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(dummyPrice);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            int count = service.deactivateBulk(List.of(1L, 2L));

            assertThat(count).isEqualTo(2); // OWN deactivated + GLOBAL shadowed
            assertThat(variant.isActive()).isFalse();
        }

        @Test
        @DisplayName("returns 0 for empty list without hitting repository")
        void returnsZeroForEmptyList() {
            int count = service.deactivateBulk(List.of());

            assertThat(count).isEqualTo(0);
            verify(boardVariantRepository, never()).findAllById(any());
        }

        @Test
        @DisplayName("returns 0 for null list without hitting repository")
        void returnsZeroForNullList() {
            int count = service.deactivateBulk(null);

            assertThat(count).isEqualTo(0);
            verify(boardVariantRepository, never()).findAllById(any());
        }
    }

    @Nested
    @DisplayName("update() — GLOBAL board clone-on-write")
    class UpdateGlobalBoardTests {

        private BoardVariantEntity globalVariant;

        @BeforeEach
        void setUpGlobal() {
            globalVariant = BoardVariantEntity.builder()
                    .id(99L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały").colorHex("#F5F5F0")
                    .priceEntryId(200L).active(true).createdBy(null).build(); // GLOBAL: null creator
        }

        @Test
        @DisplayName("creates new OWN override when no existing OWN record for the board")
        void createsNewOwnOverrideForGlobalBoard() {
            when(boardVariantRepository.findById(99L)).thenReturn(Optional.of(globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            BoardPriceResponse response = service.update(99L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("99.00")).build());

            verify(priceCatalogService).save(any(PriceEntryEntity.class));
            verify(boardVariantRepository).save(any(BoardVariantEntity.class));
            assertThat(response).isNotNull();
        }

        @Test
        @DisplayName("new OWN override inherits color metadata from global board")
        void newOwnOverrideInheritsColorFromGlobal() {
            when(boardVariantRepository.findById(99L)).thenReturn(Optional.of(globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.update(99L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("99.00")).build());

            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            BoardVariantEntity saved = captor.getValue();
            assertThat(saved.getColorName()).isEqualTo("Biały"); // inherited from global
            assertThat(saved.getColorHex()).isEqualTo("#F5F5F0");
            assertThat(saved.isActive()).isTrue();
            assertThat(saved.getCreatedBy()).isEqualTo(user);
        }

        @Test
        @DisplayName("reactivates and updates existing OWN/shadow when one already exists")
        void updatesExistingOwnShadow() {
            BoardVariantEntity existingShadow = BoardVariantEntity.builder()
                    .id(5L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały").colorHex("#F5F5F0")
                    .priceEntryId(300L).active(false).createdBy(user).build();

            PriceEntryEntity updatedEntry = PriceEntryEntity.builder()
                    .id(300L).name("own").unit("m2").currentPrice(new BigDecimal("77.00")).build();

            when(boardVariantRepository.findById(99L)).thenReturn(Optional.of(globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.of(existingShadow));
            when(priceCatalogService.updatePrice(eq(300L), any())).thenReturn(updatedEntry);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.update(99L, UpdateBoardPriceRequest.builder()
                    .pricePerM2(new BigDecimal("77.00")).build());

            assertThat(existingShadow.isActive()).isTrue(); // reactivated
            verify(priceCatalogService).updatePrice(300L, new BigDecimal("77.00"));
            verify(priceCatalogService, never()).save(any(PriceEntryEntity.class)); // no new entry
        }
    }

    @Nested
    @DisplayName("deactivate() — GLOBAL board shadow")
    class DeactivateGlobalBoardTests {

        private BoardVariantEntity globalVariant;

        @BeforeEach
        void setUpGlobal() {
            globalVariant = BoardVariantEntity.builder()
                    .id(99L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały").colorHex("#F5F5F0")
                    .priceEntryId(200L).active(true).createdBy(null).build(); // GLOBAL
        }

        @Test
        @DisplayName("creates shadow record with active=false when no existing OWN")
        void createsShadowForGlobalBoard() {
            PriceEntryEntity dummyPrice = PriceEntryEntity.builder()
                    .id(999L).name("shadow").unit("m2").currentPrice(BigDecimal.ZERO).build();

            when(boardVariantRepository.findById(99L)).thenReturn(Optional.of(globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(dummyPrice);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.deactivate(99L);

            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            BoardVariantEntity shadow = captor.getValue();
            assertThat(shadow.isActive()).isFalse();
            assertThat(shadow.getCreatedBy()).isEqualTo(user);
            assertThat(shadow.getColorCode()).isEqualTo("WHITE");
        }

        @Test
        @DisplayName("deactivates existing OWN record in-place when shadow already exists")
        void deactivatesExistingOwnInPlace() {
            BoardVariantEntity existingOwn = BoardVariantEntity.builder()
                    .id(5L).material(material).thicknessMm(18).colorCode("WHITE")
                    .priceEntryId(300L).active(true).createdBy(user).build();

            when(boardVariantRepository.findById(99L)).thenReturn(Optional.of(globalVariant));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.of(existingOwn));
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.deactivate(99L);

            assertThat(existingOwn.isActive()).isFalse();
            verify(priceCatalogService, never()).save(any()); // no new price entry created
        }
    }

    @Nested
    @DisplayName("getCsvTemplate()")
    class GetCsvTemplateTests {

        @Test
        @DisplayName("returns bytes containing the CSV header")
        void containsHeader() {
            byte[] template = service.getCsvTemplate();
            String content = new String(template, StandardCharsets.UTF_8);

            assertThat(content).startsWith(UserBoardPriceService.CSV_HEADER);
        }

        @Test
        @DisplayName("contains example rows")
        void containsExampleRows() {
            String content = new String(service.getCsvTemplate(), StandardCharsets.UTF_8);
            assertThat(content).contains("CHIPBOARD;18;WHITE");
        }
    }

    @Nested
    @DisplayName("importCsv()")
    class ImportCsvTests {

        @Test
        @DisplayName("creates new variant for unknown combination")
        void addsNewVariant() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE;Biały;#F5F5F0;false;45.00\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors()).isEmpty();
        }

        @Test
        @DisplayName("updates existing variant when combination matches")
        void updatesExistingVariant() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE;;#FFFFFF;false;55.00\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            verify(priceCatalogService).updatePrice(eq(100L), any());
            verify(priceCatalogService, never()).save(any(PriceEntryEntity.class));
        }

        @Test
        @DisplayName("reports error for unknown materialCode")
        void errorsOnUnknownMaterial() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "UNKNOWN_MAT;18;WHITE;;;false;45.00\n";

            when(materialRepository.findByCode("UNKNOWN_MAT")).thenReturn(Optional.empty());

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isZero();
            assertThat(result.getErrors()).hasSize(1);
            assertThat(result.getErrors().get(0).getMessage()).contains("Nieznany materialCode");
        }

        @Test
        @DisplayName("reports error for wrong column count")
        void errorsOnWrongColumnCount() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE\n";  // only 3 columns

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getErrors()).hasSize(1);
            assertThat(result.getErrors().get(0).getMessage()).contains("Oczekiwano 7 lub 9 kolumn");
        }

        @Test
        @DisplayName("reports error for price <= 0")
        void errorsOnZeroPrice() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE;;;false;0.00\n";

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getErrors()).hasSize(1);
            assertThat(result.getErrors().get(0).getMessage()).contains("Cena musi być większa od 0");
        }

        @Test
        @DisplayName("skips header line and empty lines")
        void skipsHeaderAndEmpty() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "\n"
                    + UserBoardPriceService.CSV_HEADER + "\n";

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isZero();
            assertThat(result.getErrors()).isEmpty();
        }

        @Test
        @DisplayName("processes multiple rows independently")
        void processesMultipleRows() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE;;;false;45.00\n"
                    + "MDF;18;WHITE;;;false;55.00\n";

            MaterialEntity mdf = MaterialEntity.builder()
                    .id(11L).code("MDF").translationKey("Płyta MDF").build();
            PriceEntryEntity priceEntry2 = PriceEntryEntity.builder()
                    .id(101L).name("MDF 18mm WHITE").unit("m2")
                    .currentPrice(new BigDecimal("55.00")).build();
            BoardVariantEntity variant2 = BoardVariantEntity.builder()
                    .id(2L).material(mdf).thicknessMm(18).colorCode("WHITE")
                    .priceEntryId(101L).active(true).createdBy(user).build();

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(materialRepository.findByCode("MDF")).thenReturn(Optional.of(mdf));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams(any(), anyInt(), any(), eq(false), eq(3L)))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry).thenReturn(priceEntry2);
            when(boardVariantRepository.save(any())).thenReturn(variant).thenReturn(variant2);

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isEqualTo(2);
            assertThat(result.getErrors()).isEmpty();
        }
    }

    @Nested
    @DisplayName("importCsv() — 9-column admin format with translations")
    class ImportCsvAdminTests {

        @Test
        @DisplayName("creates variant and upserts PL+EN translations for new entry")
        void adminImport_createsTranslations() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + "CHIPBOARD;18;RAL9016;Biały;#F5F5F0;false;45.00;Biały RAL9016;White RAL9016\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getErrors()).isEmpty();
            verify(translationService).upsert("COLOR.RAL9016", "PL", "Biały RAL9016");
            verify(translationService).upsert("COLOR.RAL9016", "EN", "White RAL9016");
        }

        @Test
        @DisplayName("sets translationKey on BoardVariantEntity when translations provided")
        void adminImport_setsTranslationKey() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + "CHIPBOARD;18;RAL9016;Biały;#F5F5F0;false;45.00;Biały RAL9016;White RAL9016\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.importCsv(new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            assertThat(captor.getValue().getTranslationKey()).isEqualTo("COLOR.RAL9016");
        }

        @Test
        @DisplayName("updates existing variant and upserts translations")
        void adminImport_updatesExistingWithTranslations() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + "CHIPBOARD;18;WHITE;Biały Matt;#FFFFFF;false;55.00;Biały matowy;Matt white\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.of(variant));
            when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getUpdated()).isEqualTo(1);
            verify(translationService).upsert("COLOR.WHITE", "PL", "Biały matowy");
            verify(translationService).upsert("COLOR.WHITE", "EN", "Matt white");
            assertThat(variant.getTranslationKey()).isEqualTo("COLOR.WHITE");
            assertThat(variant.getColorName()).isEqualTo("Biały Matt");
        }

        @Test
        @DisplayName("only PL translation provided — upserts PL, skips EN")
        void adminImport_onlyPL() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + "CHIPBOARD;18;RAL9016;Biały;;false;45.00;Biały RAL;\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.importCsv(new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            verify(translationService).upsert("COLOR.RAL9016", "PL", "Biały RAL");
            verify(translationService, never()).upsert(eq("COLOR.RAL9016"), eq("EN"), any());
        }

        @Test
        @DisplayName("empty translation columns → no translationKey set, no upsert")
        void adminImport_emptyTranslations() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + "CHIPBOARD;18;RAL9016;Biały;#F5F5F0;false;45.00;;\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            service.importCsv(new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            verify(translationService, never()).upsert(any(), any(), any());
            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            assertThat(captor.getValue().getTranslationKey()).isNull();
        }

        @Test
        @DisplayName("7-column import does NOT create translations (user format)")
        void userImport_noTranslations() {
            String csv = UserBoardPriceService.CSV_HEADER + "\n"
                    + "CHIPBOARD;18;WHITE;Biały;#F5F5F0;false;45.00\n";

            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            when(priceCatalogService.save(any())).thenReturn(priceEntry);
            when(boardVariantRepository.save(any())).thenReturn(variant);

            service.importCsv(new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            verify(translationService, never()).upsert(any(), any(), any());
        }

        @Test
        @DisplayName("skips 9-column header line")
        void adminImport_skipsHeader() {
            String csv = UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n"
                    + UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\n";

            CsvImportResultResponse result = service.importCsv(
                    new MockMultipartFile("file", csv.getBytes(java.nio.charset.StandardCharsets.UTF_8)));

            assertThat(result.getAdded()).isZero();
            assertThat(result.getErrors()).isEmpty();
        }
    }

    @Nested
    @DisplayName("importCsv() — walidacja wiersza zgodna z kontraktem Create/UpdateBoardPriceRequest")
    class ImportCsvContractValidationTests {

        private static final String TRANSLATIONS_SUFFIX = ";Nazwa PL;Name EN";

        /**
         * Wiersze naruszające ograniczenia DTO zwykłego API. Pierwsze pięć to potwierdzony RED z audytu.
         */
        static Stream<Arguments> rowsViolatingDtoContract() {
            return Stream.of(
                    Arguments.of("CHIPBOARD;0;WHITE;Biały;#FFFFFF;false;45.00", "thicknessMm"),
                    Arguments.of("CHIPBOARD;51;WHITE;Biały;#FFFFFF;false;45.00", "thicknessMm"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0.001", "pricePerM2"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;100000.00", "pricePerM2"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;nie-kolor;false;45.00", "colorHex"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0,009", "pricePerM2"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;99999.991", "pricePerM2"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFF;false;45.00", "colorHex"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;FFFFFF;false;45.00", "colorHex"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#FFFFFFF;false;45.00", "colorHex"),
                    Arguments.of("CHIPBOARD;18;WHITE;Biały;#GGGGGG;false;45.00", "colorHex"),
                    Arguments.of("M".repeat(51) + ";18;WHITE;Biały;#FFFFFF;false;45.00", "materialCode"),
                    Arguments.of("CHIPBOARD;18;" + "C".repeat(101) + ";Biały;#FFFFFF;false;45.00", "colorCode"),
                    Arguments.of("CHIPBOARD;18;WHITE;" + "N".repeat(201) + ";#FFFFFF;false;45.00", "colorName"));
        }

        static Stream<String> boundaryRowsAccepted() {
            return Stream.of(
                    "CHIPBOARD;1;WHITE;Biały;#FFFFFF;false;45.00",
                    "CHIPBOARD;50;WHITE;Biały;#FFFFFF;false;45.00",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0.01",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0,01",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;99999.99",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;99999,99",
                    "M".repeat(50) + ";18;" + "C".repeat(100) + ";" + "N".repeat(200) + ";#FFFFFF;false;45.00");
        }

        private CsvImportResultResponse importRows(String header, String... rows) {
            String csv = header + "\n" + String.join("\n", rows) + "\n";
            return service.importCsv(new MockMultipartFile("file", csv.getBytes(StandardCharsets.UTF_8)));
        }

        /**
         * Ścieżka tworzenia nowego wariantu. Stuby są lenient — odrzucony wiersz nie powinien do nich dotrzeć, ale bez
         * walidacji zostałby zapisany.
         */
        private void stubCreatePath() {
            lenient().when(materialRepository.findByCode(any())).thenReturn(Optional.of(material));
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams(
                    any(), anyInt(), any(), anyBoolean(), eq(3L))).thenReturn(Optional.empty());
            lenient().when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            lenient().when(priceCatalogService.save(any())).thenReturn(priceEntry);
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        }

        /**
         * Ścieżka aktualizacji istniejącego wariantu użytkownika.
         */
        private void stubUpdatePath() {
            lenient().when(materialRepository.findByCode(any())).thenReturn(Optional.of(material));
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams(
                    any(), anyInt(), any(), anyBoolean(), eq(3L))).thenReturn(Optional.of(variant));
            lenient().when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        }

        private void verifyNothingPersisted() {
            verify(priceCatalogService, never()).save(any());
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(boardVariantRepository, never()).save(any());
            verify(translationService, never()).upsert(any(), any(), any());
        }

        private void assertSingleRejection(CsvImportResultResponse result, String row, String field) {
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors()).hasSize(1);
            CsvImportResultResponse.CsvLineError error = result.getErrors().get(0);
            assertThat(error.getLineNumber()).isEqualTo(2);
            assertThat(error.getLine()).isEqualTo(row);
            assertThat(error.getMessage())
                    .startsWith("Nieprawidłowe dane wiersza")
                    .contains(field)
                    .doesNotContain("Exception", "jakarta", "ConstraintViolation", "must ", "SQL");
        }

        private BoardVariantEntity capturedSavedVariant() {
            ArgumentCaptor<BoardVariantEntity> captor = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(captor.capture());
            return captor.getValue();
        }

        @ParameterizedTest(name = "[{index}] {1} — {0}")
        @MethodSource("rowsViolatingDtoContract")
        @DisplayName("tworzenie (7 kolumn): wiersz naruszający kontrakt DTO jest odrzucany przed zapisem")
        void rejectsInvalidRowBeforeCreate(String row, String field) {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, row);

            assertSingleRejection(result, row, field);
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] {1} — {0}")
        @MethodSource("rowsViolatingDtoContract")
        @DisplayName("aktualizacja (7 kolumn): wiersz naruszający kontrakt DTO nie zmienia istniejącego wariantu")
        void rejectsInvalidRowBeforeUpdate(String row, String field) {
            stubUpdatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, row);

            assertSingleRejection(result, row, field);
            verifyNothingPersisted();
            assertThat(variant.getColorName()).isEqualTo("Biały");
            assertThat(variant.getColorHex()).isEqualTo("#F5F5F0");
        }

        @ParameterizedTest(name = "[{index}] {1} — {0}")
        @MethodSource("rowsViolatingDtoContract")
        @DisplayName("tworzenie (9 kolumn): odrzucony wiersz nie tworzy tłumaczeń ani wariantu")
        void rejectsInvalidAdminRowBeforeCreateAndTranslations(String row, String field) {
            stubCreatePath();
            String adminRow = row + TRANSLATIONS_SUFFIX;

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS, adminRow);

            assertSingleRejection(result, adminRow, field);
            verifyNothingPersisted();
        }

        @ParameterizedTest(name = "[{index}] {1} — {0}")
        @MethodSource("rowsViolatingDtoContract")
        @DisplayName("aktualizacja (9 kolumn): odrzucony wiersz nie tworzy tłumaczeń ani nie zmienia wariantu")
        void rejectsInvalidAdminRowBeforeUpdateAndTranslations(String row, String field) {
            stubUpdatePath();
            String adminRow = row + TRANSLATIONS_SUFFIX;

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS, adminRow);

            assertSingleRejection(result, adminRow, field);
            verifyNothingPersisted();
            assertThat(variant.getTranslationKey()).isNull();
        }

        @Test
        @DisplayName("komunikat po polsku podaje pole i limit z DTO")
        void messageNamesFieldAndDtoLimitInPolish() {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;51;WHITE;Biały;#FFFFFF;false;45.00",
                    "CHIPBOARD;0;WHITE;Biały;#FFFFFF;false;45.00",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0.001",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;100000.00",
                    "CHIPBOARD;18;WHITE;Biały;nie-kolor;false;45.00",
                    "M".repeat(51) + ";18;WHITE;;;false;45.00");

            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber)
                    .containsExactly(2, 3, 4, 5, 6, 7);
            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getMessage)
                    .containsExactly(
                            "Nieprawidłowe dane wiersza — thicknessMm: wartość może wynosić maksymalnie 50",
                            "Nieprawidłowe dane wiersza — thicknessMm: wartość musi wynosić co najmniej 1",
                            "Nieprawidłowe dane wiersza — pricePerM2: wartość musi wynosić co najmniej 0.01",
                            "Nieprawidłowe dane wiersza — pricePerM2: wartość może wynosić maksymalnie 99999.99",
                            "Nieprawidłowe dane wiersza — colorHex: Kolor hex musi być w formacie #RRGGBB",
                            "Nieprawidłowe dane wiersza — materialCode: długość może wynosić maksymalnie 50 znaków");
            verifyNothingPersisted();
        }

        @Test
        @DisplayName("kilka naruszeń w jednym wierszu → jeden błąd wymieniający wszystkie pola")
        void multipleViolationsInOneRowGiveSingleError() {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;0;WHITE;Biały;zly;false;100000");

            assertThat(result.getAdded()).isZero();
            assertThat(result.getErrors()).singleElement()
                    .extracting(CsvImportResultResponse.CsvLineError::getMessage, as(STRING))
                    .contains("thicknessMm", "colorHex", "pricePerM2");
            verifyNothingPersisted();
        }

        @Test
        @DisplayName("import mieszany: odrzuca tylko błędny wiersz, kolejne poprawne są zapisywane")
        void mixedImportRejectsOnlyInvalidRow() {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;45.00",
                    "",
                    "CHIPBOARD;0;BLACK;Czarny;#000000;false;45.00",
                    "CHIPBOARD;18;GREY;Szary;#808080;false;45,50");

            assertThat(result.getAdded()).isEqualTo(2);
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(4);
                assertThat(error.getMessage()).contains("thicknessMm");
            });
            ArgumentCaptor<BoardVariantEntity> variants = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository, times(2)).save(variants.capture());
            assertThat(variants.getAllValues())
                    .extracting(BoardVariantEntity::getColorCode)
                    .containsExactly("WHITE", "GREY");
            ArgumentCaptor<PriceEntryEntity> prices = ArgumentCaptor.forClass(PriceEntryEntity.class);
            verify(priceCatalogService, times(2)).save(prices.capture());
            assertThat(prices.getAllValues())
                    .extracting(PriceEntryEntity::getCurrentPrice)
                    .usingElementComparator(BigDecimal::compareTo)
                    .containsExactly(new BigDecimal("45.00"), new BigDecimal("45.50"));
        }

        @Test
        @DisplayName("import mieszany 9-kolumnowy: tłumaczenia tylko dla poprawnego wiersza")
        void mixedAdminImportUpsertsTranslationsOnlyForValidRow() {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS,
                    "CHIPBOARD;18;RAL9005;Czarny;nie-kolor;false;45.00;Czarny RAL9005;Black RAL9005",
                    "CHIPBOARD;18;RAL9016;Biały;#F5F5F0;false;45.00;Biały RAL9016;White RAL9016");

            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getErrors()).singleElement()
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber)
                    .isEqualTo(2);
            verify(translationService).upsert("COLOR.RAL9016", "PL", "Biały RAL9016");
            verify(translationService).upsert("COLOR.RAL9016", "EN", "White RAL9016");
            verify(translationService, never()).upsert(eq("COLOR.RAL9005"), any(), any());
            assertThat(capturedSavedVariant().getColorCode()).isEqualTo("RAL9016");
        }

        @Test
        @DisplayName("import mieszany przy aktualizacji: updated liczy tylko faktyczne zapisy")
        void mixedUpdateCountsOnlyPersistedRows() {
            stubUpdatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;Biały;#ABCDEF;false;100000.00",
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;55,00");

            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getErrors()).singleElement()
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber)
                    .isEqualTo(2);
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("55.00"));
            verify(boardVariantRepository, times(1)).save(variant);
            assertThat(variant.getColorHex()).isEqualTo("#FFFFFF");
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("boundaryRowsAccepted")
        @DisplayName("tworzenie: wartości graniczne DTO są akceptowane")
        void acceptsBoundaryValuesOnCreate(String row) {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, row);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isZero();
            verify(priceCatalogService).save(any());
            verify(boardVariantRepository).save(any());
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("boundaryRowsAccepted")
        @DisplayName("aktualizacja: wartości graniczne DTO są akceptowane")
        void acceptsBoundaryValuesOnUpdate(String row) {
            stubUpdatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, row);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            verify(priceCatalogService).updatePrice(eq(100L), any());
            verify(boardVariantRepository).save(variant);
        }

        @Test
        @DisplayName("tworzenie: puste colorName i colorHex są dozwolone i zapisywane jako null")
        void emptyOptionalMetadataMappedToNullOnCreate() {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;;  ;false;45.00");

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            BoardVariantEntity saved = capturedSavedVariant();
            assertThat(saved.getColorName()).isNull();
            assertThat(saved.getColorHex()).isNull();
        }

        @Test
        @DisplayName("aktualizacja: puste colorName i colorHex nie nadpisują istniejących wartości")
        void emptyOptionalMetadataKeepsExistingOnUpdate() {
            stubUpdatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;;;false;55.00");

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(variant.getColorName()).isEqualTo("Biały");
            assertThat(variant.getColorHex()).isEqualTo("#F5F5F0");
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @ValueSource(strings = {"#a1b2c3", "#A1B2C3", "#aBcDeF"})
        @DisplayName("prawidłowy colorHex z małymi/wielkimi literami jest akceptowany bez zmian")
        void acceptsHexInAnyLetterCase(String hex) {
            stubCreatePath();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;Biały;" + hex + ";false;45.00");

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(capturedSavedVariant().getColorHex()).isEqualTo(hex);
        }

        @Test
        @DisplayName("zachowuje dotychczasowe komunikaty: cena <= 0, wymagane kody, zła liczba, liczba kolumn")
        void keepsExistingMessages() {
            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;;;false;-5,00",
                    "CHIPBOARD;18;WHITE;;;false;0",
                    ";18;WHITE;;;false;45.00",
                    "CHIPBOARD;18;;;;false;45.00",
                    "CHIPBOARD;abc;WHITE;;;false;45.00",
                    "CHIPBOARD;18;WHITE");

            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getMessage)
                    .satisfiesExactly(
                            m -> assertThat(m).isEqualTo("Cena musi być większa od 0"),
                            m -> assertThat(m).isEqualTo("Cena musi być większa od 0"),
                            m -> assertThat(m).isEqualTo("materialCode i colorCode są wymagane"),
                            m -> assertThat(m).isEqualTo("materialCode i colorCode są wymagane"),
                            m -> assertThat(m).startsWith("Błąd parsowania liczby"),
                            m -> assertThat(m).startsWith("Oczekiwano 7 lub 9 kolumn"));
            verifyNothingPersisted();
        }
    }

    @Nested
    @DisplayName("importCsv() — ponowny import nieaktywnego OWN/shadow")
    class ImportCsvInactiveVariantTests {

        private static final String ROW = "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;50";

        /**
         * Stan „bazy”: lookupy odwzorowują predicate zapytań repozytorium, a zapis nowego wariantu — uq_board_variant.
         */
        private final List<BoardVariantEntity> storedVariants = new ArrayList<>();
        private final Map<Long, BigDecimal> storedPrices = new HashMap<>();
        private final AtomicLong nextVariantId = new AtomicLong(500);
        private final AtomicLong nextPriceId = new AtomicLong(600);

        private AppUserEntity systemUser;
        private BoardVariantEntity inactiveOwn;

        @BeforeEach
        void setUpInactiveOwn() {
            systemUser = new AppUserEntity();
            systemUser.setId(UserBoardPriceService.SYSTEM_USER_ID);

            inactiveOwn = BoardVariantEntity.builder()
                    .id(99L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Stary biały").colorHex("#F5F5F0")
                    .varnished(false).priceEntryId(100L).active(false).createdBy(user).build();
        }

        private CsvImportResultResponse importRows(String header, String... rows) {
            String csv = header + "\n" + String.join("\n", rows) + "\n";
            return service.importCsv(new MockMultipartFile("file", csv.getBytes(StandardCharsets.UTF_8)));
        }

        private void installFakeRepositories(BoardVariantEntity... variants) {
            for (BoardVariantEntity v : variants) {
                storedVariants.add(v);
            }
            storedPrices.put(100L, new BigDecimal("45.00"));
            storedPrices.put(200L, new BigDecimal("40.00"));
            storedPrices.put(300L, BigDecimal.ZERO);
            storedPrices.put(400L, new BigDecimal("60.00"));

            lenient().when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            lenient().when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            lenient().when(boardVariantRepository.findByMaterialCodeAndParams(
                            any(), anyInt(), any(), anyBoolean(), anyLong()))
                    .thenAnswer(inv -> findStored(inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                            inv.getArgument(3), inv.getArgument(4), true));
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams(
                            any(), anyInt(), any(), anyBoolean(), anyLong()))
                    .thenAnswer(inv -> findStored(inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                            inv.getArgument(3), inv.getArgument(4), false));
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> storeVariant(inv.getArgument(0)));
            lenient().when(priceCatalogService.save(any())).thenAnswer(inv -> storePrice(inv.getArgument(0)));
            lenient().when(priceCatalogService.updatePrice(anyLong(), any()))
                    .thenAnswer(inv -> updateStoredPrice(inv.getArgument(0), inv.getArgument(1)));
        }

        private Optional<BoardVariantEntity> findStored(String materialCode, Integer thicknessMm, String colorCode,
                Boolean varnished, Long createdById, boolean activeOnly) {
            return storedVariants.stream()
                    .filter(v -> v.getMaterial().getCode().equals(materialCode)
                            && v.getThicknessMm().equals(thicknessMm)
                            && v.getColorCode().equals(colorCode)
                            && v.isVarnished() == varnished
                            && v.getCreatedBy() != null && createdById.equals(v.getCreatedBy().getId())
                            && (!activeOnly || v.isActive()))
                    .findFirst();
        }

        private BoardVariantEntity storeVariant(BoardVariantEntity entity) {
            if (entity.getId() == null) {
                if (storedVariants.stream().anyMatch(v -> sameUniqueKey(v, entity))) {
                    throw new DataIntegrityViolationException("uq_board_variant");
                }
                entity.setId(nextVariantId.getAndIncrement());
                storedVariants.add(entity);
            }
            return entity;
        }

        private boolean sameUniqueKey(BoardVariantEntity a, BoardVariantEntity b) {
            return a.getMaterial().getId().equals(b.getMaterial().getId())
                    && a.getThicknessMm().equals(b.getThicknessMm())
                    && a.getColorCode().equals(b.getColorCode())
                    && a.isVarnished() == b.isVarnished()
                    && a.getCreatedBy().getId().equals(b.getCreatedBy().getId());
        }

        private PriceEntryEntity storePrice(PriceEntryEntity entry) {
            entry.setId(nextPriceId.getAndIncrement());
            storedPrices.put(entry.getId(), entry.getCurrentPrice());
            return entry;
        }

        private PriceEntryEntity updateStoredPrice(Long id, BigDecimal price) {
            if (!storedPrices.containsKey(id)) {
                throw new IllegalStateException("Price entry not found: " + id);
            }
            storedPrices.put(id, price);
            return PriceEntryEntity.builder().id(id).name("updated").unit("m2").currentPrice(price).build();
        }

        private BoardVariantEntity globalVariant() {
            return BoardVariantEntity.builder()
                    .id(7L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały systemowy").colorHex("#EEEEEE")
                    .varnished(false).priceEntryId(200L).active(true).createdBy(systemUser).build();
        }

        @Test
        @DisplayName("nieaktywny OWN: aktualizuje jego cenę i reaktywuje go z tym samym ID zamiast tworzyć nowy")
        void reimportReactivatesInactiveOwn() {
            when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            // Rzeczywiste query: aktywny lookup pomija active=false, lookup OWN zwraca rekord niezależnie od flagi.
            lenient().when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.empty());
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
                    .thenReturn(Optional.of(inactiveOwn));
            // Stuby ścieżki tworzenia: poprawny import nie powinien ich użyć, ale bez nich błąd skończyłby się NPE.
            lenient().when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            lenient().when(priceCatalogService.save(any())).thenAnswer(inv -> {
                PriceEntryEntity entry = inv.getArgument(0);
                entry.setId(101L);
                return entry;
            });
            lenient().when(priceCatalogService.updatePrice(eq(100L), any())).thenReturn(priceEntry);
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getAdded()).isZero();
            ArgumentCaptor<BoardVariantEntity> saved = ArgumentCaptor.forClass(BoardVariantEntity.class);
            verify(boardVariantRepository).save(saved.capture());
            assertThat(saved.getValue()).isSameAs(inactiveOwn);
            assertThat(inactiveOwn.getId()).isEqualTo(99L);
            assertThat(inactiveOwn.getPriceEntryId()).isEqualTo(100L);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(inactiveOwn.getColorName()).isEqualTo("Biały");
            assertThat(inactiveOwn.getColorHex()).isEqualTo("#FFFFFF");
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("50"));
            verify(priceCatalogService, never()).save(any());
        }

        @Test
        @DisplayName("nieaktywny shadow GLOBAL: reaktywuje shadow, GLOBAL i jego cena pozostają bez zmian")
        void reimportReactivatesGlobalShadowWithoutTouchingGlobal() {
            BoardVariantEntity global = globalVariant();
            BoardVariantEntity shadow = BoardVariantEntity.builder()
                    .id(98L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały systemowy").colorHex("#EEEEEE")
                    .varnished(false).priceEntryId(300L).active(false).createdBy(user).build();
            installFakeRepositories(global, shadow);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getAdded()).isZero();
            assertThat(storedVariants).containsExactly(global, shadow);
            assertThat(shadow.getId()).isEqualTo(98L);
            assertThat(shadow.getPriceEntryId()).isEqualTo(300L);
            assertThat(shadow.isActive()).isTrue();
            assertThat(storedPrices.get(300L)).isEqualByComparingTo("50");
            assertThat(global.isActive()).isTrue();
            assertThat(global.getPriceEntryId()).isEqualTo(200L);
            assertThat(global.getColorName()).isEqualTo("Biały systemowy");
            assertThat(global.getColorHex()).isEqualTo("#EEEEEE");
            assertThat(storedPrices.get(200L)).isEqualByComparingTo("40.00");
            verify(priceCatalogService, never()).save(any());
            verify(priceCatalogService, never()).updatePrice(eq(200L), any());
            verify(boardVariantRepository, never()).save(global);
        }

        @Test
        @DisplayName("aktywny OWN: nadal aktualizowany w miejscu, rekord innego użytkownika nietknięty")
        void activeOwnStillUpdatedInPlace() {
            inactiveOwn.setActive(true);
            AppUserEntity otherUser = new AppUserEntity();
            otherUser.setId(4L);
            BoardVariantEntity otherUsersVariant = BoardVariantEntity.builder()
                    .id(97L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Cudzy biały").varnished(false).priceEntryId(400L).active(false)
                    .createdBy(otherUser).build();
            installFakeRepositories(otherUsersVariant, inactiveOwn);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getAdded()).isZero();
            assertThat(storedVariants).containsExactly(otherUsersVariant, inactiveOwn);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("50");
            assertThat(otherUsersVariant.isActive()).isFalse();
            assertThat(otherUsersVariant.getColorName()).isEqualTo("Cudzy biały");
            assertThat(storedPrices.get(400L)).isEqualByComparingTo("60.00");
            verify(priceCatalogService, never()).save(any());
        }

        @Test
        @DisplayName("brak OWN: tworzy nowy OWN bieżącego użytkownika, GLOBAL i rekord innego użytkownika nietknięte")
        void missingOwnIsCreatedForCurrentUserOnly() {
            BoardVariantEntity global = globalVariant();
            AppUserEntity otherUser = new AppUserEntity();
            otherUser.setId(4L);
            BoardVariantEntity otherUsersVariant = BoardVariantEntity.builder()
                    .id(97L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Cudzy biały").varnished(false).priceEntryId(400L).active(false)
                    .createdBy(otherUser).build();
            installFakeRepositories(global, otherUsersVariant);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isZero();
            assertThat(storedVariants).hasSize(3);
            BoardVariantEntity created = storedVariants.get(2);
            assertThat(created.getId()).isEqualTo(500L);
            assertThat(created.getCreatedBy()).isSameAs(user);
            assertThat(created.isActive()).isTrue();
            assertThat(created.getPriceEntryId()).isEqualTo(600L);
            assertThat(storedPrices.get(600L)).isEqualByComparingTo("50");
            assertThat(global.isActive()).isTrue();
            assertThat(global.getPriceEntryId()).isEqualTo(200L);
            assertThat(storedPrices.get(200L)).isEqualByComparingTo("40.00");
            assertThat(otherUsersVariant.isActive()).isFalse();
            assertThat(storedPrices.get(400L)).isEqualByComparingTo("60.00");
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
        }

        @Test
        @DisplayName("dwa takie same wiersze dla nieaktywnego OWN: jeden rekord, bez duplikatów")
        void duplicateRowsReuseReactivatedOwn() {
            installFakeRepositories(inactiveOwn);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(2);
            assertThat(storedVariants).containsExactly(inactiveOwn);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(storedPrices).containsOnlyKeys(100L, 200L, 300L, 400L);
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("50");
            verify(priceCatalogService, times(2)).updatePrice(100L, new BigDecimal("50"));
            verify(priceCatalogService, never()).save(any());
        }

        @Test
        @DisplayName("dwa takie same wiersze bez OWN: pierwszy tworzy, drugi aktualizuje ten sam rekord")
        void duplicateRowsWithoutOwnCreateOnce() {
            installFakeRepositories();

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER, ROW, ROW);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(storedVariants).singleElement().satisfies(v -> {
                assertThat(v.getId()).isEqualTo(500L);
                assertThat(v.getPriceEntryId()).isEqualTo(600L);
                assertThat(v.isActive()).isTrue();
            });
            verify(priceCatalogService, times(1)).save(any());
            verify(priceCatalogService).updatePrice(600L, new BigDecimal("50"));
        }

        @Test
        @DisplayName("9 kolumn: reaktywacja aktualizuje colorName, colorHex i tłumaczenia")
        void adminFormatReactivatesAndUpdatesMetadata() {
            installFakeRepositories(inactiveOwn);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS,
                    "CHIPBOARD;18;WHITE;Biały mat;#FAFAFA;false;50;Biały matowy;Matt white");

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getAdded()).isZero();
            assertThat(storedVariants).containsExactly(inactiveOwn);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(inactiveOwn.getColorName()).isEqualTo("Biały mat");
            assertThat(inactiveOwn.getColorHex()).isEqualTo("#FAFAFA");
            assertThat(inactiveOwn.getTranslationKey()).isEqualTo("COLOR.WHITE");
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("50");
            verify(translationService).upsert("COLOR.WHITE", "PL", "Biały matowy");
            verify(translationService).upsert("COLOR.WHITE", "EN", "Matt white");
        }

        static Stream<Arguments> rowsWithEmptyOptionalValues() {
            return Stream.of(
                    Arguments.of(UserBoardPriceService.CSV_HEADER, "CHIPBOARD;18;WHITE;;;false;50"),
                    Arguments.of(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS,
                            "CHIPBOARD;18;WHITE;;;false;50;;"));
        }

        @ParameterizedTest(name = "[{index}] {1}")
        @MethodSource("rowsWithEmptyOptionalValues")
        @DisplayName("7 i 9 kolumn: puste opcjonalne wartości nie kasują metadanych reaktywowanego wariantu")
        void emptyOptionalValuesKeepMetadataOnReactivation(String header, String row) {
            inactiveOwn.setTranslationKey("COLOR.WHITE");
            installFakeRepositories(inactiveOwn);

            CsvImportResultResponse result = importRows(header, row);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(storedVariants).containsExactly(inactiveOwn);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(inactiveOwn.getColorName()).isEqualTo("Stary biały");
            assertThat(inactiveOwn.getColorHex()).isEqualTo("#F5F5F0");
            assertThat(inactiveOwn.getTranslationKey()).isEqualTo("COLOR.WHITE");
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("50");
            verify(translationService, never()).upsert(any(), any(), any());
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @ValueSource(strings = {
                "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;100000.00",
                "CHIPBOARD;18;WHITE;Biały;nie-kolor;false;50",
                "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;0",
                "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;abc"})
        @DisplayName("nieprawidłowy wiersz nie reaktywuje wariantu ani nie zapisuje ceny/tłumaczeń")
        void invalidRowDoesNotReactivate(String row) {
            installFakeRepositories(inactiveOwn);
            String adminRow = row + ";Nazwa PL;Name EN";

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS, adminRow);

            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(2);
                assertThat(error.getLine()).isEqualTo(adminRow);
            });
            assertThat(inactiveOwn.isActive()).isFalse();
            assertThat(inactiveOwn.getColorName()).isEqualTo("Stary biały");
            assertThat(inactiveOwn.getTranslationKey()).isNull();
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("45.00");
            verify(priceCatalogService, never()).save(any());
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(boardVariantRepository, never()).save(any());
            verify(translationService, never()).upsert(any(), any(), any());
        }

        @Test
        @DisplayName("import mieszany: błędny wiersz odrzucony z numerem linii, kolejny poprawny reaktywuje wariant")
        void mixedImportReactivatesOnlyForValidRow() {
            installFakeRepositories(inactiveOwn);

            CsvImportResultResponse result = importRows(UserBoardPriceService.CSV_HEADER,
                    "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;100000.00",
                    "",
                    ROW);

            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(2);
                assertThat(error.getMessage()).startsWith("Nieprawidłowe dane wiersza").contains("pricePerM2");
            });
            assertThat(storedVariants).containsExactly(inactiveOwn);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("50");
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            verify(priceCatalogService, never()).save(any());
        }
    }

    @Nested
    @DisplayName("importCsv() — varnished musi być jawnym true/false")
    class ImportCsvVarnishedFlagTests {

        /**
         * Stan „bazy”: lookup OWN odwzorowuje predicate zapytania (bez filtra active), zapis nadaje ID nowym rekordom.
         */
        private final List<BoardVariantEntity> storedVariants = new ArrayList<>();
        private final Map<Long, BigDecimal> storedPrices = new HashMap<>();
        private final AtomicLong nextVariantId = new AtomicLong(500);
        private final AtomicLong nextPriceId = new AtomicLong(600);

        private BoardVariantEntity ownPlain;
        private BoardVariantEntity ownVarnished;

        @BeforeEach
        void setUpVariants() {
            ownPlain = BoardVariantEntity.builder()
                    .id(1L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały").colorHex("#F5F5F0")
                    .varnished(false).priceEntryId(100L).active(true).createdBy(user).build();
            ownVarnished = BoardVariantEntity.builder()
                    .id(2L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały lakierowany").colorHex("#FAFAFA")
                    .varnished(true).priceEntryId(101L).active(true).createdBy(user).build();
            storedPrices.put(100L, new BigDecimal("45.00"));
            storedPrices.put(101L, new BigDecimal("70.00"));
        }

        /**
         * Wartości, które Boolean.parseBoolean po cichu zamieniał na false. Pierwsze cztery to potwierdzony RED z audytu.
         */
        static Stream<Arguments> invalidVarnishedInBothFormats() {
            return Stream.of("tru", "yes", "1", "", "0", "   ")
                    .flatMap(value -> Stream.of(Arguments.of(value, 7), Arguments.of(value, 9)));
        }

        static Stream<Arguments> validVarnishedInBothFormats() {
            return Stream.of(
                            Arguments.of("true", true), Arguments.of("false", false),
                            Arguments.of("TRUE", true), Arguments.of("FALSE", false),
                            Arguments.of("True", true), Arguments.of("fAlSe", false),
                            Arguments.of("  true  ", true), Arguments.of(" FALSE ", false))
                    .flatMap(args -> Stream.of(
                            Arguments.of(args.get()[0], args.get()[1], 7),
                            Arguments.of(args.get()[0], args.get()[1], 9)));
        }

        private static String row(String colorCode, String varnished, String price, int columns) {
            String row = "CHIPBOARD;18;" + colorCode + ";Biały;#FFFFFF;" + varnished + ";" + price;
            return columns == 9 ? row + ";Biały PL;White EN" : row;
        }

        private CsvImportResultResponse importRows(int columns, String... rows) {
            String header = columns == 9
                    ? UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS
                    : UserBoardPriceService.CSV_HEADER;
            String csv = header + "\n" + String.join("\n", rows) + "\n";
            return service.importCsv(new MockMultipartFile("file", csv.getBytes(StandardCharsets.UTF_8)));
        }

        private void installFakeRepositories(BoardVariantEntity... variants) {
            storedVariants.addAll(List.of(variants));
            lenient().when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            lenient().when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams(
                            any(), anyInt(), any(), anyBoolean(), anyLong()))
                    .thenAnswer(inv -> findStored(inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                            inv.getArgument(3), inv.getArgument(4)));
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> {
                BoardVariantEntity entity = inv.getArgument(0);
                if (entity.getId() == null) {
                    entity.setId(nextVariantId.getAndIncrement());
                    storedVariants.add(entity);
                }
                return entity;
            });
            lenient().when(priceCatalogService.save(any())).thenAnswer(inv -> {
                PriceEntryEntity entry = inv.getArgument(0);
                entry.setId(nextPriceId.getAndIncrement());
                storedPrices.put(entry.getId(), entry.getCurrentPrice());
                return entry;
            });
            lenient().when(priceCatalogService.updatePrice(anyLong(), any())).thenAnswer(inv -> {
                Long id = inv.getArgument(0);
                BigDecimal price = inv.getArgument(1);
                storedPrices.put(id, price);
                return PriceEntryEntity.builder().id(id).name("updated").unit("m2").currentPrice(price).build();
            });
        }

        private Optional<BoardVariantEntity> findStored(String materialCode, Integer thicknessMm, String colorCode,
                Boolean varnished, Long createdById) {
            return storedVariants.stream()
                    .filter(v -> v.getMaterial().getCode().equals(materialCode)
                            && v.getThicknessMm().equals(thicknessMm)
                            && v.getColorCode().equals(colorCode)
                            && v.isVarnished() == varnished
                            && v.getCreatedBy() != null && createdById.equals(v.getCreatedBy().getId()))
                    .findFirst();
        }

        private void assertSingleVarnishedRejection(CsvImportResultResponse result, String row) {
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isZero();
            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(2);
                assertThat(error.getLine()).isEqualTo(row);
                assertThat(error.getMessage())
                        .startsWith("Nieprawidłowe dane wiersza — varnished:")
                        .contains("true lub false");
            });
        }

        /**
         * Odrzucony wiersz nie może wybrać żadnego wariantu ani niczego zapisać.
         */
        private void verifyNothingSelectedOrPersisted() {
            verify(boardVariantRepository, never()).findOwnByMaterialCodeAndParams(
                    any(), anyInt(), any(), anyBoolean(), anyLong());
            verify(boardVariantRepository, never()).save(any());
            verify(priceCatalogService, never()).save(any());
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(translationService, never()).upsert(any(), any(), any());
        }

        private void assertUnchanged(BoardVariantEntity variant, boolean active, String colorName, String colorHex,
                long priceEntryId) {
            assertThat(variant.isActive()).isEqualTo(active);
            assertThat(variant.getColorName()).isEqualTo(colorName);
            assertThat(variant.getColorHex()).isEqualTo(colorHex);
            assertThat(variant.getTranslationKey()).isNull();
            assertThat(variant.getPriceEntryId()).isEqualTo(priceEntryId);
        }

        @ParameterizedTest(name = "[{index}] {1} kolumn, varnished=\"{0}\"")
        @MethodSource("invalidVarnishedInBothFormats")
        @DisplayName("brak wariantu: nieprawidłowa flaga nie tworzy płyty, ceny ani tłumaczeń")
        void invalidVarnishedDoesNotCreateVariant(String varnished, int columns) {
            installFakeRepositories();
            String row = row("WHITE", varnished, "50", columns);

            CsvImportResultResponse result = importRows(columns, row);

            assertSingleVarnishedRejection(result, row);
            verifyNothingSelectedOrPersisted();
            assertThat(storedVariants).isEmpty();
            assertThat(storedPrices).containsOnlyKeys(100L, 101L);
        }

        @ParameterizedTest(name = "[{index}] {1} kolumn, varnished=\"{0}\"")
        @MethodSource("invalidVarnishedInBothFormats")
        @DisplayName("istniejące warianty true i false: nieprawidłowa flaga nie zmienia żadnego z nich")
        void invalidVarnishedDoesNotTouchExistingTrueOrFalseVariant(String varnished, int columns) {
            installFakeRepositories(ownPlain, ownVarnished);
            String row = row("WHITE", varnished, "50", columns);

            CsvImportResultResponse result = importRows(columns, row);

            assertSingleVarnishedRejection(result, row);
            verifyNothingSelectedOrPersisted();
            assertThat(storedVariants).containsExactly(ownPlain, ownVarnished);
            assertThat(storedPrices).containsOnlyKeys(100L, 101L);
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("45.00");
            assertThat(storedPrices.get(101L)).isEqualByComparingTo("70.00");
            assertUnchanged(ownPlain, true, "Biały", "#F5F5F0", 100L);
            assertUnchanged(ownVarnished, true, "Biały lakierowany", "#FAFAFA", 101L);
        }

        @ParameterizedTest(name = "[{index}] {1} kolumn, varnished=\"{0}\"")
        @MethodSource("invalidVarnishedInBothFormats")
        @DisplayName("nieaktywny OWN/shadow: nieprawidłowa flaga go nie reaktywuje, GLOBAL nietknięty")
        void invalidVarnishedDoesNotReactivateInactiveOwnOrShadow(String varnished, int columns) {
            AppUserEntity systemUser = new AppUserEntity();
            systemUser.setId(UserBoardPriceService.SYSTEM_USER_ID);
            BoardVariantEntity global = BoardVariantEntity.builder()
                    .id(7L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały systemowy").colorHex("#EEEEEE")
                    .varnished(false).priceEntryId(200L).active(true).createdBy(systemUser).build();
            BoardVariantEntity shadow = BoardVariantEntity.builder()
                    .id(98L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Biały systemowy").colorHex("#EEEEEE")
                    .varnished(false).priceEntryId(300L).active(false).createdBy(user).build();
            ownVarnished.setActive(false);
            storedPrices.put(200L, new BigDecimal("40.00"));
            storedPrices.put(300L, BigDecimal.ZERO);
            installFakeRepositories(global, shadow, ownVarnished);
            String row = row("WHITE", varnished, "50", columns);

            CsvImportResultResponse result = importRows(columns, row);

            assertSingleVarnishedRejection(result, row);
            verifyNothingSelectedOrPersisted();
            assertThat(storedVariants).containsExactly(global, shadow, ownVarnished);
            assertUnchanged(shadow, false, "Biały systemowy", "#EEEEEE", 300L);
            assertUnchanged(ownVarnished, false, "Biały lakierowany", "#FAFAFA", 101L);
            assertUnchanged(global, true, "Biały systemowy", "#EEEEEE", 200L);
            assertThat(storedPrices.get(300L)).isEqualByComparingTo("0");
            assertThat(storedPrices.get(101L)).isEqualByComparingTo("70.00");
            assertThat(storedPrices.get(200L)).isEqualByComparingTo("40.00");
        }

        @Test
        @DisplayName("komunikat po polsku wskazuje varnished, dozwolone true/false i podaną wartość")
        void messageNamesFieldAndAllowedValuesInPolish() {
            installFakeRepositories(ownPlain, ownVarnished);

            CsvImportResultResponse result = importRows(7,
                    row("WHITE", "tru", "50", 7),
                    row("WHITE", "  ", "50", 7));

            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber,
                            CsvImportResultResponse.CsvLineError::getMessage)
                    .containsExactly(
                            tuple(2,
                                    "Nieprawidłowe dane wiersza — varnished: dozwolone wartości to true lub false"
                                            + " (podano: \"tru\")"),
                            tuple(3,
                                    "Nieprawidłowe dane wiersza — varnished: dozwolone wartości to true lub false"
                                            + " (podano: \"\")"));
            verifyNothingSelectedOrPersisted();
        }

        @ParameterizedTest(name = "[{index}] {2} kolumn, varnished=\"{0}\" → {1}")
        @MethodSource("validVarnishedInBothFormats")
        @DisplayName("poprawne true/false (dowolna wielkość liter, spacje): aktualizuje właściwy wariant i jego cenę")
        void validVarnishedUpdatesMatchingVariantOnly(String varnished, boolean expected, int columns) {
            installFakeRepositories(ownPlain, ownVarnished);
            BoardVariantEntity selected = expected ? ownVarnished : ownPlain;
            BoardVariantEntity other = expected ? ownPlain : ownVarnished;
            BigDecimal otherPrice = storedPrices.get(other.getPriceEntryId());
            String otherColorHex = other.getColorHex();

            CsvImportResultResponse result = importRows(columns, row("WHITE", varnished, "50", columns));

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            verify(priceCatalogService).updatePrice(selected.getPriceEntryId(), new BigDecimal("50"));
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            verify(priceCatalogService, never()).save(any());
            verify(boardVariantRepository).save(selected);
            verify(boardVariantRepository, never()).save(other);
            assertThat(storedVariants).containsExactly(ownPlain, ownVarnished);
            assertThat(storedPrices.get(selected.getPriceEntryId())).isEqualByComparingTo("50");
            assertThat(storedPrices.get(other.getPriceEntryId())).isEqualByComparingTo(otherPrice);
            assertThat(selected.getColorHex()).isEqualTo("#FFFFFF");
            assertThat(other.getColorHex()).isEqualTo(otherColorHex);
            assertThat(selected.getTranslationKey()).isEqualTo(columns == 9 ? "COLOR.WHITE" : null);
            assertThat(other.getTranslationKey()).isNull();
        }

        @ParameterizedTest(name = "[{index}] {2} kolumn, varnished=\"{0}\" → {1}")
        @MethodSource("validVarnishedInBothFormats")
        @DisplayName("poprawne true/false bez istniejącego wariantu: tworzy OWN z odczytaną flagą i ceną")
        void validVarnishedCreatesMissingVariantWithParsedFlag(String varnished, boolean expected, int columns) {
            installFakeRepositories();

            CsvImportResultResponse result = importRows(columns, row("WHITE", varnished, "50", columns));

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isZero();
            assertThat(storedVariants).singleElement().satisfies(created -> {
                assertThat(created.getId()).isEqualTo(500L);
                assertThat(created.isVarnished()).isEqualTo(expected);
                assertThat(created.getCreatedBy()).isSameAs(user);
                assertThat(created.isActive()).isTrue();
                assertThat(created.getPriceEntryId()).isEqualTo(600L);
            });
            assertThat(storedPrices.get(600L)).isEqualByComparingTo("50");
        }

        @Test
        @DisplayName("import mieszany: puste linie i nagłówek pominięte, błędne flagi z numerem linii, reszta zapisana")
        void mixedImportRejectsOnlyInvalidVarnishedRows() {
            installFakeRepositories(ownPlain, ownVarnished);

            CsvImportResultResponse result = importRows(7,
                    row("WHITE", "TRUE", "72", 7),
                    "",
                    row("WHITE", "tru", "50", 7),
                    "   ",
                    UserBoardPriceService.CSV_HEADER,
                    row("WHITE", "1", "51", 7),
                    row("WHITE", " false ", "48", 7),
                    row("BLACK", "true", "80", 7));

            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isEqualTo(2);
            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber)
                    .containsExactly(4, 7);
            assertThat(result.getErrors()).allSatisfy(error ->
                    assertThat(error.getMessage()).contains("varnished", "true lub false"));
            verify(priceCatalogService).updatePrice(101L, new BigDecimal("72"));
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("48"));
            verify(priceCatalogService, times(2)).updatePrice(anyLong(), any());
            verify(priceCatalogService, times(1)).save(any());
            assertThat(storedPrices.get(101L)).isEqualByComparingTo("72");
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("48");
            assertThat(storedVariants).hasSize(3);
            BoardVariantEntity created = storedVariants.get(2);
            assertThat(created.getColorCode()).isEqualTo("BLACK");
            assertThat(created.isVarnished()).isTrue();
            assertThat(storedPrices.get(created.getPriceEntryId())).isEqualByComparingTo("80");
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

        /**
         * Stan „bazy”: lookup OWN odwzorowuje predicate zapytania (bez filtra active), zapis nadaje ID nowym rekordom.
         */
        private final List<BoardVariantEntity> storedVariants = new ArrayList<>();
        private final Map<Long, BigDecimal> storedPrices = new HashMap<>();
        private final AtomicLong nextVariantId = new AtomicLong(500);
        private final AtomicLong nextPriceId = new AtomicLong(600);

        private BoardVariantEntity inactiveOwn;

        @BeforeEach
        void setUpInactiveOwn() {
            inactiveOwn = BoardVariantEntity.builder()
                    .id(99L).material(material).thicknessMm(18).colorCode("WHITE")
                    .colorName("Stary biały").colorHex("#F5F5F0")
                    .varnished(false).priceEntryId(100L).active(false).createdBy(user).build();
            storedPrices.put(100L, new BigDecimal("40.00"));
            installFakeRepositories(inactiveOwn);
        }

        static Stream<Arguments> bomFormatsAndLineEndings() {
            return Stream.of(named("z BOM", true), named("bez BOM", false))
                    .flatMap(bom -> Stream.of(7, 9)
                            .flatMap(columns -> Stream.of(named("LF", "\n"), named("CRLF", "\r\n"))
                                    .map(eol -> Arguments.of(bom, columns, eol))));
        }

        static Stream<Arguments> bomAndLineEndings() {
            return Stream.of(named("z BOM", true), named("bez BOM", false))
                    .flatMap(bom -> Stream.of(named("LF", "\n"), named("CRLF", "\r\n"))
                            .map(eol -> Arguments.of(bom, eol)));
        }

        static Stream<Arguments> filesWithoutDataRows() {
            return Stream.of(
                    Arguments.of(named("pusty plik", new byte[0])),
                    Arguments.of(named("sam BOM", utf8(true, ""))),
                    Arguments.of(named("BOM + LF", utf8(true, "\n"))),
                    Arguments.of(named("BOM + CRLF", utf8(true, "\r\n"))),
                    Arguments.of(named("BOM + nagłówek 7 kolumn", utf8(true, UserBoardPriceService.CSV_HEADER))),
                    Arguments.of(named("BOM + nagłówek 9 kolumn",
                            utf8(true, UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS + "\r\n"))));
        }

        private static String header(int columns) {
            return columns == 9
                    ? UserBoardPriceService.CSV_HEADER_WITH_TRANSLATIONS
                    : UserBoardPriceService.CSV_HEADER;
        }

        private static String whiteRow(int columns) {
            String row = "CHIPBOARD;18;WHITE;Biały;#FFFFFF;false;45.00";
            return columns == 9 ? row + ";Biały;White" : row;
        }

        private static String yellowRow(int columns) {
            String row = "CHIPBOARD;18;YELLOW;Żółty;#FFD700;true;60,50";
            return columns == 9 ? row + ";Żółty;Yellow" : row;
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

        private CsvImportResultResponse importBytes(byte[] csv) {
            return service.importCsv(new MockMultipartFile("file", "plyty.csv", "text/csv", csv));
        }

        private void installFakeRepositories(BoardVariantEntity... variants) {
            storedVariants.addAll(List.of(variants));
            lenient().when(materialRepository.findByCode("CHIPBOARD")).thenReturn(Optional.of(material));
            lenient().when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
            lenient().when(boardVariantRepository.findOwnByMaterialCodeAndParams(
                            any(), anyInt(), any(), anyBoolean(), anyLong()))
                    .thenAnswer(inv -> storedVariants.stream()
                            .filter(v -> v.getMaterial().getCode().equals(inv.getArgument(0))
                                    && v.getThicknessMm().equals(inv.getArgument(1))
                                    && v.getColorCode().equals(inv.getArgument(2))
                                    && v.isVarnished() == (Boolean) inv.getArgument(3)
                                    && v.getCreatedBy().getId().equals(inv.getArgument(4)))
                            .findFirst());
            lenient().when(boardVariantRepository.save(any())).thenAnswer(inv -> {
                BoardVariantEntity entity = inv.getArgument(0);
                if (entity.getId() == null) {
                    entity.setId(nextVariantId.getAndIncrement());
                    storedVariants.add(entity);
                }
                return entity;
            });
            lenient().when(priceCatalogService.save(any())).thenAnswer(inv -> {
                PriceEntryEntity entry = inv.getArgument(0);
                entry.setId(nextPriceId.getAndIncrement());
                storedPrices.put(entry.getId(), entry.getCurrentPrice());
                return entry;
            });
            lenient().when(priceCatalogService.updatePrice(anyLong(), any())).thenAnswer(inv -> {
                Long id = inv.getArgument(0);
                BigDecimal price = inv.getArgument(1);
                storedPrices.put(id, price);
                return PriceEntryEntity.builder().id(id).name("updated").unit("m2").currentPrice(price).build();
            });
        }

        private void verifyNothingSelectedOrPersisted() {
            verify(materialRepository, never()).findByCode(any());
            verify(boardVariantRepository, never()).findOwnByMaterialCodeAndParams(
                    any(), anyInt(), any(), anyBoolean(), anyLong());
            verify(boardVariantRepository, never()).save(any());
            verify(priceCatalogService, never()).save(any());
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            verify(translationService, never()).upsert(any(), any(), any());
        }

        /**
         * Wiersz WHITE reaktywuje nieaktywny OWN (ID i wpis ceny zachowane), wiersz YELLOW tworzy nowy OWN.
         */
        private void assertWhiteReactivatedAndYellowCreated(CsvImportResultResponse result, int columns) {
            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isEqualTo(1);

            ArgumentCaptor<String> materialCodes = ArgumentCaptor.forClass(String.class);
            verify(materialRepository, times(2)).findByCode(materialCodes.capture());
            assertThat(materialCodes.getAllValues()).containsExactly("CHIPBOARD", "CHIPBOARD");
            verify(boardVariantRepository).findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L);
            verify(boardVariantRepository).findOwnByMaterialCodeAndParams("CHIPBOARD", 18, "YELLOW", true, 3L);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("45.00"));
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            ArgumentCaptor<PriceEntryEntity> savedPrice = ArgumentCaptor.forClass(PriceEntryEntity.class);
            verify(priceCatalogService, times(1)).save(savedPrice.capture());
            assertThat(savedPrice.getValue().getName()).isEqualTo("CHIPBOARD 18mm YELLOW");
            assertThat(savedPrice.getValue().getCurrentPrice()).isEqualByComparingTo("60.50");
            verify(boardVariantRepository, times(2)).save(any());

            assertThat(storedVariants).hasSize(2);
            assertThat(storedVariants.get(0)).isSameAs(inactiveOwn);
            assertThat(inactiveOwn.getId()).isEqualTo(99L);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(inactiveOwn.getPriceEntryId()).isEqualTo(100L);
            assertThat(inactiveOwn.getColorName()).isEqualTo("Biały");
            assertThat(inactiveOwn.getColorHex()).isEqualTo("#FFFFFF");
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("45.00");

            BoardVariantEntity created = storedVariants.get(1);
            assertThat(created.getId()).isEqualTo(500L);
            assertThat(created.getMaterial()).isSameAs(material);
            assertThat(created.getThicknessMm()).isEqualTo(18);
            assertThat(created.getColorCode()).isEqualTo("YELLOW");
            assertThat(created.getColorName()).isEqualTo("Żółty");
            assertThat(created.getColorHex()).isEqualTo("#FFD700");
            assertThat(created.isVarnished()).isTrue();
            assertThat(created.isActive()).isTrue();
            assertThat(created.getCreatedBy()).isSameAs(user);
            assertThat(created.getPriceEntryId()).isEqualTo(600L);
            assertThat(storedPrices.get(600L)).isEqualByComparingTo("60.50");

            if (columns == 9) {
                assertThat(inactiveOwn.getTranslationKey()).isEqualTo("COLOR.WHITE");
                assertThat(created.getTranslationKey()).isEqualTo("COLOR.YELLOW");
                verify(translationService).upsert("COLOR.WHITE", "PL", "Biały");
                verify(translationService).upsert("COLOR.WHITE", "EN", "White");
                verify(translationService).upsert("COLOR.YELLOW", "PL", "Żółty");
                verify(translationService).upsert("COLOR.YELLOW", "EN", "Yellow");
                verify(translationService, times(4)).upsert(any(), any(), any());
            } else {
                assertThat(inactiveOwn.getTranslationKey()).isNull();
                assertThat(created.getTranslationKey()).isNull();
                verify(translationService, never()).upsert(any(), any(), any());
            }
        }

        @ParameterizedTest(name = "[{index}] {0}, {1} kolumn, {2}")
        @MethodSource("bomFormatsAndLineEndings")
        @DisplayName("nagłówek: rozpoznany także po BOM, brak fikcyjnego błędu w linii 1, wiersze zapisane")
        void headerIsRecognizedWithAndWithoutBom(boolean bom, int columns, String eol) {
            CsvImportResultResponse result = importBytes(
                    utf8(bom, lines(eol, header(columns), whiteRow(columns), yellowRow(columns))));

            assertWhiteReactivatedAndYellowCreated(result, columns);
        }

        @ParameterizedTest(name = "[{index}] {0}, {1} kolumn, {2}")
        @MethodSource("bomFormatsAndLineEndings")
        @DisplayName("bez nagłówka: pierwszy wiersz po BOM zapisany, materialCode bez U+FEFF")
        void firstDataRowIsPersistedWithAndWithoutBom(boolean bom, int columns, String eol) {
            CsvImportResultResponse result = importBytes(
                    utf8(bom, lines(eol, whiteRow(columns), yellowRow(columns))));

            assertWhiteReactivatedAndYellowCreated(result, columns);
        }

        @ParameterizedTest(name = "[{index}] {0}")
        @MethodSource("filesWithoutDataRows")
        @DisplayName("pusty plik, sam BOM lub BOM z samym nagłówkiem: brak błędów i zapisów")
        void fileWithoutDataRowsImportsNothing(byte[] csv) {
            CsvImportResultResponse result = importBytes(csv);

            assertThat(result.getErrors()).isEmpty();
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isZero();
            verifyNothingSelectedOrPersisted();
            assertThat(inactiveOwn.isActive()).isFalse();
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("40.00");
        }

        @ParameterizedTest(name = "[{index}] {0}, {1}")
        @MethodSource("bomAndLineEndings")
        @DisplayName("import mieszany: błędy z fizycznym numerem linii, walidacja varnished i ceny, reszta zapisana")
        void mixedImportReportsPhysicalLineNumbers(boolean bom, String eol) {
            String invalidVarnished = "CHIPBOARD;18;WHITE;Biały;#FFFFFF;tak;46.00";
            String priceOverLimit = "CHIPBOARD;18;BLACK;Czarny;#000000;false;100000";
            String unknownMaterial = "NIEZNANY;18;WHITE;;;false;45.00";
            String invalidThickness = "CHIPBOARD;abc;WHITE;;;false;45.00";

            CsvImportResultResponse result = importBytes(utf8(bom, lines(eol,
                    UserBoardPriceService.CSV_HEADER,   // linia 1 — nagłówek (po BOM albo bez)
                    whiteRow(7),                        // linia 2 — reaktywacja nieaktywnego OWN
                    "",                                 // linia 3 — pusta, pomijana
                    invalidVarnished,                   // linia 4
                    priceOverLimit,                     // linia 5
                    unknownMaterial,                    // linia 6
                    yellowRow(7),                       // linia 7 — nowy OWN
                    invalidThickness)));                // linia 8

            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getLineNumber,
                            CsvImportResultResponse.CsvLineError::getLine)
                    .containsExactly(
                            tuple(4, invalidVarnished),
                            tuple(5, priceOverLimit),
                            tuple(6, unknownMaterial),
                            tuple(8, invalidThickness));
            assertThat(result.getErrors())
                    .extracting(CsvImportResultResponse.CsvLineError::getMessage)
                    .satisfiesExactly(
                            message -> assertThat(message).isEqualTo("Nieprawidłowe dane wiersza — varnished: "
                                    + "dozwolone wartości to true lub false (podano: \"tak\")"),
                            message -> assertThat(message).isEqualTo("Nieprawidłowe dane wiersza — pricePerM2: "
                                    + "wartość może wynosić maksymalnie 99999.99"),
                            message -> assertThat(message).isEqualTo("Nieznany materialCode: NIEZNANY"),
                            message -> assertThat(message).startsWith("Błąd parsowania liczby: "));
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isEqualTo(1);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("45.00"));
            verify(priceCatalogService, times(1)).updatePrice(anyLong(), any());
            verify(priceCatalogService, times(1)).save(any());
            verify(boardVariantRepository, times(2)).save(any());
            assertThat(storedVariants).hasSize(2);
            assertThat(inactiveOwn.isActive()).isTrue();
            assertThat(storedVariants.get(1).getColorCode()).isEqualTo("YELLOW");
            assertThat(storedPrices.get(storedVariants.get(1).getPriceEntryId())).isEqualByComparingTo("60.50");
        }

        @Test
        @DisplayName("U+FEFF poza początkiem pliku nie jest usuwany: taki wiersz odrzucony z numerem linii")
        void byteOrderMarkInsideFileIsNotStripped() {
            String rowWithInnerBom = BOM_CHAR + whiteRow(7);

            CsvImportResultResponse result = importBytes(utf8(true, lines("\n",
                    UserBoardPriceService.CSV_HEADER,   // linia 1 — BOM na początku pliku
                    rowWithInnerBom,                    // linia 2 — U+FEFF wewnątrz pliku zostaje
                    yellowRow(7))));                    // linia 3

            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(2);
                assertThat(error.getLine()).isEqualTo(rowWithInnerBom);
                assertThat(error.getMessage()).isEqualTo("Nieznany materialCode: " + BOM_CHAR + "CHIPBOARD");
            });
            assertThat(result.getAdded()).isEqualTo(1);
            assertThat(result.getUpdated()).isZero();
            verify(priceCatalogService, never()).updatePrice(anyLong(), any());
            assertThat(inactiveOwn.isActive()).isFalse();
            assertThat(storedPrices.get(100L)).isEqualByComparingTo("40.00");
        }

        @Test
        @DisplayName("usuwany jest tylko jeden BOM: drugi U+FEFF na początku pliku zostaje w linii 1")
        void onlyOneLeadingByteOrderMarkIsStripped() {
            String headerAfterSecondBom = BOM_CHAR + UserBoardPriceService.CSV_HEADER;

            CsvImportResultResponse result = importBytes(utf8(true, lines("\n", headerAfterSecondBom, whiteRow(7))));

            assertThat(result.getErrors()).singleElement().satisfies(error -> {
                assertThat(error.getLineNumber()).isEqualTo(1);
                assertThat(error.getLine()).isEqualTo(headerAfterSecondBom);
                assertThat(error.getMessage()).startsWith("Błąd parsowania liczby: ");
            });
            assertThat(result.getAdded()).isZero();
            assertThat(result.getUpdated()).isEqualTo(1);
            verify(priceCatalogService).updatePrice(100L, new BigDecimal("45.00"));
            assertThat(inactiveOwn.isActive()).isTrue();
        }
    }

    @Nested
    @DisplayName("resolveColorName() — via toResponse()")
    class ResolveColorNameTests {

        @Test
        @DisplayName("translationKey present and translated → returns translation")
        void usesTranslation() {
            BoardVariantEntity variantWithKey = BoardVariantEntity.builder()
                    .id(1L).material(material).thicknessMm(18).colorCode("RAL9016")
                    .colorName("Biały").translationKey("COLOR.RAL9016")
                    .priceEntryId(100L).active(true).createdBy(user).build();

            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variantWithKey));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());
            when(translationService.translate("COLOR.RAL9016")).thenReturn("Biały RAL9016");

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getColorName()).isEqualTo("Biały RAL9016");
        }

        @Test
        @DisplayName("translationKey present but not found → falls back to colorName")
        void fallsBackToColorName() {
            BoardVariantEntity variantWithKey = BoardVariantEntity.builder()
                    .id(1L).material(material).thicknessMm(18).colorCode("RAL9016")
                    .colorName("Biały").translationKey("COLOR.RAL9016")
                    .priceEntryId(100L).active(true).createdBy(user).build();

            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variantWithKey));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());
            // TranslationService returns key itself when not found
            when(translationService.translate("COLOR.RAL9016")).thenReturn("COLOR.RAL9016");

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getColorName()).isEqualTo("Biały");
        }

        @Test
        @DisplayName("no translationKey, colorName present → returns colorName")
        void usesColorName() {
            // default variant has no translationKey
            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variant));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getColorName()).isEqualTo("Biały");
        }

        @Test
        @DisplayName("no translationKey, no colorName → returns colorCode")
        void fallsBackToColorCode() {
            BoardVariantEntity variantNoName = BoardVariantEntity.builder()
                    .id(1L).material(material).thicknessMm(18).colorCode("RAL9016")
                    .colorName(null).translationKey(null)
                    .priceEntryId(100L).active(true).createdBy(user).build();

            when(boardVariantRepository.findAllForUser(3L, 1L)).thenReturn(List.of(variantNoName));
            when(priceCatalogService.findPricesBatch(any())).thenReturn(Map.of());

            List<BoardPriceResponse> result = service.listForUser();

            assertThat(result.get(0).getColorName()).isEqualTo("RAL9016");
        }
    }
}
