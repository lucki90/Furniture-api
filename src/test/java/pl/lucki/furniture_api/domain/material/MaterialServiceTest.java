package pl.lucki.furniture_api.domain.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.material.dto.BoardVariantDto;
import pl.lucki.furniture_api.domain.material.dto.MaterialDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;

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

    private MaterialEntity materialEntity(String code, BigDecimal density) {
        return MaterialEntity.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .densityKgDm3(density)
                .build();
    }

    private MaterialDto materialDto(String code, BigDecimal density) {
        return MaterialDto.builder()
                .code(code)
                .translationKey("mat." + code.toLowerCase())
                .densityKgDm3(density)
                .build();
    }

    private BoardVariantEntity variantEntity() {
        return BoardVariantEntity.builder()
                .id(1L)
                .colorCode("WHITE")
                .build();
    }

    @Nested
    @DisplayName("loadCache")
    class LoadCacheTests {

        @Test
        void shouldPopulateCacheFromRepository() {
            // arrange
            MaterialEntity entity = materialEntity("CHIPBOARD", BigDecimal.valueOf(0.7));
            MaterialDto dto = materialDto("CHIPBOARD", BigDecimal.valueOf(0.7));
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);

            // act
            service.loadCache();

            // assert
            assertThat(service.getMaterial("CHIPBOARD")).contains(dto);
        }

        @Test
        void shouldClearPreviousEntriesOnRefresh() {
            // arrange
            MaterialEntity entity = materialEntity("CHIPBOARD", BigDecimal.valueOf(0.7));
            when(materialRepository.findAllActive()).thenReturn(List.of(entity)).thenReturn(List.of());
            when(mapper.toDto(entity)).thenReturn(materialDto("CHIPBOARD", BigDecimal.valueOf(0.7)));

            // act
            service.loadCache();
            service.loadCache();

            // assert
            assertThat(service.getMaterial("CHIPBOARD")).isEmpty();
        }
    }

    @Nested
    @DisplayName("getAllMaterials")
    class GetAllMaterialsTests {

        @Test
        void shouldReturnImmutableAndSortedList() {
            // arrange
            MaterialEntity mdf = materialEntity("MDF", BigDecimal.valueOf(0.65));
            MaterialEntity chipboard = materialEntity("CHIPBOARD", BigDecimal.valueOf(0.7));
            when(materialRepository.findAllActive()).thenReturn(List.of(mdf, chipboard));
            when(mapper.toDto(mdf)).thenReturn(materialDto("MDF", BigDecimal.valueOf(0.65)));
            when(mapper.toDto(chipboard)).thenReturn(materialDto("CHIPBOARD", BigDecimal.valueOf(0.7)));
            service.loadCache();

            // act
            List<MaterialDto> result = service.getAllMaterials();
            MaterialDto other = materialDto("OTHER", BigDecimal.ONE);

            // assert
            assertThat(result).extracting(MaterialDto::getCode).containsExactly("CHIPBOARD", "MDF");
            assertThatThrownBy(() -> result.add(other))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("getBoardVariantDensity")
    class GetBoardVariantDensityTests {

        @Test
        void shouldReturnDensityWhenConfigured() {
            // arrange
            MaterialEntity entity = materialEntity("MDF", BigDecimal.valueOf(0.65));
            MaterialDto dto = materialDto("MDF", BigDecimal.valueOf(0.65));
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            // act
            BigDecimal density = service.getBoardVariantDensity("MDF");

            // assert
            assertThat(density).isEqualByComparingTo("0.65");
        }

        @Test
        void shouldThrowWhenMaterialMissingFromCache() {
            // act
            BaseValidationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    BaseValidationException.class,
                    () -> service.getBoardVariantDensity("UNKNOWN")
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.material.density.not.configured");
            assertThat(exception.getLogMessage()).contains("UNKNOWN");
        }

        @Test
        void shouldThrowWhenDensityMissingForMaterial() {
            // arrange
            MaterialEntity entity = materialEntity("HDF", null);
            MaterialDto dto = materialDto("HDF", null);
            when(materialRepository.findAllActive()).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);
            service.loadCache();

            // act
            BaseValidationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    BaseValidationException.class,
                    () -> service.getBoardVariantDensity("HDF")
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.material.density.not.configured");
            assertThat(exception.getLogMessage()).contains("HDF");
        }
    }

    @Nested
    @DisplayName("findBoardVariant")
    class FindBoardVariantTests {

        @Test
        void shouldQueryOnlySystemVariantForNullUserId() {
            // arrange
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.empty());

            // act
            service.findBoardVariant("MDF", 18, "WHITE", false, null);

            // assert
            verify(boardVariantRepository).findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L);
        }

        @Test
        void shouldReturnUserVariantWithoutFallbackWhenFound() {
            // arrange
            BoardVariantEntity userVariant = variantEntity();
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 2L))
                    .thenReturn(Optional.of(userVariant));

            // act
            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            // assert
            assertThat(result).contains(userVariant);
            verify(boardVariantRepository, never())
                    .findByMaterialCodeAndParams(anyString(), anyInt(), anyString(), anyBoolean(), eq(1L));
        }

        @Test
        void shouldFallbackToSystemVariantWhenUserVariantMissing() {
            // arrange
            BoardVariantEntity systemVariant = BoardVariantEntity.builder().id(99L).build();
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 2L))
                    .thenReturn(Optional.empty());
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.of(systemVariant));

            // act
            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            // assert
            assertThat(result).contains(systemVariant);
        }

        @Test
        void shouldQueryOnlySystemVariantForSystemUserId() {
            // arrange
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.empty());

            // act
            service.findBoardVariant("MDF", 18, "WHITE", false, 1L);

            // assert
            verify(boardVariantRepository, never())
                    .findByMaterialCodeAndParams(anyString(), anyInt(), anyString(), anyBoolean(), eq(2L));
            verify(boardVariantRepository)
                    .findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L);
        }

        @Test
        void shouldReturnEmptyWhenNeitherUserNorSystemVariantExists() {
            // arrange
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 2L))
                    .thenReturn(Optional.empty());
            when(boardVariantRepository.findByMaterialCodeAndParams("MDF", 18, "WHITE", false, 1L))
                    .thenReturn(Optional.empty());

            // act
            Optional<BoardVariantEntity> result = service.findBoardVariant("MDF", 18, "WHITE", false, 2L);

            // assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("refreshCache")
    class RefreshCacheTests {

        @Test
        void shouldReloadCacheUsingLatestRepositoryState() {
            // arrange
            MaterialEntity chipboard = materialEntity("CHIPBOARD", BigDecimal.valueOf(0.7));
            MaterialEntity mdf = materialEntity("MDF", BigDecimal.valueOf(0.65));
            when(materialRepository.findAllActive())
                    .thenReturn(List.of(chipboard))
                    .thenReturn(List.of(mdf));
            when(mapper.toDto(chipboard)).thenReturn(materialDto("CHIPBOARD", BigDecimal.valueOf(0.7)));
            when(mapper.toDto(mdf)).thenReturn(materialDto("MDF", BigDecimal.valueOf(0.65)));
            service.loadCache();

            // act
            service.refreshCache();

            // assert
            assertThat(service.getMaterial("CHIPBOARD")).isEmpty();
            assertThat(service.getMaterial("MDF")).isPresent();
        }
    }

    @Nested
    @DisplayName("getMaterial")
    class GetMaterialTests {

        @Test
        void shouldReturnEmptyOptionalWhenMaterialIsMissing() {
            // arrange
            when(materialRepository.findAllActive()).thenReturn(List.of());
            service.loadCache();

            // act
            Optional<MaterialDto> result = service.getMaterial("UNKNOWN");

            // assert
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("getBoardVariantsForUser")
    class GetBoardVariantsForUserTests {

        @Test
        void shouldReturnMappedVariantsForUserAndSystem() {
            // arrange
            BoardVariantEntity entity = variantEntity();
            BoardVariantDto dto = BoardVariantDto.builder().id(1L).colorCode("WHITE").build();
            when(boardVariantRepository.findAllForUser(2L, 1L)).thenReturn(List.of(entity));
            when(mapper.toDto(entity)).thenReturn(dto);

            // act
            List<BoardVariantDto> result = service.getBoardVariantsForUser(2L);

            // assert
            assertThat(result).containsExactly(dto);
        }

        @Test
        void shouldReturnEmptyListWhenNoVariantsFound() {
            // arrange
            when(boardVariantRepository.findAllForUser(2L, 1L)).thenReturn(List.of());

            // act
            List<BoardVariantDto> result = service.getBoardVariantsForUser(2L);

            // assert
            assertThat(result).isEmpty();
        }
    }
}
