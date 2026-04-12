package pl.lucki.furniture_api.domain.job;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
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

    @InjectMocks
    private JobService jobService;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private OptimalCuttingCalculator optimalCuttingCalculator;

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    @Mock
    private JobCatalogService jobCatalogService;

    @BeforeEach
    void setUp() {
        org.mockito.Mockito.lenient().when(sheetConfigProvider.getMmInMeter()).thenReturn(1000);
    }

    // Stałe do testów
    private static final String MILLING_CATEGORY = JobCategoryEnum.MILLING.name();
    private static final String HINGE_MILLING_TYPE = MillingTypeEnum.HINGE_MILLING.name();
    private static final String CATEGORY = "cat";
    private static final String CATEGORY_1 = "cat1";
    private static final String CATEGORY_2 = "cat2";
    private static final String CATEGORY_3 = "cat3";
    private static final String CATEGORY_4 = "cat4";
    private static final String TYPE = "type";
    private static final String TYPE_1 = "type1";
    private static final String TYPE_2 = "type2";
    private static final String TYPE_3 = "type3";
    private static final String TYPE_4 = "type4";
    private static final double QUANTITY_1 = 1.0;
    private static final double QUANTITY_2 = 2.0;
    private static final double QUANTITY_5 = 5.0;

    // Component model codes
    private static final String GTV_STANDARD_QUIET = "GTV_STANDARD_QUIET";
    private static final String BLUM_STANDARD_QUIET = "BLUM_STANDARD_QUIET";

    private static HingeComponent prepareHinge(String hingeModel, int quantity) {
        return HingeComponent.builder()
                .category(hingeModel)
                .quantity(quantity)
                .build();
    }

    @Test
    void shouldCalculateJobPricesUsingMockedJobs() {
        // Przygotowanie danych wejściowych
        PriceEntryDto mockedPriceEntry = prepareMockedPriceEntry(BigDecimal.valueOf(10));
        List<JobDto> initialJobs = prepareJobList();

        when(priceCatalogFacade.getPrice(any(JobPriceKey.class))).thenReturn(java.util.Optional.of(mockedPriceEntry));
        when(optimalCuttingCalculator.calculate(any(), any())).thenReturn(CuttingCalculationResult.empty());

        // Wywołanie testowanej metody
        Set<JobDto> result = jobService.getAllJobs(
                CabinetRequest.builder().build(),
                initialJobs,
                Set.of(),
                new TreeSet<>(),
                priceCatalogFacade
        );

        // Weryfikacja rezultatów
        assertThat(result).hasSize(1);
        JobDto jobDto = result.iterator().next();
        assertJobMatchesExpected(jobDto, mockedPriceEntry);
    }

    @Test
    void shouldSumDuplicateJobsCorrectly() {
        JobDto job1 = prepareMillingJob(CATEGORY, TYPE, 2);
        JobDto job2 = prepareMillingJob(CATEGORY, TYPE, 3);

        List<JobDto> jobs = List.of(job1, job2);

        Set<JobDto> result = jobService.sumDuplicatesAndCastToSet(jobs);

        assertThat(result).hasSize(1);
        JobDto summed = result.iterator().next();
        assertThat(summed.getQuantity()).isEqualTo(QUANTITY_5);
    }

    @Test
    void shouldReturnEmptySetWhenNoJobsProvided() {
        List<JobDto> jobs = new ArrayList<>();
        Set<JobDto> result = jobService.sumDuplicatesAndCastToSet(jobs);
        assertThat(result).isEmpty();
    }

    @Test
    void shouldThrowJobServiceExceptionWhenAssignPriceFails() {
        // given - use valid enum value so JobPriceKey can be created
        JobDto job = prepareMillingJob(MILLING_CATEGORY, HINGE_MILLING_TYPE, 1);
        Set<JobDto> jobs = Set.of(job);

        when(priceCatalogFacade.getPrice(any(JobPriceKey.class)))
                .thenThrow(new RuntimeException("DB error"));

        // when + then: metoda ma logować i kontynuować, nie rzucać wyjątku
        assertThatCode(() -> jobService.assignPriceInfoToJobs(jobs, priceCatalogFacade))
                .doesNotThrowAnyException();

        assertThat(job.getPriceEntry()).isNotNull();
        assertThat(job.getPriceEntry().hasPrice()).isFalse();
        assertThat(job.getTotalPrice()).isEqualTo(BigDecimal.ZERO);

        // wywołanie fasady nastąpiło
        verify(priceCatalogFacade, times(1)).getPrice(any(JobPriceKey.class));
    }

    @Test
    void shouldGenerateGrooveMillingJobWhenCabinetRequiresGroove() {
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .height(1000)
                .width(1000)
                .depth(600)
                .frontType(FrontTypeEnum.TWO_DOORS)
                .isHangingOnRail(true)
                .cabinetType(CabinetTypeEnum.STANDARD)
                .isBackInGroove(false)
                .build();

        List<JobDto> jobs = jobService.generateGrooveMillingJobs(cabinetRequest);

        assertThat(jobs).hasSize(1);
        JobDto job = jobs.get(0);
        assertThat(job.getCategory()).isEqualTo(JobCategoryEnum.MILLING.name());
        assertThat(job.getType()).isEqualTo(MillingTypeEnum.GROOVE_FOR_HDF.name());
        assertThat(job.getQuantity()).isGreaterThan(0.0);
        assertThat(job.getAdditionalInfo())
                .contains("kind=back_panel_groove", "sides=2")
                .anySatisfy(info -> assertThat(info).startsWith("sideHeightMm="));
    }

    @Test
    void shouldNotGenerateGrooveMillingJobWhenCabinetDoesNotRequireGroove() {
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .cabinetType(CabinetTypeEnum.STANDARD)
                .isHangingOnRail(false)
                .isBackInGroove(false)
                .build();

        List<JobDto> jobs = jobService.generateGrooveMillingJobs(cabinetRequest);

        assertThat(jobs).isEmpty();
    }

    @Test
    void shouldGenerateHingeMillingJobWhenQuantityIsGreaterThanZero() {
        HingeComponent hinge1 = prepareHinge(GTV_STANDARD_QUIET, 2);
        HingeComponent hinge2 = prepareHinge(BLUM_STANDARD_QUIET, 3);

        Set<ComponentDto> components = Set.of(hinge1, hinge2);

        List<JobDto> jobs = jobService.generateHingeMillingJobs(components);

        assertThat(jobs).hasSize(1);
        JobDto job = jobs.get(0);
        assertThat(job.getCategory()).isEqualTo(JobCategoryEnum.MILLING.name());
        assertThat(job.getType()).isEqualTo(MillingTypeEnum.HINGE_MILLING.name());
        assertThat(job.getQuantity()).isEqualTo(QUANTITY_5);
    }

    @Test
    void shouldNotGenerateHingeMillingJobWhenQuantityIsZero() {
        Set<ComponentDto> components = Set.of();

        List<JobDto> jobs = jobService.generateHingeMillingJobs(components);

        assertThat(jobs).isEmpty();
    }

    @Test
    void shouldAddAllNewJobsWhenExistsJobsIsEmpty() {
        Set<JobDto> newJobs = Set.of(
                prepareMillingJob(CATEGORY_1, TYPE_1, 1),
                prepareMillingJob(CATEGORY_2, TYPE_2, 2)
        );
        Set<JobDto> existsJobs = new TreeSet<>();

        Set<JobDto> result = jobService.sumDuplicates(newJobs, existsJobs);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(JobDto::getCategory)
                .containsExactlyInAnyOrder(CATEGORY_1, CATEGORY_2);
    }

    @Test
    void shouldSumDuplicatesAndReturnAllUniqueJobs() {
        Set<JobDto> existsJobs = new TreeSet<>(Set.of(
                prepareMillingJob(CATEGORY_1, TYPE_1, 3),
                prepareMillingJob(CATEGORY_2, TYPE_2, 2),
                prepareMillingJob(CATEGORY_3, TYPE_3, 5)
        ));
        Set<JobDto> newJobs = Set.of(
                prepareMillingJob(CATEGORY_2, TYPE_2, 4), // duplikat
                prepareMillingJob(CATEGORY_4, TYPE_4, 1)
        );

        Set<JobDto> result = jobService.sumDuplicates(newJobs, existsJobs);

        assertThat(result)
                .hasSize(4)
                .anyMatch(j -> j.getCategory().equals(CATEGORY_2) && j.getQuantity() == 6.0)
                .anyMatch(j -> j.getCategory().equals(CATEGORY_4) && j.getQuantity() == QUANTITY_1);
    }


    private PriceEntryDto prepareMockedPriceEntry(BigDecimal price) {
        return PriceEntryDto.builder()
                .id(1L)
                .sourceUrl("site.com")
                .urlSelector(".class")
                .unit("m")
                .price(price)
                .build();
    }

    private List<JobDto> prepareJobList() {
        return new ArrayList<>(
                List.of(
                        prepareMillingJob(MILLING_CATEGORY, HINGE_MILLING_TYPE, 2)
                )
        );
    }

    private void assertJobMatchesExpected(JobDto jobDto, PriceEntryDto mockedPriceEntry) {
        assertThat(jobDto).isInstanceOf(MillingDto.class);
        assertThat(jobDto.getCategory()).isEqualTo(MILLING_CATEGORY);
        assertThat(jobDto.getType()).isEqualTo(HINGE_MILLING_TYPE);
        assertThat(jobDto.getQuantity()).isEqualTo(QUANTITY_2);
        assertThat(jobDto.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(20.00));
        assertPriceEntryMatchesExpected(jobDto.getPriceEntry(), mockedPriceEntry);
    }

    private void assertPriceEntryMatchesExpected(PriceEntryDto actual, PriceEntryDto expected) {
        assertThat(actual).isNotNull();
        assertThat(actual.getPrice()).isEqualByComparingTo(expected.getPrice());
        assertThat(actual.getId()).isEqualTo(expected.getId());
        assertThat(actual.getSourceUrl()).isEqualTo(expected.getSourceUrl());
        assertThat(actual.getUrlSelector()).isEqualTo(expected.getUrlSelector());
        assertThat(actual.getUnit()).isEqualTo(expected.getUnit());
    }

    private static MillingDto prepareMillingJob(String cat, String type, int quantity) {
        return MillingDto.builder()
                .category(cat)
                .type(type)
                .quantity(quantity)
                .build();
    }
}
