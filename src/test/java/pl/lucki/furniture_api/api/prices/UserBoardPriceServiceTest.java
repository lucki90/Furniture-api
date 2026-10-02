package pl.lucki.furniture_api.api.prices;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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

    @InjectMocks
    private UserBoardPriceService service;

    private AppUserEntity user;
    private MaterialEntity material;
    private PriceEntryEntity priceEntry;
    private BoardVariantEntity variant;

    @BeforeEach
    void setUp() {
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams(any(), anyInt(), any(), eq(false), eq(3L)))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "RAL9016", false, 3L))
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
            when(boardVariantRepository.findByMaterialCodeAndParams("CHIPBOARD", 18, "WHITE", false, 3L))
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
