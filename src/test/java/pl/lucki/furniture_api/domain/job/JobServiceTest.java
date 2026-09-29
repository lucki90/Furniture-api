package pl.lucki.furniture_api.domain.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.assembly.AssemblyDto;
import pl.lucki.furniture_api.domain.job.assembly.AssemblyTypeEnum;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.job.milling.MillingDto;
import pl.lucki.furniture_api.domain.job.milling.MillingTypeEnum;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.JobPriceKey;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    private static final String MILLING_CATEGORY = JobCategoryEnum.MILLING.name();
    private static final String HINGE_MILLING_TYPE = MillingTypeEnum.HINGE_MILLING.name();
    private static final String CATEGORY_1 = "cat1";
    private static final String CATEGORY_2 = "cat2";
    private static final String TYPE_1 = "type1";
    private static final String TYPE_2 = "type2";

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private OptimalCuttingCalculator optimalCuttingCalculator;

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    @Mock
    private JobCatalogService jobCatalogService;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        lenient().when(sheetConfigProvider.getMmInMeter()).thenReturn(1000);
        jobService = new JobService(
                optimalCuttingCalculator,
                sheetConfigProvider,
                jobCatalogService,
                new CabinetCalculationProfileResolver());
    }

    private PriceEntryDto priceEntry(BigDecimal price) {
        return PriceEntryDto.builder()
                .id(1L)
                .price(price)
                .unit("m")
                .build();
    }

    private MillingDto millingJob(String category, String type, double quantity) {
        return MillingDto.builder()
                .category(category)
                .type(type)
                .quantity(quantity)
                .build();
    }

    private HingeComponent hinge(String model, int quantity) {
        return HingeComponent.builder()
                .category(model)
                .quantity(quantity)
                .build();
    }

    @Nested
    @DisplayName("Pricing")
    class PricingTests {

        @Test
        void shouldAssignPriceToJobs() {
            // arrange
            PriceEntryDto expectedPrice = priceEntry(BigDecimal.TEN);
            JobDto job = millingJob(MILLING_CATEGORY, HINGE_MILLING_TYPE, 2);

            when(priceCatalogFacade.getPrice(any(JobPriceKey.class))).thenReturn(java.util.Optional.of(expectedPrice));

            // act
            jobService.assignPriceInfoToJobs(Set.of(job), priceCatalogFacade);

            // assert
            assertThat(job)
                    .extracting(JobDto::getQuantity, JobDto::getTotalPrice)
                    .containsExactly(2.0, new BigDecimal("20.00"));
            assertThat(job.getPriceEntry().getPrice()).isEqualByComparingTo(expectedPrice.getPrice());
            verify(priceCatalogFacade).getPrice(any(JobPriceKey.class));
        }

        @Test
        void shouldThrowWhenPriceLookupFails() {
            // arrange
            JobDto job = millingJob(MILLING_CATEGORY, HINGE_MILLING_TYPE, 1);
            Set<JobDto> jobs = Set.of(job);

            when(priceCatalogFacade.getPrice(any(JobPriceKey.class))).thenThrow(new RuntimeException("DB error"));

            // act
            JobServiceException exception = assertThrows(
                    JobServiceException.class,
                    () -> jobService.assignPriceInfoToJobs(jobs, priceCatalogFacade)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.job.price.lookup.failed");
            assertThat(exception.getLogMessage()).contains("category=MILLING", "type=HINGE_MILLING");
        }

        @Test
        void shouldThrowWhenPriceKeyCannotBeBuilt() {
            // arrange
            JobDto job = millingJob("UNKNOWN_CATEGORY", HINGE_MILLING_TYPE, 1);
            Set<JobDto> jobs = Set.of(job);

            // act
            JobServiceException exception = assertThrows(
                    JobServiceException.class,
                    () -> jobService.assignPriceInfoToJobs(jobs, priceCatalogFacade)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.job.price.invalid.key");
            assertThat(exception.getLogMessage()).contains("UNKNOWN_CATEGORY");
        }
    }

    @Nested
    @DisplayName("Generation")
    class GenerationTests {

        @Test
        void shouldPropagateExistingJobServiceException() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder().build();
            JobServiceException expected = new JobServiceException("ex.custom.job.failure", "Expected failure");
            List<JobDto> jobs = new ArrayList<>();
            Set<BoardDto> boards = Set.of();
            Set<ComponentDto> components = new TreeSet<>();

            when(optimalCuttingCalculator.calculate(any(), any())).thenThrow(expected);

            // act
            JobServiceException exception = assertThrows(
                    JobServiceException.class,
                    () -> jobService.getAllJobs(
                            cabinetRequest,
                            jobs,
                            boards,
                            components,
                            priceCatalogFacade
                    )
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.custom.job.failure");
            assertThat(exception.getLogMessage()).isEqualTo("Expected failure");
        }

        @Test
        void shouldWrapUnexpectedGenerationFailure() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder().build();
            List<JobDto> jobs = new ArrayList<>();
            Set<BoardDto> boards = Set.of();
            Set<ComponentDto> components = new TreeSet<>();

            when(optimalCuttingCalculator.calculate(any(), any())).thenThrow(new IllegalStateException("Broken state"));

            // act
            JobServiceException exception = assertThrows(
                    JobServiceException.class,
                    () -> jobService.getAllJobs(
                            cabinetRequest,
                            jobs,
                            boards,
                            components,
                            priceCatalogFacade
                    )
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.job.generation.failed");
            assertThat(exception.getLogMessage()).contains("Failed to generate jobs for cabinet");
        }
    }

    @Nested
    @DisplayName("Groove milling")
    class GrooveMillingTests {

        @Test
        void shouldGenerateGrooveMillingJobWhenCabinetRequiresGroove() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .height(1000)
                    .width(1000)
                    .depth(600)
                    .frontType(FrontTypeEnum.TWO_DOORS)
                    .isHangingOnRail(true)
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .isBackInGroove(false)
                    .build();

            // act
            List<JobDto> jobs = jobService.generateGrooveMillingJobs(cabinetRequest);

            // assert
            assertThat(jobs).hasSize(1);
            assertThat(jobs.get(0).getAdditionalInfo())
                    .contains("kind=back_panel_groove", "sides=2")
                    .anySatisfy(info -> assertThat(info).startsWith("sideHeightMm="));
        }

        @Test
        void shouldThrowWhenCabinetTypeMissingForGrooveJob() {
            // arrange
            CabinetRequest cabinetRequest = CabinetRequest.builder()
                    .isBackInGroove(true)
                    .build();

            // act
            JobServiceException exception = assertThrows(
                    JobServiceException.class,
                    () -> jobService.generateGrooveMillingJobs(cabinetRequest)
            );

            // assert
            assertThat(exception.getCode()).isEqualTo("ex.job.groove.cabinet.type.required");
            assertThat(exception.getLogMessage()).contains("Cabinet type is required");
        }
    }

    @Nested
    @DisplayName("Other job generation")
    class OtherGenerationTests {

        @Test
        void shouldGenerateHingeMillingJobWhenQuantityIsGreaterThanZero() {
            // arrange
            Set<ComponentDto> components = Set.of(
                    hinge("GTV_STANDARD_QUIET", 2),
                    hinge("BLUM_STANDARD_QUIET", 3)
            );

            // act
            List<JobDto> jobs = jobService.generateHingeMillingJobs(components);

            // assert
            assertThat(jobs).singleElement()
                    .extracting(JobDto::getCategory, JobDto::getType, JobDto::getQuantity)
                    .containsExactly(JobCategoryEnum.MILLING.name(), MillingTypeEnum.HINGE_MILLING.name(), 5.0);
        }

        @Test
        void shouldGenerateInsetHingeMillingWithMountingPlateSetback() {
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.STANDARD)
                    .frontMountingType(FrontMountingTypeEnum.INSET)
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .materialRequest(MaterialRequest.builder().frontBoardThickness(18).build())
                    .build();

            List<JobDto> jobs = jobService.generateHingeMillingJobs(
                    request,
                    Set.of(hinge("BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET", 2)));

            assertThat(jobs).singleElement().satisfies(job -> {
                assertThat(job.getType()).isEqualTo(MillingTypeEnum.HINGE_MILLING_INSET.name());
                assertThat(job.getQuantity()).isEqualTo(2);
                assertThat(job.getAdditionalInfo()).containsExactly(
                        "application=INSET",
                        "frontThicknessMm=18",
                        "mountingPlateSetbackMm=19.5",
                        "hingeSetCode=BLUM_CLIP_TOP_BLUMOTION_110_INSET_SET");
            });
        }

        @Test
        void shouldGenerateAttachedPlinthAssemblyForPantryPassage() {
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.PANTRY_PASSAGE)
                    .frontType(FrontTypeEnum.TWO_DOORS)
                    .attachedPlinthHeightMm(100)
                    .attachedPlinthSetbackMm(40)
                    .build();

            List<JobDto> jobs = jobService.generateAssemblyJobs(request);

            assertThat(jobs)
                    .singleElement()
                    .isInstanceOf(AssemblyDto.class)
                    .extracting(JobDto::getCategory, JobDto::getType, JobDto::getQuantity)
                    .containsExactly(
                            JobCategoryEnum.ASSEMBLY.name(),
                            AssemblyTypeEnum.ATTACHED_PLINTH_TO_DOOR.name(),
                            2.0);
        }

        @Test
        void shouldGenerateSingleAssemblyWhenPantryPassageHasOneDoor() {
            CabinetRequest request = CabinetRequest.builder()
                    .cabinetType(CabinetTypeEnum.PANTRY_PASSAGE)
                    .frontType(FrontTypeEnum.ONE_DOOR)
                    .attachedPlinthHeightMm(100)
                    .attachedPlinthSetbackMm(40)
                    .build();

            List<JobDto> jobs = jobService.generateAssemblyJobs(request);

            assertThat(jobs)
                    .singleElement()
                    .extracting(JobDto::getQuantity)
                    .isEqualTo(1.0);
        }

        @Test
        void shouldSumDuplicatesAndReturnAllUniqueJobs() {
            // arrange
            Set<JobDto> existingJobs = new TreeSet<>(Set.of(
                    millingJob(CATEGORY_1, TYPE_1, 3),
                    millingJob(CATEGORY_2, TYPE_2, 2)
            ));
            Set<JobDto> newJobs = Set.of(
                    millingJob(CATEGORY_2, TYPE_2, 4),
                    millingJob("cat3", "type3", 1)
            );

            // act
            Set<JobDto> result = jobService.sumDuplicates(newJobs, existingJobs);

            // assert
            assertThat(result)
                    .hasSize(3)
                    .anyMatch(job -> job.getCategory().equals(CATEGORY_2) && job.getQuantity() == 6.0);
        }
    }
}
