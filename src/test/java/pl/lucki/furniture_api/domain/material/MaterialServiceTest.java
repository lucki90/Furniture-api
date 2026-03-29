package pl.lucki.furniture_api.domain.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.material.dto.BoardVariantDto;
import pl.lucki.furniture_api.domain.material.dto.MaterialDto;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;

/**
 * Unit tests for MaterialService — cache materiałów, lookup wariantów płyt, zwrot gęstości.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialService")
class MaterialServiceTest {

    @Mock
    private MaterialRepository materialRepository;
    @Mock
    private BoardVariantRepository boardVariantRepository;
    @Mock
    private EntityDtoMapper mapper;

    @InjectMocks
    private MaterialService service;

    // ─── helpers ────────────────────────────────────────────────────────────

    private MaterialEntity materialEntity(String code) {
        return MaterialEntity.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .build();
    }

    private MaterialDto materialDto(String code) {
        return MaterialDto.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .build();
    }

    private BoardVariantEntity variantEntity() {
        return BoardVariantEntity.builder()
                .id(1L)
                .colorCode("WHITE")
                .build();
    }

    private MaterialEntity materialEntityWithDensity(String code, BigDecimal density) {
        return MaterialEntity.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .densityKgDm3(density)
                .build();
    }

    private MaterialDto materialDtoWithDensity(String code, BigDecimal density) {
        return MaterialDto.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .densityKgDm3(density)
                .build();
    }

    // ── loadCache ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("loadCache()")
    class LoadCacheTests {

        @Test
        @DisplayName("Wypełnia cache materiałami z repozytorium")
        void populatesFromRepository() {
            MaterialEntity entity = materialEntity("CHIPBOARD");
            MaterialDto dto = materialDto("CHIPBOARD");
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);

            service.loadCache();

            assertThat(service.getMaterial("CHIPBOARD")).contains(dto);
        }

        @Test
        @DisplayName("Czyści poprzednie wpisy przed ponownym załadowaniem (refresh)")
        void clearsOldEntriesOnRefresh() {
            MaterialEntity entityOld = materialEntity("CHIPBOARD");
            when(materialRepository.findAllActive()).thenReturn(List.of(entityOld));
            when(mapper.toDto(entityOld)).thenReturn(materialDto("CHIPBOARD"));
            service.loadCache();
            assertThat(service.getMaterial("CHIPBOARD")).isPresent();

            // Po refresh z nową listą (bez CHIPBOARD) — cache powinien być inny
            when(materialRepository.findAllActive()).thenReturn(List.of());
            service.loadCache();

            assertThat(service.getMaterial("CHIPBOARD")).isEmpty();
        }
    }

    // ── getMaterial ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getMaterial()")
    class GetMaterialTests {

        @Test
        @DisplayName("Materiał w cache — zwraca Optional z DTO")
        void materialInCache_returnsDto() {
            MaterialEntity entity = materialEntity("MDF");
            MaterialDto dto = materialDto("MDF");
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            assertThat(service.getMaterial("MDF")).contains(dto);
        }

        @Test
        @DisplayName("Materiał nieznany — zwraca Optional.empty()")
        void unknownMaterial_returnsEmpty() {
            assertThat(service.getMaterial("NONEXISTENT")).isEmpty();
        }
    }

    // ── getAllMaterials ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("getAllMaterials()")
    class GetAllMaterialsTests {

        @Test
        @DisplayName("Zwraca kopię cache — immutable")
        void returnsCopyOfCache() {
            MaterialEntity entity = materialEntity("MDF");
            MaterialDto dto = materialDto("MDF");
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            List<MaterialDto> result = service.getAllMaterials();

            assertThat(result).containsExactly(dto);
            assertThatThrownBy(() -> result.add(materialDto("OTHER")))
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("Pusty cache — zwraca pustą listę")
        void emptyCache_returnsEmptyList() {
            assertThat(service.getAllMaterials()).isEmpty();
        }
    }

    // ── getBoardVariantDensity ───────────────────────────────────────────────

    @Nested
    @DisplayName("getBoardVariantDensity()")
    class GetBoardVariantDensityTests {

        @Test
        @DisplayName("Materiał w cache z gęstością — zwraca gęstość z cache")
        void materialInCacheWithDensity_returnsDensity() {
            MaterialEntity entity = materialEntityWithDensity("MDF", BigDecimal.valueOf(0.65));
            MaterialDto dto = materialDtoWithDensity("MDF", BigDecimal.valueOf(0.65));
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            assertThat(service.getBoardVariantDensity("MDF"))
                    .isEqualByComparingTo("0.65");
        }

        @Test
        @DisplayName("Materiał nieznany (brak w cache) — zwraca domyślne 0.7")
        void materialNotInCache_returnsDefault07() {
            assertThat(service.getBoardVariantDensity("UNKNOWN"))
                    .isEqualByComparingTo("0.7");
        }

        @Test
        @DisplayName("Materiał w cache, densityKgDm3 = null — zwraca domyślne 0.7")
        void materialInCacheWithNullDensity_returnsDefault07() {
            MaterialEntity entity = materialEntityWithDensity("HDF", null);
            MaterialDto dto = materialDtoWithDensity("HDF", null);
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            assertThat(service.getBoardVariantDensity("HDF"))
                    .isEqualByComparingTo("0.7");
        }
    }

    // ── findBoardVariant ─────────────────────────────────────────────────────

    @Nested
    @DisplayName("findBoardVariant() — priorytet user > system")
    class FindBoardVariantTests {

        @Test
        @DisplayName("userId = null — odpytuje tylko systemowy wariant (userId=1)")
        void nullUserId_queriesOnlySystemUser() {
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.empty());

            service.findBoardVariant("MDF", 18, "WHITE", false, null);

            // Nie powinno być zapytania z userId innym niż 1
            verify(boardVariantRepository).findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L);
        }

        @Test
        @DisplayName("userId = 1 (systemowy) — odpytuje tylko systemowy wariant bez dodatkowego zapytania")
        void systemUserId_queriesOnlySystemOnce() {
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.empty());

            service.findBoardVariant("MDF", 18, "WHITE", false, 1L);

            verify(boardVariantRepository).findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L);
        }

        @Test
        @DisplayName("userId = 2, wariant użytkownika znaleziony — zwraca wariant użytkownika, NIE system")
        void customUserId_userVariantFound_returnsUserVariant() {
            BoardVariantEntity userVariant = variantEntity();

            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 2L))
                    .thenReturn(Optional.of(userVariant));

            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            assertThat(result).contains(userVariant);
            verify(boardVariantRepository, never())
                    .findByMaterialCodeAndParams(anyString(), anyInt(), anyString(), anyBoolean(), eq(1L));
        }

        @Test
        @DisplayName("userId = 2, brak wariantu użytkownika — fallback do systemowego")
        void customUserId_userVariantMissing_fallsBackToSystem() {
            BoardVariantEntity systemVariant = BoardVariantEntity.builder().id(99L).build();

            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 2L))
                    .thenReturn(Optional.empty());
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.of(systemVariant));

            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            assertThat(result).contains(systemVariant);
            verify(boardVariantRepository).findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L);
        }

        @Test
        @DisplayName("userId = 2, brak wariantu użytkownika ani systemowego — zwraca Optional.empty()")
        void customUserId_noVariantAnywhere_returnsEmpty() {
            when(boardVariantRepository.findByMaterialCodeAndParams(anyString(), anyInt(), anyString(), anyBoolean(), any()))
                    .thenReturn(Optional.empty());

            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            assertThat(result).isEmpty();
        }
    }

    // ── getBoardVariantsForUser ──────────────────────────────────────────────

    @Nested
    @DisplayName("getBoardVariantsForUser()")
    class GetBoardVariantsForUserTests {

        @Test
        @DisplayName("Zwraca zmapowaną listę wariantów dla użytkownika + systemowych")
        void returnsVariantsForUserAndSystem() {
            BoardVariantEntity entity = variantEntity();
            BoardVariantDto dto = BoardVariantDto.builder().id(1L).colorCode("WHITE").build();

            when(boardVariantRepository.findAllForUser(2L, 1L)).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);

            List<BoardVariantDto> result = service.getBoardVariantsForUser(2L);

            assertThat(result).containsExactly(dto);
        }

        @Test
        @DisplayName("Brak wariantów — zwraca pustą listę")
        void noVariants_returnsEmptyList() {
            when(boardVariantRepository.findAllForUser(2L, 1L)).thenReturn(List.of());

            assertThat(service.getBoardVariantsForUser(2L)).isEmpty();
        }
    }
}
